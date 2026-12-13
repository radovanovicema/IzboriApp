package rs.raf.pds.faulttolerance.izbori;

import io.grpc.stub.StreamObserver;
import rs.raf.pds.faulttolerance.gRPC.*;
import rs.raf.pds.faulttolerance.izbori.ElectionAppServer.ExecutionStatus;
import rs.raf.pds.faulttolerance.izbori.ElectionAppServer.OperationResult;
import rs.raf.pds.faulttolerance.izbori.model.*;
import rs.raf.pds.faulttolerance.izbori.model.PollingStationResult.VoteEntry;

import java.util.*;

/**
 * gRPC сервер за изборни сервис
 * Омогућава follower-има да одговоре на GET захтеве ако су синхронизовани
 */
public class ElectionServiceGRPCServer extends ElectionServiceGrpc.ElectionServiceImplBase {
    
    private final ElectionAppServer appServer;
    
    public ElectionServiceGRPCServer(ElectionAppServer appServer) {
        this.appServer = appServer;
    }
    
    @Override
    public void submitVotes(VoteSubmission request, StreamObserver<VoteSubmissionResponse> responseObserver) {
        // Конверзија гласова из protobuf формата
        Map<Integer, Integer> votes = new HashMap<>();
        for (CandidateVotes cv : request.getVotesList()) {
            votes.put(cv.getCandidateId(), cv.getVoteCount());
        }
        
        OperationResult<ElectionServiceImpl.SubmissionResult> result = appServer.submitVotes(
            request.getElectionId(),
            request.getPollingStationId(),
            request.getControllerId(),
            request.getTotalVoters(),
            request.getInvalidBallots(),
            votes,
            true  // Извршава се као лидер
        );
        
        VoteSubmissionResponse.Builder responseBuilder = VoteSubmissionResponse.newBuilder()
            .setRequestId(request.getRequestId());
        
        switch (result.status()) {
            case SUCCESS:
                responseBuilder.setStatus(ResponseStatus.SUCCESS);
                if (result.result() != null) {
                    responseBuilder.setMessage(result.result().message());
                    responseBuilder.setStationStatus(convertStationStatus(result.result().stationStatus()));
                } else {
                    responseBuilder.setMessage(result.message());
                }
                break;
            case UPDATE_REJECTED_NOT_LEADER:
                responseBuilder.setStatus(ResponseStatus.ERROR_NOT_LEADER)
                    .setMessage("Ова реплика није лидер. Пробајте са лидером.");
                break;
            case LOG_ERROR:
                responseBuilder.setStatus(ResponseStatus.ERROR_INTERNAL)
                    .setMessage("Грешка при упису у лог");
                break;
            default:
                responseBuilder.setStatus(ResponseStatus.ERROR_INTERNAL)
                    .setMessage("Интерна грешка");
        }
        
        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
    
    @Override
    public void getStatistics(StatisticsRequest request, StreamObserver<ElectionStatistics> responseObserver) {
        // Дозвољено читање са follower-а ако је синхронизован
        OperationResult<List<ElectionServiceImpl.ElectionStatistics>> result = 
            appServer.getStatistics(request.hasElectionId() ? request.getElectionId() : null, true);
        
        ElectionStatistics.Builder responseBuilder = ElectionStatistics.newBuilder()
            .setRequestId(request.getRequestId());
        
        if (result.status() == ExecutionStatus.NOT_SYNCED) {
            responseBuilder.setStatus(ResponseStatus.ERROR_NOT_SYNCED);
        } else if (result.status() == ExecutionStatus.SUCCESS) {
            responseBuilder.setStatus(ResponseStatus.SUCCESS);
            
            for (ElectionServiceImpl.ElectionStatistics stat : result.result()) {
                ElectionStat.Builder statBuilder = ElectionStat.newBuilder()
                    .setElectionId(stat.electionId())
                    .setType(convertElectionType(stat.type()))
                    .setPercentageEntered(stat.percentageEntered())
                    .setVoterTurnout(stat.voterTurnout())
                    .setTotalPollingStations(stat.totalPollingStations())
                    .setVerifiedStations(stat.verifiedStations())
                    .setStationsRequiringReentry(stat.stationsRequiringReentry())
                    .setBlockedStations(stat.blockedStations());
                
                for (ElectionServiceImpl.CandidateResult cr : stat.candidateResults().values()) {
                    statBuilder.addResults(CandidateResult.newBuilder()
                        .setCandidateId(cr.candidateId())
                        .setCandidateName(cr.name())
                        .setTotalVotes(cr.totalVotes())
                        .setPercentage(cr.percentage())
                        .build());
                }
                
                responseBuilder.addElectionStats(statBuilder.build());
            }
        }
        
        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
    
    @Override
    public void getElectionResults(ElectionResultsRequest request, 
                                   StreamObserver<ElectionResults> responseObserver) {
        OperationResult<Map<Integer, rs.raf.pds.faulttolerance.izbori.model.PollingStationResult>> result = 
            appServer.getElectionResults(request.getElectionId(), true);
        
        ElectionResults.Builder responseBuilder = ElectionResults.newBuilder()
            .setRequestId(request.getRequestId())
            .setElectionId(request.getElectionId());
        
        if (result.status() == ExecutionStatus.NOT_SYNCED) {
            responseBuilder.setStatus(ResponseStatus.ERROR_NOT_SYNCED);
        } else if (result.status() == ExecutionStatus.SUCCESS && result.result() != null) {
            responseBuilder.setStatus(ResponseStatus.SUCCESS);
            
            for (rs.raf.pds.faulttolerance.izbori.model.PollingStationResult psr : result.result().values()) {
                rs.raf.pds.faulttolerance.gRPC.PollingStationResult.Builder stationBuilder = 
                    rs.raf.pds.faulttolerance.gRPC.PollingStationResult.newBuilder()
                        .setStationId(psr.getStationId())
                        .setStatus(convertStationStatus(psr.getStatus()))
                        .setReentryAttempts(psr.getReentryAttempts());
                
                VoteEntry verified = psr.getVerifiedResult();
                if (verified != null) {
                    stationBuilder.setTotalVoters(verified.getTotalVoters())
                        .setInvalidBallots(verified.getInvalidBallots());
                    
                    for (Map.Entry<Integer, Integer> vote : verified.getVotesByCandidateId().entrySet()) {
                        stationBuilder.addVotes(CandidateVotes.newBuilder()
                            .setCandidateId(vote.getKey())
                            .setVoteCount(vote.getValue())
                            .build());
                    }
                }
                
                responseBuilder.addStationResults(stationBuilder.build());
            }
        } else {
            responseBuilder.setStatus(ResponseStatus.ERROR_INVALID_ELECTION);
        }
        
        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
    
    @Override
    public void getStationsRequiringReentry(ReentryRequest request, 
                                            StreamObserver<ReentryResponse> responseObserver) {
        OperationResult<List<rs.raf.pds.faulttolerance.izbori.model.PollingStationResult>> result = 
            appServer.getStationsRequiringReentry(
                request.hasElectionId() ? request.getElectionId() : null, true);
        
        ReentryResponse.Builder responseBuilder = ReentryResponse.newBuilder()
            .setRequestId(request.getRequestId());
        
        if (result.status() == ExecutionStatus.NOT_SYNCED) {
            responseBuilder.setStatus(ResponseStatus.ERROR_NOT_SYNCED);
        } else if (result.status() == ExecutionStatus.SUCCESS) {
            responseBuilder.setStatus(ResponseStatus.SUCCESS);
            
            for (rs.raf.pds.faulttolerance.izbori.model.PollingStationResult psr : result.result()) {
                responseBuilder.addStations(StationReentryInfo.newBuilder()
                    .setElectionId(psr.getElectionId())
                    .setStationId(psr.getStationId())
                    .setReentryAttempts(psr.getReentryAttempts())
                    .setIsBlocked(psr.getStatus() == 
                        rs.raf.pds.faulttolerance.izbori.model.PollingStationResult.Status.BLOCKED)
                    .build());
            }
        }
        
        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
    
    @Override
    public void getElectionConfig(ConfigRequest request, 
                                  StreamObserver<ElectionConfig> responseObserver) {
        OperationResult<Collection<Election>> result = appServer.getElectionConfig(true);
        
        ElectionConfig.Builder responseBuilder = ElectionConfig.newBuilder()
            .setRequestId(request.getRequestId());
        
        if (result.status() == ExecutionStatus.NOT_SYNCED) {
            responseBuilder.setStatus(ResponseStatus.ERROR_NOT_SYNCED);
        } else if (result.status() == ExecutionStatus.SUCCESS) {
            responseBuilder.setStatus(ResponseStatus.SUCCESS);
            
            for (Election election : result.result()) {
                ElectionInfo.Builder infoBuilder = ElectionInfo.newBuilder()
                    .setElectionId(election.getElectionId())
                    .setType(convertElectionType(election.getType()))
                    .setTotalPollingStations(election.getTotalPollingStations())
                    .setControllersPerStation(election.getControllersPerStation());
                
                for (Candidate c : election.getCandidates()) {
                    infoBuilder.addCandidates(CandidateInfo.newBuilder()
                        .setCandidateId(c.getCandidateId())
                        .setName(c.getName())
                        .setParty(c.getParty())
                        .build());
                }
                
                responseBuilder.addElections(infoBuilder.build());
            }
        }
        
        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
    
    // =================== Конверзије ===================
    
    private PollingStationStatus convertStationStatus(
            rs.raf.pds.faulttolerance.izbori.model.PollingStationResult.Status status) {
        if (status == null) return PollingStationStatus.NOT_SUBMITTED;
        
        return switch (status) {
            case NOT_SUBMITTED -> PollingStationStatus.NOT_SUBMITTED;
            case PENDING_VERIFICATION -> PollingStationStatus.PENDING_VERIFICATION;
            case VERIFIED -> PollingStationStatus.VERIFIED;
            case REENTRY_REQUIRED -> PollingStationStatus.REENTRY_REQUIRED;
            case BLOCKED -> PollingStationStatus.BLOCKED;
        };
    }
    
    private ElectionType convertElectionType(
            rs.raf.pds.faulttolerance.izbori.model.Election.ElectionType type) {
        return switch (type) {
            case LOCAL -> ElectionType.LOCAL;
            case PARLIAMENTARY -> ElectionType.PARLIAMENTARY;
            case PRESIDENTIAL -> ElectionType.PRESIDENTIAL;
        };
    }
}
