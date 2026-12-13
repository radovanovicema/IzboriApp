package rs.raf.pds.faulttolerance.izbori;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import rs.raf.pds.faulttolerance.izbori.model.*;
import rs.raf.pds.faulttolerance.izbori.model.Election.ElectionType;
import rs.raf.pds.faulttolerance.izbori.model.PollingStationResult.Status;
import rs.raf.pds.faulttolerance.izbori.model.PollingStationResult.VoteEntry;

/**
 * Имплементација сервиса за управљање изборима
 * Одржава стање свих избора и резултата гласања
 */
public class ElectionServiceImpl {
    
    public enum SubmissionStatus {
        SUCCESS,
        ERROR_INVALID_VOTE_COUNT,
        ERROR_STATION_BLOCKED,
        ERROR_ALREADY_VERIFIED,
        ERROR_INVALID_ELECTION,
        ERROR_INVALID_STATION,
        ERROR_INTERNAL
    }
    
    public record SubmissionResult(SubmissionStatus status, String message, Status stationStatus) {}
    
    public record ElectionStatistics(
        String electionId,
        ElectionType type,
        double percentageEntered,
        double voterTurnout,
        int totalPollingStations,
        int verifiedStations,
        int stationsRequiringReentry,
        int blockedStations,
        Map<Integer, CandidateResult> candidateResults
    ) {}
    
    public record CandidateResult(int candidateId, String name, int totalVotes, double percentage) {}
    
    // Конфигурација избора (electionId -> Election)
    private final Map<String, Election> elections = new ConcurrentHashMap<>();
    
    // Резултати по изборима и изборним местима (electionId -> (stationId -> PollingStationResult))
    private final Map<String, Map<Integer, PollingStationResult>> results = new ConcurrentHashMap<>();
    
    // Максималан број покушаја поновног уноса
    private static final int MAX_REENTRY_ATTEMPTS = 2;
    
    public ElectionServiceImpl() {
    }
    
    /**
     * Региструје нове изборе
     */
    public synchronized void registerElection(Election election) {
        elections.put(election.getElectionId(), election);
        results.put(election.getElectionId(), new ConcurrentHashMap<>());
        
        // Иницијализација резултата за сва изборна места
        for (int stationId = 1; stationId <= election.getTotalPollingStations(); stationId++) {
            results.get(election.getElectionId()).put(stationId, 
                new PollingStationResult(election.getElectionId(), stationId));
        }
        
        System.out.println("Регистровани избори: " + election.getElectionId() + 
                          " са " + election.getTotalPollingStations() + " изборних места");
    }
    
    /**
     * Подноси резултате гласања од контролора
     */
    public synchronized SubmissionResult submitVotes(String electionId, int stationId, 
            int controllerId, int totalVoters, int invalidBallots, 
            Map<Integer, Integer> votesByCandidateId) {
        
        // Провера постојања избора
        Election election = elections.get(electionId);
        if (election == null) {
            return new SubmissionResult(SubmissionStatus.ERROR_INVALID_ELECTION, 
                "Избори " + electionId + " не постоје", null);
        }
        
        // Провера постојања изборног места
        if (stationId < 1 || stationId > election.getTotalPollingStations()) {
            return new SubmissionResult(SubmissionStatus.ERROR_INVALID_STATION,
                "Изборно место " + stationId + " не постоји", null);
        }
        
        Map<Integer, PollingStationResult> electionResults = results.get(electionId);
        PollingStationResult stationResult = electionResults.get(stationId);
        
        // Провера да ли је изборно место блокирано
        if (stationResult.getStatus() == Status.BLOCKED) {
            return new SubmissionResult(SubmissionStatus.ERROR_STATION_BLOCKED,
                "Изборно место " + stationId + " је блокирано", Status.BLOCKED);
        }
        
        // Провера да ли је већ верификовано
        if (stationResult.getStatus() == Status.VERIFIED) {
            return new SubmissionResult(SubmissionStatus.ERROR_ALREADY_VERIFIED,
                "Резултати за изборно место " + stationId + " су већ верификовани", Status.VERIFIED);
        }
        
        // Креирање уноса
        VoteEntry entry = new VoteEntry(controllerId, totalVoters, invalidBallots, votesByCandidateId);
        
        // Провера валидности уноса (број гласова мора да се поклапа са важећим листићима)
        if (!entry.isValid()) {
            return new SubmissionResult(SubmissionStatus.ERROR_INVALID_VOTE_COUNT,
                "Укупан број гласова (" + entry.getTotalCandidateVotes() + 
                ") се не поклапа са бројем важећих листића (" + entry.getValidBallots() + ")",
                stationResult.getStatus());
        }
        
        // Додавање уноса
        stationResult.addControllerEntry(entry);
        
        // Провера верификације
        return checkAndVerify(election, stationResult);
    }
    
