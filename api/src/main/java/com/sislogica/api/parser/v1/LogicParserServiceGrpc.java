package com.sislogica.api.parser.v1;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * LogicParserService fornece análise sintática formal (AST) e validação semântica
 * de equivalências entre fórmulas da lógica proposicional clássica.
 * </pre>
 */
@javax.annotation.processing.Generated(
    value = "by gRPC proto compiler (version 1.65.1)",
    comments = "Source: sislogica/parser/v1/parser.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class LogicParserServiceGrpc {

  private LogicParserServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "sislogica.parser.v1.LogicParserService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.sislogica.api.parser.v1.ParseExpressionRequest,
      com.sislogica.api.parser.v1.ParseExpressionResponse> getParseExpressionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ParseExpression",
      requestType = com.sislogica.api.parser.v1.ParseExpressionRequest.class,
      responseType = com.sislogica.api.parser.v1.ParseExpressionResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.sislogica.api.parser.v1.ParseExpressionRequest,
      com.sislogica.api.parser.v1.ParseExpressionResponse> getParseExpressionMethod() {
    io.grpc.MethodDescriptor<com.sislogica.api.parser.v1.ParseExpressionRequest, com.sislogica.api.parser.v1.ParseExpressionResponse> getParseExpressionMethod;
    if ((getParseExpressionMethod = LogicParserServiceGrpc.getParseExpressionMethod) == null) {
      synchronized (LogicParserServiceGrpc.class) {
        if ((getParseExpressionMethod = LogicParserServiceGrpc.getParseExpressionMethod) == null) {
          LogicParserServiceGrpc.getParseExpressionMethod = getParseExpressionMethod =
              io.grpc.MethodDescriptor.<com.sislogica.api.parser.v1.ParseExpressionRequest, com.sislogica.api.parser.v1.ParseExpressionResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ParseExpression"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.sislogica.api.parser.v1.ParseExpressionRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.sislogica.api.parser.v1.ParseExpressionResponse.getDefaultInstance()))
              .setSchemaDescriptor(new LogicParserServiceMethodDescriptorSupplier("ParseExpression"))
              .build();
        }
      }
    }
    return getParseExpressionMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.sislogica.api.parser.v1.ValidateEquivalenceRequest,
      com.sislogica.api.parser.v1.ValidateEquivalenceResponse> getValidateEquivalenceMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ValidateEquivalence",
      requestType = com.sislogica.api.parser.v1.ValidateEquivalenceRequest.class,
      responseType = com.sislogica.api.parser.v1.ValidateEquivalenceResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.sislogica.api.parser.v1.ValidateEquivalenceRequest,
      com.sislogica.api.parser.v1.ValidateEquivalenceResponse> getValidateEquivalenceMethod() {
    io.grpc.MethodDescriptor<com.sislogica.api.parser.v1.ValidateEquivalenceRequest, com.sislogica.api.parser.v1.ValidateEquivalenceResponse> getValidateEquivalenceMethod;
    if ((getValidateEquivalenceMethod = LogicParserServiceGrpc.getValidateEquivalenceMethod) == null) {
      synchronized (LogicParserServiceGrpc.class) {
        if ((getValidateEquivalenceMethod = LogicParserServiceGrpc.getValidateEquivalenceMethod) == null) {
          LogicParserServiceGrpc.getValidateEquivalenceMethod = getValidateEquivalenceMethod =
              io.grpc.MethodDescriptor.<com.sislogica.api.parser.v1.ValidateEquivalenceRequest, com.sislogica.api.parser.v1.ValidateEquivalenceResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ValidateEquivalence"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.sislogica.api.parser.v1.ValidateEquivalenceRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.sislogica.api.parser.v1.ValidateEquivalenceResponse.getDefaultInstance()))
              .setSchemaDescriptor(new LogicParserServiceMethodDescriptorSupplier("ValidateEquivalence"))
              .build();
        }
      }
    }
    return getValidateEquivalenceMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static LogicParserServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LogicParserServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<LogicParserServiceStub>() {
        @java.lang.Override
        public LogicParserServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new LogicParserServiceStub(channel, callOptions);
        }
      };
    return LogicParserServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static LogicParserServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LogicParserServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<LogicParserServiceBlockingStub>() {
        @java.lang.Override
        public LogicParserServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new LogicParserServiceBlockingStub(channel, callOptions);
        }
      };
    return LogicParserServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static LogicParserServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<LogicParserServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<LogicParserServiceFutureStub>() {
        @java.lang.Override
        public LogicParserServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new LogicParserServiceFutureStub(channel, callOptions);
        }
      };
    return LogicParserServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * LogicParserService fornece análise sintática formal (AST) e validação semântica
   * de equivalências entre fórmulas da lógica proposicional clássica.
   * </pre>
   */
  public interface AsyncService {

    /**
     * <pre>
     * ParseExpression analisa sintaticamente uma fórmula proposicional e retorna suas variáveis e AST em JSON.
     * </pre>
     */
    default void parseExpression(com.sislogica.api.parser.v1.ParseExpressionRequest request,
        io.grpc.stub.StreamObserver<com.sislogica.api.parser.v1.ParseExpressionResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getParseExpressionMethod(), responseObserver);
    }

    /**
     * <pre>
     * ValidateEquivalence compara as tabelas-verdade de duas fórmulas proposicionais e retorna eventual contraexemplo.
     * </pre>
     */
    default void validateEquivalence(com.sislogica.api.parser.v1.ValidateEquivalenceRequest request,
        io.grpc.stub.StreamObserver<com.sislogica.api.parser.v1.ValidateEquivalenceResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getValidateEquivalenceMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service LogicParserService.
   * <pre>
   * LogicParserService fornece análise sintática formal (AST) e validação semântica
   * de equivalências entre fórmulas da lógica proposicional clássica.
   * </pre>
   */
  public static abstract class LogicParserServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return LogicParserServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service LogicParserService.
   * <pre>
   * LogicParserService fornece análise sintática formal (AST) e validação semântica
   * de equivalências entre fórmulas da lógica proposicional clássica.
   * </pre>
   */
  public static final class LogicParserServiceStub
      extends io.grpc.stub.AbstractAsyncStub<LogicParserServiceStub> {
    private LogicParserServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LogicParserServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LogicParserServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * ParseExpression analisa sintaticamente uma fórmula proposicional e retorna suas variáveis e AST em JSON.
     * </pre>
     */
    public void parseExpression(com.sislogica.api.parser.v1.ParseExpressionRequest request,
        io.grpc.stub.StreamObserver<com.sislogica.api.parser.v1.ParseExpressionResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getParseExpressionMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * ValidateEquivalence compara as tabelas-verdade de duas fórmulas proposicionais e retorna eventual contraexemplo.
     * </pre>
     */
    public void validateEquivalence(com.sislogica.api.parser.v1.ValidateEquivalenceRequest request,
        io.grpc.stub.StreamObserver<com.sislogica.api.parser.v1.ValidateEquivalenceResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getValidateEquivalenceMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service LogicParserService.
   * <pre>
   * LogicParserService fornece análise sintática formal (AST) e validação semântica
   * de equivalências entre fórmulas da lógica proposicional clássica.
   * </pre>
   */
  public static final class LogicParserServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<LogicParserServiceBlockingStub> {
    private LogicParserServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LogicParserServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LogicParserServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * ParseExpression analisa sintaticamente uma fórmula proposicional e retorna suas variáveis e AST em JSON.
     * </pre>
     */
    public com.sislogica.api.parser.v1.ParseExpressionResponse parseExpression(com.sislogica.api.parser.v1.ParseExpressionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getParseExpressionMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * ValidateEquivalence compara as tabelas-verdade de duas fórmulas proposicionais e retorna eventual contraexemplo.
     * </pre>
     */
    public com.sislogica.api.parser.v1.ValidateEquivalenceResponse validateEquivalence(com.sislogica.api.parser.v1.ValidateEquivalenceRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getValidateEquivalenceMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service LogicParserService.
   * <pre>
   * LogicParserService fornece análise sintática formal (AST) e validação semântica
   * de equivalências entre fórmulas da lógica proposicional clássica.
   * </pre>
   */
  public static final class LogicParserServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<LogicParserServiceFutureStub> {
    private LogicParserServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected LogicParserServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new LogicParserServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * ParseExpression analisa sintaticamente uma fórmula proposicional e retorna suas variáveis e AST em JSON.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.sislogica.api.parser.v1.ParseExpressionResponse> parseExpression(
        com.sislogica.api.parser.v1.ParseExpressionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getParseExpressionMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * ValidateEquivalence compara as tabelas-verdade de duas fórmulas proposicionais e retorna eventual contraexemplo.
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.sislogica.api.parser.v1.ValidateEquivalenceResponse> validateEquivalence(
        com.sislogica.api.parser.v1.ValidateEquivalenceRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getValidateEquivalenceMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_PARSE_EXPRESSION = 0;
  private static final int METHODID_VALIDATE_EQUIVALENCE = 1;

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
        case METHODID_PARSE_EXPRESSION:
          serviceImpl.parseExpression((com.sislogica.api.parser.v1.ParseExpressionRequest) request,
              (io.grpc.stub.StreamObserver<com.sislogica.api.parser.v1.ParseExpressionResponse>) responseObserver);
          break;
        case METHODID_VALIDATE_EQUIVALENCE:
          serviceImpl.validateEquivalence((com.sislogica.api.parser.v1.ValidateEquivalenceRequest) request,
              (io.grpc.stub.StreamObserver<com.sislogica.api.parser.v1.ValidateEquivalenceResponse>) responseObserver);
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
          getParseExpressionMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.sislogica.api.parser.v1.ParseExpressionRequest,
              com.sislogica.api.parser.v1.ParseExpressionResponse>(
                service, METHODID_PARSE_EXPRESSION)))
        .addMethod(
          getValidateEquivalenceMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.sislogica.api.parser.v1.ValidateEquivalenceRequest,
              com.sislogica.api.parser.v1.ValidateEquivalenceResponse>(
                service, METHODID_VALIDATE_EQUIVALENCE)))
        .build();
  }

  private static abstract class LogicParserServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    LogicParserServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.sislogica.api.parser.v1.ParserProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("LogicParserService");
    }
  }

  private static final class LogicParserServiceFileDescriptorSupplier
      extends LogicParserServiceBaseDescriptorSupplier {
    LogicParserServiceFileDescriptorSupplier() {}
  }

  private static final class LogicParserServiceMethodDescriptorSupplier
      extends LogicParserServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    LogicParserServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (LogicParserServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new LogicParserServiceFileDescriptorSupplier())
              .addMethod(getParseExpressionMethod())
              .addMethod(getValidateEquivalenceMethod())
              .build();
        }
      }
    }
    return result;
  }
}
