package ma.formations.grpc.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

public class BidirectionalStreamingClient {

    public static void main(String[] args) throws InterruptedException {

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9999)
                .usePlaintext()
                .build();

        CalculatorServiceGrpc.CalculatorServiceStub asyncStub =
                CalculatorServiceGrpc.newStub(channel);

        StreamObserver<Calculator.BidirectionalStreamRequest> requestObserver;

        StreamObserver<Calculator.BidirectionalStreamResponse> responseObserver =
                new StreamObserver<>() {

                    @Override
                    public void onNext(Calculator.BidirectionalStreamResponse response) {
                        System.out.println("Réponse reçue : " + response.getResult());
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

        requestObserver = asyncStub.fullStream(responseObserver);

        // envoyer plusieurs messages
        requestObserver.onNext(Calculator.BidirectionalStreamRequest.newBuilder().setA(5).build());
        requestObserver.onNext(Calculator.BidirectionalStreamRequest.newBuilder().setA(7).build());
        requestObserver.onNext(Calculator.BidirectionalStreamRequest.newBuilder().setA(20).build());

        // fin
        requestObserver.onCompleted();

        Thread.sleep(1000);
        channel.shutdown();
    }
}