    /**
     * Проверава да ли се резултати могу верификовати
     */
    private SubmissionResult checkAndVerify(Election election, PollingStationResult stationResult) {
        int requiredControllers = election.getControllersPerStation();
        
        // Ако нема довољно уноса, чека се на више контролора
        if (stationResult.getControllerEntriesCount() < requiredControllers) {
            stationResult.setStatus(Status.PENDING_VERIFICATION);
            return new SubmissionResult(SubmissionStatus.SUCCESS,
                "Унос забележен. Чека се унос од још " + 
                (requiredControllers - stationResult.getControllerEntriesCount()) + " контролора.",
                Status.PENDING_VERIFICATION);
        }
        
        // Тражење већинског слагања
        VoteEntry majorityEntry = stationResult.findMajorityEntry(requiredControllers);
        
        if (majorityEntry != null) {
            // Верификација успела
            stationResult.setVerifiedResult(majorityEntry);
            return new SubmissionResult(SubmissionStatus.SUCCESS,
                "Резултати верификовани за изборно место " + stationResult.getStationId(),
                Status.VERIFIED);
        } else {
            // Нема већинског слагања
            stationResult.incrementReentryAttempts();
            
            if (stationResult.getReentryAttempts() >= MAX_REENTRY_ATTEMPTS) {
                // Блокирање изборног места
                stationResult.setStatus(Status.BLOCKED);
                return new SubmissionResult(SubmissionStatus.SUCCESS,
                    "Изборно место " + stationResult.getStationId() + 
                    " је блокирано због превише неуспешних покушаја верификације.",
                    Status.BLOCKED);
            } else {
                // Захтев за поновни унос
                stationResult.resetForReentry();
                return new SubmissionResult(SubmissionStatus.SUCCESS,
                    "Резултати се не поклапају. Потребан поновни унос на изборном месту " + 
                    stationResult.getStationId() + ". Преостало покушаја: " + 
                    (MAX_REENTRY_ATTEMPTS - stationResult.getReentryAttempts()),
                    Status.REENTRY_REQUIRED);
            }
        }
    }
    
    /**
     * Враћа статистику за све изборе или за одређене изборе
     */
    public List<ElectionStatistics> getStatistics(String electionId) {
        List<ElectionStatistics> stats = new ArrayList<>();
        
        Collection<Election> electionsToProcess;
        if (electionId != null && !electionId.isEmpty()) {
            Election election = elections.get(electionId);
            if (election == null) return stats;
            electionsToProcess = Collections.singletonList(election);
        } else {
            electionsToProcess = elections.values();
        }
        
        for (Election election : electionsToProcess) {
            stats.add(calculateStatistics(election));
        }
        
        return stats;
    }
    
    /**
     * Израчунава статистику за изборе
     */
    private ElectionStatistics calculateStatistics(Election election) {
        Map<Integer, PollingStationResult> electionResults = results.get(election.getElectionId());
        
        int verifiedStations = 0;
        int stationsRequiringReentry = 0;
        int blockedStations = 0;
        int totalVotersTurnout = 0;
        Map<Integer, Integer> totalVotesByCandidate = new HashMap<>();
        
        // Иницијализација бројача за све кандидате
        for (Candidate c : election.getCandidates()) {
            totalVotesByCandidate.put(c.getCandidateId(), 0);
        }
        
        for (PollingStationResult result : electionResults.values()) {
            switch (result.getStatus()) {
                case VERIFIED:
                    verifiedStations++;
                    VoteEntry verified = result.getVerifiedResult();
                    totalVotersTurnout += verified.getTotalVoters();
                    for (Map.Entry<Integer, Integer> vote : verified.getVotesByCandidateId().entrySet()) {
                        totalVotesByCandidate.merge(vote.getKey(), vote.getValue(), Integer::sum);
                    }
                    break;
                case REENTRY_REQUIRED:
                    stationsRequiringReentry++;
                    break;
                case BLOCKED:
                    blockedStations++;
                    break;
                default:
                    break;
            }
        }
        
        double percentageEntered = (double) verifiedStations / election.getTotalPollingStations() * 100;
        double voterTurnout = election.getTotalRegisteredVoters() > 0 ?
            (double) totalVotersTurnout / election.getTotalRegisteredVoters() * 100 : 0;
        
        int totalValidVotes = totalVotesByCandidate.values().stream().mapToInt(Integer::intValue).sum();
        
        Map<Integer, CandidateResult> candidateResults = new HashMap<>();
        for (Candidate candidate : election.getCandidates()) {
            int votes = totalVotesByCandidate.getOrDefault(candidate.getCandidateId(), 0);
            double percentage = totalValidVotes > 0 ? (double) votes / totalValidVotes * 100 : 0;
            candidateResults.put(candidate.getCandidateId(), 
                new CandidateResult(candidate.getCandidateId(), candidate.getName(), votes, percentage));
        }
        
        return new ElectionStatistics(
            election.getElectionId(),
            election.getType(),
            percentageEntered,
            voterTurnout,
            election.getTotalPollingStations(),
            verifiedStations,
            stationsRequiringReentry,
            blockedStations,
            candidateResults
        );
    }
    
