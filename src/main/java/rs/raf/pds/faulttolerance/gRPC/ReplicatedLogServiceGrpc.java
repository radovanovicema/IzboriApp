package rs.raf.pds.faulttolerance.gRPC;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.56.0)",
    comments = "Source: replicated_log.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ReplicatedLogServiceGrpc {

  private ReplicatedLogServiceGrpc() {}

  public static final String SERVICE_NAME = "ReplicatedLogService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.LogEntry,
      rs.raf.pds.faulttolerance.gRPC.LogResponse> getAppendLogMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "AppendLog",
      requestType = rs.raf.pds.faulttolerance.gRPC.LogEntry.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.LogResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.LogEntry,
      rs.raf.pds.faulttolerance.gRPC.LogResponse> getAppendLogMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.LogEntry, rs.raf.pds.faulttolerance.gRPC.LogResponse> getAppendLogMethod;
    if ((getAppendLogMethod = ReplicatedLogServiceGrpc.getAppendLogMethod) == null) {
      synchronized (ReplicatedLogServiceGrpc.class) {
        if ((getAppendLogMethod = ReplicatedLogServiceGrpc.getAppendLogMethod) == null) {
          ReplicatedLogServiceGrpc.getAppendLogMethod = getAppendLogMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.LogEntry, rs.raf.pds.faulttolerance.gRPC.LogResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "AppendLog"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.LogEntry.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.LogResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ReplicatedLogServiceMethodDescriptorSupplier("AppendLog"))
              .build();
        }
      }
    }
    return getAppendLogMethod;
  }

  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.LeaderRequest,
      rs.raf.pds.faulttolerance.gRPC.LeaderInfo> getGetLeaderInfoMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetLeaderInfo",
      requestType = rs.raf.pds.faulttolerance.gRPC.LeaderRequest.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.LeaderInfo.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.LeaderRequest,
      rs.raf.pds.faulttolerance.gRPC.LeaderInfo> getGetLeaderInfoMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.LeaderRequest, rs.raf.pds.faulttolerance.gRPC.LeaderInfo> getGetLeaderInfoMethod;
    if ((getGetLeaderInfoMethod = ReplicatedLogServiceGrpc.getGetLeaderInfoMethod) == null) {
      synchronized (ReplicatedLogServiceGrpc.class) {
        if ((getGetLeaderInfoMethod = ReplicatedLogServiceGrpc.getGetLeaderInfoMethod) == null) {
          ReplicatedLogServiceGrpc.getGetLeaderInfoMethod = getGetLeaderInfoMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.LeaderRequest, rs.raf.pds.faulttolerance.gRPC.LeaderInfo>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetLeaderInfo"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.LeaderRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.LeaderInfo.getDefaultInstance()))
              .setSchemaDescriptor(new ReplicatedLogServiceMethodDescriptorSupplier("GetLeaderInfo"))
              .build();
        }
      }
    }
    return getGetLeaderInfoMethod;
  }

  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest,
      rs.raf.pds.faulttolerance.gRPC.LogEntry> getRequestMissingEntriesMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "RequestMissingEntries",
      requestType = rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.LogEntry.class,
      methodType = io.grpc.MethodDescriptor.MethodType.SERVER_STREAMING)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest,
      rs.raf.pds.faulttolerance.gRPC.LogEntry> getRequestMissingEntriesMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest, rs.raf.pds.faulttolerance.gRPC.LogEntry> getRequestMissingEntriesMethod;
    if ((getRequestMissingEntriesMethod = ReplicatedLogServiceGrpc.getRequestMissingEntriesMethod) == null) {
      synchronized (ReplicatedLogServiceGrpc.class) {
        if ((getRequestMissingEntriesMethod = ReplicatedLogServiceGrpc.getRequestMissingEntriesMethod) == null) {
          ReplicatedLogServiceGrpc.getRequestMissingEntriesMethod = getRequestMissingEntriesMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest, rs.raf.pds.faulttolerance.gRPC.LogEntry>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.SERVER_STREAMING)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "RequestMissingEntries"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.LogEntry.getDefaultInstance()))
              .setSchemaDescriptor(new ReplicatedLogServiceMethodDescriptorSupplier("RequestMissingEntries"))
              .build();
        }
      }
    }
    return getRequestMissingEntriesMethod;
  }

  private static volatile io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest,
      rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse> getCheckSyncStatusMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "CheckSyncStatus",
      requestType = rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest.class,
      responseType = rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest,
      rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse> getCheckSyncStatusMethod() {
    io.grpc.MethodDescriptor<rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest, rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse> getCheckSyncStatusMethod;
    if ((getCheckSyncStatusMethod = ReplicatedLogServiceGrpc.getCheckSyncStatusMethod) == null) {
      synchronized (ReplicatedLogServiceGrpc.class) {
        if ((getCheckSyncStatusMethod = ReplicatedLogServiceGrpc.getCheckSyncStatusMethod) == null) {
          ReplicatedLogServiceGrpc.getCheckSyncStatusMethod = getCheckSyncStatusMethod =
              io.grpc.MethodDescriptor.<rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest, rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "CheckSyncStatus"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ReplicatedLogServiceMethodDescriptorSupplier("CheckSyncStatus"))
              .build();
        }
      }
    }
    return getCheckSyncStatusMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ReplicatedLogServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReplicatedLogServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReplicatedLogServiceStub>() {
        @java.lang.Override
        public ReplicatedLogServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReplicatedLogServiceStub(channel, callOptions);
        }
      };
    return ReplicatedLogServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ReplicatedLogServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReplicatedLogServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReplicatedLogServiceBlockingStub>() {
        @java.lang.Override
        public ReplicatedLogServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReplicatedLogServiceBlockingStub(channel, callOptions);
        }
      };
    return ReplicatedLogServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ReplicatedLogServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ReplicatedLogServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ReplicatedLogServiceFutureStub>() {
        @java.lang.Override
        public ReplicatedLogServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ReplicatedLogServiceFutureStub(channel, callOptions);
        }
      };
    return ReplicatedLogServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     * <pre>
     * Лидер шаље нови улаз у лог
     * </pre>
     */
    default void appendLog(rs.raf.pds.faulttolerance.gRPC.LogEntry request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LogResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getAppendLogMethod(), responseObserver);
    }

    /**
     * <pre>
     * Добијање информација о лидеру
     * </pre>
     */
    default void getLeaderInfo(rs.raf.pds.faulttolerance.gRPC.LeaderRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LeaderInfo> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetLeaderInfoMethod(), responseObserver);
    }

    /**
     * <pre>
     * Захтев за слање свих недостајућих улаза у лог (follower -&gt; leader)
     * </pre>
     */
    default void requestMissingEntries(rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LogEntry> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getRequestMissingEntriesMethod(), responseObserver);
    }

    /**
     * <pre>
     * Провера синхронизације - да ли је follower ажуриран
     * </pre>
     */
    default void checkSyncStatus(rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getCheckSyncStatusMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ReplicatedLogService.
   */
  public static abstract class ReplicatedLogServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return ReplicatedLogServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ReplicatedLogService.
   */
  public static final class ReplicatedLogServiceStub
      extends io.grpc.stub.AbstractAsyncStub<ReplicatedLogServiceStub> {
    private ReplicatedLogServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReplicatedLogServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReplicatedLogServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * Лидер шаље нови улаз у лог
     * </pre>
     */
    public void appendLog(rs.raf.pds.faulttolerance.gRPC.LogEntry request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LogResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getAppendLogMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Добијање информација о лидеру
     * </pre>
     */
    public void getLeaderInfo(rs.raf.pds.faulttolerance.gRPC.LeaderRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LeaderInfo> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetLeaderInfoMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Захтев за слање свих недостајућих улаза у лог (follower -&gt; leader)
     * </pre>
     */
    public void requestMissingEntries(rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LogEntry> responseObserver) {
      io.grpc.stub.ClientCalls.asyncServerStreamingCall(
          getChannel().newCall(getRequestMissingEntriesMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Провера синхронизације - да ли је follower ажуриран
     * </pre>
     */
    public void checkSyncStatus(rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest request,
        io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getCheckSyncStatusMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ReplicatedLogService.
   */
  public static final class ReplicatedLogServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ReplicatedLogServiceBlockingStub> {
    private ReplicatedLogServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReplicatedLogServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReplicatedLogServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * Лидер шаље нови улаз у лог
     * </pre>
     */
    public rs.raf.pds.faulttolerance.gRPC.LogResponse appendLog(rs.raf.pds.faulttolerance.gRPC.LogEntry request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getAppendLogMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Добијање информација о лидеру
     * </pre>
     */
    public rs.raf.pds.faulttolerance.gRPC.LeaderInfo getLeaderInfo(rs.raf.pds.faulttolerance.gRPC.LeaderRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetLeaderInfoMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Захтев за слање свих недостајућих улаза у лог (follower -&gt; leader)
     * </pre>
     */
    public java.util.Iterator<rs.raf.pds.faulttolerance.gRPC.LogEntry> requestMissingEntries(
        rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest request) {
      return io.grpc.stub.ClientCalls.blockingServerStreamingCall(
          getChannel(), getRequestMissingEntriesMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Провера синхронизације - да ли је follower ажуриран
     * </pre>
     */
    public rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse checkSyncStatus(rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getCheckSyncStatusMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ReplicatedLogService.
   */
  public static final class ReplicatedLogServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<ReplicatedLogServiceFutureStub> {
    private ReplicatedLogServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ReplicatedLogServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ReplicatedLogServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * Лидер шаље нови улаз у лог
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<rs.raf.pds.faulttolerance.gRPC.LogResponse> appendLog(
        rs.raf.pds.faulttolerance.gRPC.LogEntry request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getAppendLogMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Добијање информација о лидеру
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<rs.raf.pds.faulttolerance.gRPC.LeaderInfo> getLeaderInfo(
        rs.raf.pds.faulttolerance.gRPC.LeaderRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetLeaderInfoMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Провера синхронизације - да ли је follower ажуриран
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse> checkSyncStatus(
        rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getCheckSyncStatusMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_APPEND_LOG = 0;
  private static final int METHODID_GET_LEADER_INFO = 1;
  private static final int METHODID_REQUEST_MISSING_ENTRIES = 2;
  private static final int METHODID_CHECK_SYNC_STATUS = 3;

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
        case METHODID_APPEND_LOG:
          serviceImpl.appendLog((rs.raf.pds.faulttolerance.gRPC.LogEntry) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LogResponse>) responseObserver);
          break;
        case METHODID_GET_LEADER_INFO:
          serviceImpl.getLeaderInfo((rs.raf.pds.faulttolerance.gRPC.LeaderRequest) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LeaderInfo>) responseObserver);
          break;
        case METHODID_REQUEST_MISSING_ENTRIES:
          serviceImpl.requestMissingEntries((rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.LogEntry>) responseObserver);
          break;
        case METHODID_CHECK_SYNC_STATUS:
          serviceImpl.checkSyncStatus((rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest) request,
              (io.grpc.stub.StreamObserver<rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse>) responseObserver);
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
          getAppendLogMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.LogEntry,
              rs.raf.pds.faulttolerance.gRPC.LogResponse>(
                service, METHODID_APPEND_LOG)))
        .addMethod(
          getGetLeaderInfoMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.LeaderRequest,
              rs.raf.pds.faulttolerance.gRPC.LeaderInfo>(
                service, METHODID_GET_LEADER_INFO)))
        .addMethod(
          getRequestMissingEntriesMethod(),
          io.grpc.stub.ServerCalls.asyncServerStreamingCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.MissingEntriesRequest,
              rs.raf.pds.faulttolerance.gRPC.LogEntry>(
                service, METHODID_REQUEST_MISSING_ENTRIES)))
        .addMethod(
          getCheckSyncStatusMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              rs.raf.pds.faulttolerance.gRPC.SyncStatusRequest,
              rs.raf.pds.faulttolerance.gRPC.SyncStatusResponse>(
                service, METHODID_CHECK_SYNC_STATUS)))
        .build();
  }

  private static abstract class ReplicatedLogServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ReplicatedLogServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return rs.raf.pds.faulttolerance.gRPC.ReplicatedLog.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ReplicatedLogService");
    }
  }

  private static final class ReplicatedLogServiceFileDescriptorSupplier
      extends ReplicatedLogServiceBaseDescriptorSupplier {
    ReplicatedLogServiceFileDescriptorSupplier() {}
  }

  private static final class ReplicatedLogServiceMethodDescriptorSupplier
      extends ReplicatedLogServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final String methodName;

    ReplicatedLogServiceMethodDescriptorSupplier(String methodName) {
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
      synchronized (ReplicatedLogServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ReplicatedLogServiceFileDescriptorSupplier())
              .addMethod(getAppendLogMethod())
              .addMethod(getGetLeaderInfoMethod())
              .addMethod(getRequestMissingEntriesMethod())
              .addMethod(getCheckSyncStatusMethod())
              .build();
        }
      }
    }
    return result;
  }
}
