package ma.formations.grpc.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

public class ServerStreamingClient {

    public static void main(String[] args) {

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9999)
                .usePlaintext()
                .build();

        CalculatorServiceGrpc.CalculatorServiceBlockingStub blockingStub =
                CalculatorServiceGrpc.newBlockingStub(channel);

        Calculator.ServerStreamRequest request = Calculator.ServerStreamRequest.newBuilder()
                .setA(20)
                .setB(5)
                .build();
        blockingStub.getOperationStream(request)
                .forEachRemaining(response -> {
                    System.out.println("Operation : " + response.getType());
                    System.out.println("Résultat  : " + response.getResult());
                    System.out.println("-----------------------------");
                });

        channel.shutdown();
    }
}