    /**
     * Враћа листу изборних места за поновни унос
     */
    public List<PollingStationResult> getStationsRequiringReentry(String electionId) {
        List<PollingStationResult> stations = new ArrayList<>();
        
        Collection<Map<Integer, PollingStationResult>> resultsToCheck;
        if (electionId != null && !electionId.isEmpty()) {
            Map<Integer, PollingStationResult> electionResults = results.get(electionId);
            if (electionResults == null) return stations;
            resultsToCheck = Collections.singletonList(electionResults);
        } else {
            resultsToCheck = results.values();
        }
        
        for (Map<Integer, PollingStationResult> electionResults : resultsToCheck) {
            for (PollingStationResult result : electionResults.values()) {
                if (result.getStatus() == Status.REENTRY_REQUIRED || 
                    result.getStatus() == Status.BLOCKED) {
                    stations.add(result);
                }
            }
        }
        
        return stations;
    }
    
    /**
     * Враћа конфигурацију свих избора
     */
    public Collection<Election> getAllElections() {
        return Collections.unmodifiableCollection(elections.values());
    }
    
    /**
     * Враћа резултате за изборе
     */
    public Map<Integer, PollingStationResult> getElectionResults(String electionId) {
        return results.get(electionId);
    }
    
    /**
     * Серијализује стање за snapshot
     */
    public byte[] createSnapshot() {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            
            // Сериализација избора
            oos.writeInt(elections.size());
            for (Election election : elections.values()) {
                oos.writeObject(election);
            }
            
            // Серијализација резултата
            oos.writeInt(results.size());
            for (Map.Entry<String, Map<Integer, PollingStationResult>> entry : results.entrySet()) {
                oos.writeUTF(entry.getKey());
                oos.writeObject(new HashMap<>(entry.getValue()));
            }
            
            oos.flush();
            return baos.toByteArray();
            
        } catch (IOException e) {
            System.err.println("Грешка при серијализацији snapshot-а: " + e.getMessage());
            return new byte[0];
        }
    }
    
    /**
     * Десеријализује стање из snapshot-а
     */
    @SuppressWarnings("unchecked")
    public void applySnapshot(byte[] snapshotData) {
        if (snapshotData == null || snapshotData.length == 0) return;
        
        try (ByteArrayInputStream bais = new ByteArrayInputStream(snapshotData);
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            
            // Брисање тренутног стања
            elections.clear();
            results.clear();
            
            // Десеријализација избора
            int electionCount = ois.readInt();
            for (int i = 0; i < electionCount; i++) {
                Election election = (Election) ois.readObject();
                elections.put(election.getElectionId(), election);
            }
            
            // Десеријализација резултата
            int resultCount = ois.readInt();
            for (int i = 0; i < resultCount; i++) {
                String electionId = ois.readUTF();
                Map<Integer, PollingStationResult> stationResults = 
                    (Map<Integer, PollingStationResult>) ois.readObject();
                results.put(electionId, new ConcurrentHashMap<>(stationResults));
            }
            
            System.out.println("Snapshot примењен. Учитано " + elections.size() + " избора.");
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Грешка при десеријализацији snapshot-а: " + e.getMessage());
        }
    }
}
