package ma.formations.grpc.service;

import io.grpc.stub.StreamObserver;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

import java.util.ArrayList;
import java.util.List;

public class CalculatorService extends CalculatorServiceGrpc.CalculatorServiceImplBase {

    @Override
    public void sum(Calculator.UnaryRequest request,
                    StreamObserver<Calculator.UnaryResponse> responseObserver) {

        double a = request.getA();
        double b = request.getB();
        double result = a + b;

        Calculator.UnaryResponse response = Calculator.UnaryResponse.newBuilder()
                .setA(a)
                .setB(b)
                .setResult(result)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getOperationStream(Calculator.ServerStreamRequest request,
                                   StreamObserver<Calculator.ServerStreamResponse> responseObserver) {

        double a = request.getA();
        double b = request.getB();

        // SUM
        responseObserver.onNext(
                Calculator.ServerStreamResponse.newBuilder()
                        .setA(a)
                        .setB(b)
                        .setResult(a + b)
                        .setType("SUM")
                        .build()
        );
        responseObserver.onNext(
                Calculator.ServerStreamResponse.newBuilder()
                        .setA(a)
                        .setB(b)
                        .setResult(a - b)
                        .setType("SUB")
                        .build()
        );
        responseObserver.onNext(
                Calculator.ServerStreamResponse.newBuilder()
                        .setA(a)
                        .setB(b)
                        .setResult(a * b)
                        .setType("MUL")
                        .build()
        );
        responseObserver.onNext(
                Calculator.ServerStreamResponse.newBuilder()
                        .setA(a)
                        .setB(b)
                        .setResult(b != 0 ? a / b : 0)
                        .setType("DIV")
                        .build()
        );
        responseObserver.onCompleted();
    }

    @Override
    public StreamObserver<Calculator.ClientStreamRequest> performStream(
            StreamObserver<Calculator.ClientStreamResponse> responseObserver) {
        return new StreamObserver<>() {
            List<Double> values = new ArrayList<>();
            double sum = 0;
            @Override
            public void onNext(Calculator.ClientStreamRequest request) {
                double value = request.getA();
                values.add(value);
                sum += value;
            }
            @Override
            public void onError(Throwable t) {
                System.out.println("Error: " + t.getMessage());
            }
            @Override
            public void onCompleted() {
                Calculator.ClientStreamResponse response =
                        Calculator.ClientStreamResponse.newBuilder()
                                .setResult(sum)
                                .addAllReceivedData(values)
                                .build();
                responseObserver.onNext(response);
                responseObserver.onCompleted();
            }
        };
    }
    @Override
    public StreamObserver<Calculator.BidirectionalStreamRequest> fullStream(
            StreamObserver<Calculator.BidirectionalStreamResponse> responseObserver) {

        return new StreamObserver<>() {

            @Override
            public void onNext(Calculator.BidirectionalStreamRequest request) {
                double value = request.getA();
                double result = value * 2;

                Calculator.BidirectionalStreamResponse response =
                        Calculator.BidirectionalStreamResponse.newBuilder()
                                .setResult(result)
                                .build();
                responseObserver.onNext(response);
            }
            @Override
            public void onError(Throwable t) {
                System.out.println("Bidirectional stream error: " + t.getMessage());
            }
            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
                System.out.println("Bidi stream terminé");
            }
        };
    }

}
