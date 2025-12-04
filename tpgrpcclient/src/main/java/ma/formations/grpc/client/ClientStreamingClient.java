package ma.formations.grpc.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

public class ClientStreamingClient {
    public static void main(String[] args) throws InterruptedException {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9999)
                .usePlaintext()
                .build();
        CalculatorServiceGrpc.CalculatorServiceStub asyncStub =
                CalculatorServiceGrpc.newStub(channel);
        StreamObserver<Calculator.ClientStreamResponse> responseObserver =
                new StreamObserver<>() {
                    @Override
                    public void onNext(Calculator.ClientStreamResponse response) {
                        System.out.println("Somme totale : " + response.getResult());
                        System.out.println("Valeurs reçues : " + response.getReceivedDataList());
                    }
                    @Override
                    public void onError(Throwable t) {
                        System.out.println("Error: " + t.getMessage());
                    }
                    @Override
                    public void onCompleted() {
                        System.out.println("Stream terminé");
                    }
                };
        StreamObserver<Calculator.ClientStreamRequest> requestObserver =
                asyncStub.performStream(responseObserver);
        requestObserver.onNext(Calculator.ClientStreamRequest.newBuilder().setA(10).build());
        requestObserver.onNext(Calculator.ClientStreamRequest.newBuilder().setA(20).build());
        requestObserver.onNext(Calculator.ClientStreamRequest.newBuilder().setA(5).build());
        requestObserver.onCompleted();
        Thread.sleep(1000); // attendre la réponse
        channel.shutdown();
    }
}
