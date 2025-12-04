package ma.formations.grpc.server;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import ma.formations.grpc.service.CalculatorService;

public class GrpcServer {
    public static void main(String[] args) throws Exception {

        Server server = ServerBuilder.forPort(9999)
                .addService(new CalculatorService())
                .build();

        server.start();
        System.out.println("gRPC Server started on port 9999");
        server.awaitTermination();
    }
}
