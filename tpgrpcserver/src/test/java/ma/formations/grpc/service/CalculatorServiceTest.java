package ma.formations.grpc.service;

import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.inprocess.InProcessChannelBuilder;
import io.grpc.inprocess.InProcessServerBuilder;
import io.grpc.stub.StreamObserver;
import ma.formations.grpc.stubs.Calculator;
import ma.formations.grpc.stubs.CalculatorServiceGrpc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculatorServiceTest {

    private Server server;
    private ManagedChannel channel;

    @BeforeEach
    void start() throws Exception {
        String name = InProcessServerBuilder.generateName();
        server = InProcessServerBuilder.forName(name).addService(new CalculatorService()).build().start();
        channel = InProcessChannelBuilder.forName(name).build();
    }

    @AfterEach
    void stop() {
        channel.shutdownNow();
        server.shutdownNow();
    }

    @Test
    void unaryShouldReturnSum() {
        Calculator.UnaryResponse response = CalculatorServiceGrpc.newBlockingStub(channel)
                .sum(Calculator.UnaryRequest.newBuilder().setA(15).setB(35).build());

        assertEquals(50, response.getResult());
    }

    @Test
    void serverStreamingShouldSendTenResponses() {
        List<Double> results = new ArrayList<>();
        CalculatorServiceGrpc.newBlockingStub(channel)
                .getOperationStream(Calculator.ServerStreamRequest.newBuilder().setA(10).setB(20).build())
                .forEachRemaining(response -> results.add(response.getResult()));

        assertEquals(List.of(30.0, -10.0, 200.0, 0.5, 900.0, -1.0, -1.0, -1.0, -1.0, -1.0), results);
    }

    @Test
    void clientStreamingShouldReturnSumOfReceivedValues() throws Exception {
        Collector<Calculator.ClientStreamResponse> collector = new Collector<>();
        StreamObserver<Calculator.ClientStreamRequest> requests =
                CalculatorServiceGrpc.newStub(channel).performStream(collector);
        for (double value : new double[]{1, 2, 3}) {
            requests.onNext(Calculator.ClientStreamRequest.newBuilder().setA(value).build());
        }
        requests.onCompleted();

        Calculator.ClientStreamResponse response = collector.await().get(0);
        assertEquals(6, response.getResult());
        assertEquals(List.of(1.0, 2.0, 3.0), response.getReceivedDataList());
    }

    @Test
    void bidirectionalStreamingShouldReturnSquares() throws Exception {
        Collector<Calculator.BidirectionalStreamResponse> collector = new Collector<>();
        StreamObserver<Calculator.BidirectionalStreamRequest> requests =
                CalculatorServiceGrpc.newStub(channel).fullStream(collector);
        for (double value : new double[]{2, 3, 4}) {
            requests.onNext(Calculator.BidirectionalStreamRequest.newBuilder().setA(value).build());
        }
        requests.onCompleted();

        assertEquals(List.of(4.0, 9.0, 16.0), collector.await().stream()
                .map(Calculator.BidirectionalStreamResponse::getResult).toList());
    }

    private static class Collector<T> implements StreamObserver<T> {

        private final List<T> values = new ArrayList<>();
        private final CompletableFuture<List<T>> done = new CompletableFuture<>();

        List<T> await() throws Exception {
            return done.get(5, TimeUnit.SECONDS);
        }

        @Override
        public void onNext(T value) {
            values.add(value);
        }

        @Override
        public void onError(Throwable throwable) {
            done.completeExceptionally(throwable);
        }

        @Override
        public void onCompleted() {
            done.complete(values);
        }
    }
}
