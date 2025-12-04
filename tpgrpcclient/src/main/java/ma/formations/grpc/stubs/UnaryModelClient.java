package ma.formations.grpc.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;

public class UnaryModelClient {

    public static void main(String[] args) {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress("localhost", 9999)
                .usePlaintext()
                .build();
        CalculatorServiceGrpc.CalculatorServiceBlockingStub blockingStub =
                CalculatorServiceGrpc.newBlockingStub(channel);
        Calculator.UnaryRequest unaryRequest = Calculator.UnaryRequest.newBuilder()
                .setA(20)
                .setB(70)
                .build();
        Calculator.UnaryResponse response = blockingStub.sum(unaryRequest);
        System.out.println("Résultat reçu du serveur : " + response.getResult());
        channel.shutdown();
    }
}
