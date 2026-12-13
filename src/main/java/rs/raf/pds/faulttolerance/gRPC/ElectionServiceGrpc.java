package rs.raf.pds.faulttolerance.gRPC;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * Сервис за подношење резултата гласања
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.56.0)",
    comments = "Source: election_service.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ElectionServiceGrpc {

  private ElectionServiceGrpc() {}

  public static final String SERVICE_NAME = "ElectionService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.VoteSubmission,
      rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse> getSubmitVotesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SubmitVotes",
      requestType = rs.raf.pds.faulttolerance.gRPC.VoteSubmission.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.VoteSubmission,
      rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse> getSubmitVotesMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.VoteSubmission, rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse> getSubmitVotesMethod;
    if ((getSubmitVotesMethod = ElectionServiceGrpc.getSubmitVotesMethod) == null) {
      synchronized (ElectionServiceGrpc.class) {
        if ((getSubmitVotesMethod = ElectionServiceGrpc.getSubmitVotesMethod) == null) {
          ElectionServiceGrpc.getSubmitVotesMethod = getSubmitVotesMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.VoteSubmission, rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SubmitVotes"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.VoteSubmission.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ElectionServiceMethodDescriptorSupplier("SubmitVotes"))
              .build();
        }
      }
    }
    return getSubmitVotesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.StatisticsRequest,
      rs.raf.pds.faulttolerance.gRPC.ElectionStatistics> getGetStatisticsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetStatistics",
      requestType = rs.raf.pds.faulttolerance.gRPC.StatisticsRequest.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.ElectionStatistics.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.StatisticsRequest,
      rs.raf.pds.faulttolerance.gRPC.ElectionStatistics> getGetStatisticsMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.StatisticsRequest, rs.raf.pds.faulttolerance.gRPC.ElectionStatistics> getGetStatisticsMethod;
    if ((getGetStatisticsMethod = ElectionServiceGrpc.getGetStatisticsMethod) == null) {
      synchronized (ElectionServiceGrpc.class) {
        if ((getGetStatisticsMethod = ElectionServiceGrpc.getGetStatisticsMethod) == null) {
          ElectionServiceGrpc.getGetStatisticsMethod = getGetStatisticsMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.StatisticsRequest, rs.raf.pds.faulttolerance.gRPC.ElectionStatistics>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetStatistics"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.StatisticsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.ElectionStatistics.getDefaultInstance()))
              .setSchemaDescriptor(new ElectionServiceMethodDescriptorSupplier("GetStatistics"))
              .build();
        }
      }
    }
    return getGetStatisticsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest,
      rs.raf.pds.faulttolerance.gRPC.ElectionResults> getGetElectionResultsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetElectionResults",
      requestType = rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.ElectionResults.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest,
      rs.raf.pds.faulttolerance.gRPC.ElectionResults> getGetElectionResultsMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest, rs.raf.pds.faulttolerance.gRPC.ElectionResults> getGetElectionResultsMethod;
    if ((getGetElectionResultsMethod = ElectionServiceGrpc.getGetElectionResultsMethod) == null) {
      synchronized (ElectionServiceGrpc.class) {
        if ((getGetElectionResultsMethod = ElectionServiceGrpc.getGetElectionResultsMethod) == null) {
          ElectionServiceGrpc.getGetElectionResultsMethod = getGetElectionResultsMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest, rs.raf.pds.faulttolerance.gRPC.ElectionResults>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetElectionResults"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.ElectionResults.getDefaultInstance()))
              .setSchemaDescriptor(new ElectionServiceMethodDescriptorSupplier("GetElectionResults"))
              .build();
        }
      }
    }
    return getGetElectionResultsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ReentryRequest,
      rs.raf.pds.faulttolerance.gRPC.ReentryResponse> getGetStationsRequiringReentryMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetStationsRequiringReentry",
      requestType = rs.raf.pds.faulttolerance.gRPC.ReentryRequest.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.ReentryResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ReentryRequest,
      rs.raf.pds.faulttolerance.gRPC.ReentryResponse> getGetStationsRequiringReentryMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ReentryRequest, rs.raf.pds.faulttolerance.gRPC.ReentryResponse> getGetStationsRequiringReentryMethod;
    if ((getGetStationsRequiringReentryMethod = ElectionServiceGrpc.getGetStationsRequiringReentryMethod) == null) {
      synchronized (ElectionServiceGrpc.class) {
        if ((getGetStationsRequiringReentryMethod = ElectionServiceGrpc.getGetStationsRequiringReentryMethod) == null) {
          ElectionServiceGrpc.getGetStationsRequiringReentryMethod = getGetStationsRequiringReentryMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.ReentryRequest, rs.raf.pds.faulttolerance.gRPC.ReentryResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetStationsRequiringReentry"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.ReentryRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.ReentryResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ElectionServiceMethodDescriptorSupplier("GetStationsRequiringReentry"))
              .build();
        }
      }
    }
    return getGetStationsRequiringReentryMethod;
  }

  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ConfigRequest,
      rs.raf.pds.faulttolerance.gRPC.ElectionConfig> getGetElectionConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetElectionConfig",
      requestType = rs.raf.pds.faulttolerance.gRPC.ConfigRequest.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.ElectionConfig.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ConfigRequest,
      rs.raf.pds.faulttolerance.gRPC.ElectionConfig> getGetElectionConfigMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.ConfigRequest, rs.raf.pds.faulttolerance.gRPC.ElectionConfig> getGetElectionConfigMethod;
    if ((getGetElectionConfigMethod = ElectionServiceGrpc.getGetElectionConfigMethod) == null) {
      synchronized (ElectionServiceGrpc.class) {
        if ((getGetElectionConfigMethod = ElectionServiceGrpc.getGetElectionConfigMethod) == null) {
          ElectionServiceGrpc.getGetElectionConfigMethod = getGetElectionConfigMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.ConfigRequest, rs.raf.pds.faulttolerance.gRPC.ElectionConfig>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetElectionConfig"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.ConfigRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.ElectionConfig.getDefaultInstance()))
              .setSchemaDescriptor(new ElectionServiceMethodDescriptorSupplier("GetElectionConfig"))
              .build();
        }
      }
    }
    return getGetElectionConfigMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ElectionServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ElectionServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ElectionServiceStub>() {
        @java.lang.Override
        public ElectionServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ElectionServiceStub(channel, callOptions);
        }
      };
    return ElectionServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ElectionServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ElectionServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ElectionServiceBlockingStub>() {
        @java.lang.Override
        public ElectionServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ElectionServiceBlockingStub(channel, callOptions);
        }
      };
    return ElectionServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ElectionServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ElectionServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ElectionServiceFutureStub>() {
        @java.lang.Override
        public ElectionServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ElectionServiceFutureStub(channel, callOptions);
        }
      };
    return ElectionServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * Сервис за подношење резултата гласања
   * </pre>
   */
  public interface AsyncService {

    /**
     * <pre>
     * Унос резултата гласања од контролора
     * </pre>
     */
    default void submitVotes(rs.raf.pds.faulttolerance.gRPC.VoteSubmission request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSubmitVotesMethod(), responseObserver);
    }

    /**
     * <pre>
     * Добијање тренутне статистике/извештаја
     * </pre>
     */
    default void getStatistics(rs.raf.pds.faulttolerance.gRPC.StatisticsRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionStatistics> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetStatisticsMethod(), responseObserver);
    }

    /**
     * <pre>
     * Добијање детаљних резултата по изборима
     * </pre>
     */
    default void getElectionResults(rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionResults> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetElectionResultsMethod(), responseObserver);
    }

    /**
     * <pre>
     * Добијање листе изборних места која захтевају поновни унос
     * </pre>
     */
    default void getStationsRequiringReentry(rs.raf.pds.faulttolerance.gRPC.ReentryRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ReentryResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetStationsRequiringReentryMethod(), responseObserver);
    }

    /**
     * <pre>
     * Добијање конфигурације избора
     * </pre>
     */
    default void getElectionConfig(rs.raf.pds.faulttolerance.gRPC.ConfigRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionConfig> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetElectionConfigMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ElectionService.
   * <pre>
   * Сервис за подношење резултата гласања
   * </pre>
   */
  public static abstract class ElectionServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return ElectionServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ElectionService.
   * <pre>
   * Сервис за подношење резултата гласања
   * </pre>
   */
  public static final class ElectionServiceStub
      extends io.grpc.stub.AbstractAsyncStub<ElectionServiceStub> {
    private ElectionServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ElectionServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ElectionServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * Унос резултата гласања од контролора
     * </pre>
     */
    public void submitVotes(rs.raf.pds.faulttolerance.gRPC.VoteSubmission request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSubmitVotesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Добијање тренутне статистике/извештаја
     * </pre>
     */
    public void getStatistics(rs.raf.pds.faulttolerance.gRPC.StatisticsRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionStatistics> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetStatisticsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Добијање детаљних резултата по изборима
     * </pre>
     */
    public void getElectionResults(rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionResults> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetElectionResultsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Добијање листе изборних места која захтевају поновни унос
     * </pre>
     */
    public void getStationsRequiringReentry(rs.raf.pds.faulttolerance.gRPC.ReentryRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ReentryResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetStationsRequiringReentryMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Добијање конфигурације избора
     * </pre>
     */
    public void getElectionConfig(rs.raf.pds.faulttolerance.gRPC.ConfigRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionConfig> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetElectionConfigMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ElectionService.
   * <pre>
   * Сервис за подношење резултата гласања
   * </pre>
   */
  public static final class ElectionServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ElectionServiceBlockingStub> {
    private ElectionServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ElectionServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ElectionServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Унос резултата гласања од контролора
     * </pre>
     */
    public rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse submitVotes(rs.raf.pds.faulttolerance.gRPC.VoteSubmission request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSubmitVotesMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Добијање тренутне статистике/извештаја
     * </pre>
     */
    public rs.raf.pds.faulttolerance.gRPC.ElectionStatistics getStatistics(rs.raf.pds.faulttolerance.gRPC.StatisticsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetStatisticsMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Добијање детаљних резултата по изборима
     * </pre>
     */
    public rs.raf.pds.faulttolerance.gRPC.ElectionResults getElectionResults(rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetElectionResultsMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Добијање листе изборних места која захтевају поновни унос
     * </pre>
     */
    public rs.raf.pds.faulttolerance.gRPC.ReentryResponse getStationsRequiringReentry(rs.raf.pds.faulttolerance.gRPC.ReentryRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetStationsRequiringReentryMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Добијање конфигурације избора
     * </pre>
     */
    public rs.raf.pds.faulttolerance.gRPC.ElectionConfig getElectionConfig(rs.raf.pds.faulttolerance.gRPC.ConfigRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetElectionConfigMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ElectionService.
   * <pre>
   * Сервис за подношење резултата гласања
   * </pre>
   */
  public static final class ElectionServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<ElectionServiceFutureStub> {
    private ElectionServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ElectionServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ElectionServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * Унос резултата гласања од контролора
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse> submitVotes(
        rs.raf.pds.faulttolerance.gRPC.VoteSubmission request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSubmitVotesMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Добијање тренутне статистике/извештаја
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<rs.raf.pds.faulttolerance.gRPC.ElectionStatistics> getStatistics(
        rs.raf.pds.faulttolerance.gRPC.StatisticsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetStatisticsMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Добијање детаљних резултата по изборима
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<rs.raf.pds.faulttolerance.gRPC.ElectionResults> getElectionResults(
        rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetElectionResultsMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Добијање листе изборних места која захтевају поновни унос
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<rs.raf.pds.faulttolerance.gRPC.ReentryResponse> getStationsRequiringReentry(
        rs.raf.pds.faulttolerance.gRPC.ReentryRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetStationsRequiringReentryMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Добијање конфигурације избора
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<rs.raf.pds.faulttolerance.gRPC.ElectionConfig> getElectionConfig(
        rs.raf.pds.faulttolerance.gRPC.ConfigRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetElectionConfigMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_SUBMIT_VOTES = 0;
  private static final int METHODID_GET_STATISTICS = 1;
  private static final int METHODID_GET_ELECTION_RESULTS = 2;
  private static final int METHODID_GET_STATIONS_REQUIRING_REENTRY = 3;
  private static final int METHODID_GET_ELECTION_CONFIG = 4;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_SUBMIT_VOTES:
          serviceImpl.submitVotes((rs.raf.pds.faulttolerance.gRPC.VoteSubmission) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse>) responseObserver);
          break;
        case METHODID_GET_STATISTICS:
          serviceImpl.getStatistics((rs.raf.pds.faulttolerance.gRPC.StatisticsRequest) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionStatistics>) responseObserver);
          break;
        case METHODID_GET_ELECTION_RESULTS:
          serviceImpl.getElectionResults((rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionResults>) responseObserver);
          break;
        case METHODID_GET_STATIONS_REQUIRING_REENTRY:
          serviceImpl.getStationsRequiringReentry((rs.raf.pds.faulttolerance.gRPC.ReentryRequest) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ReentryResponse>) responseObserver);
          break;
        case METHODID_GET_ELECTION_CONFIG:
          serviceImpl.getElectionConfig((rs.raf.pds.faulttolerance.gRPC.ConfigRequest) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.ElectionConfig>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getSubmitVotesMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.VoteSubmission,
              rs.raf.pds.faulttolerance.gRPC.VoteSubmissionResponse>(
                service, METHODID_SUBMIT_VOTES)))
        .addMethod(
          getGetStatisticsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.StatisticsRequest,
              rs.raf.pds.faulttolerance.gRPC.ElectionStatistics>(
                service, METHODID_GET_STATISTICS)))
        .addMethod(
          getGetElectionResultsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.ElectionResultsRequest,
              rs.raf.pds.faulttolerance.gRPC.ElectionResults>(
                service, METHODID_GET_ELECTION_RESULTS)))
        .addMethod(
          getGetStationsRequiringReentryMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.ReentryRequest,
              rs.raf.pds.faulttolerance.gRPC.ReentryResponse>(
                service, METHODID_GET_STATIONS_REQUIRING_REENTRY)))
        .addMethod(
          getGetElectionConfigMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.ConfigRequest,
              rs.raf.pds.faulttolerance.gRPC.ElectionConfig>(
                service, METHODID_GET_ELECTION_CONFIG)))
        .build();
  }

  private static abstract class ElectionServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ElectionServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return rs.raf.pds.faulttolerance.gRPC.ElectionServiceOuterClass.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ElectionService");
    }
  }

  private static final class ElectionServiceFileDescriptorSupplier
      extends ElectionServiceBaseDescriptorSupplier {
    ElectionServiceFileDescriptorSupplier() {}
  }

  private static final class ElectionServiceMethodDescriptorSupplier
      extends ElectionServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    ElectionServiceMethodDescriptorSupplier(String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (ElectionServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ElectionServiceFileDescriptorSupplier())
              .addMethod(getSubmitVotesMethod())
              .addMethod(getGetStatisticsMethod())
              .addMethod(getGetElectionResultsMethod())
              .addMethod(getGetStationsRequiringReentryMethod())
              .addMethod(getGetElectionConfigMethod())
              .build();
        }
      }
    }
    return result;
  }
}
