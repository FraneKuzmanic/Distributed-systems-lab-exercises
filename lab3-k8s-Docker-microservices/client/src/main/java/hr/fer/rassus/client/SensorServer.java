package hr.fer.rassus.client;

import hr.fer.rassus.client.models.SensorReading;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import sensor.Sensor;
import sensor.SensorServiceGrpc;

import java.io.IOException;
import java.util.logging.Logger;

public class SensorServer {
    private static final Logger LOGGER = Logger.getLogger(SensorServer.class.getName());
    private Server server;
    private final SensorImpl sensorImpl;

    public SensorServer(SensorImpl sensorImpl) throws IOException {
        this.sensorImpl = sensorImpl;
    }

    public void start(int port) throws IOException {
        server = ServerBuilder.forPort(port)
                .addService(new SensorServiceImpl())
                .build()
                .start();
        LOGGER.info("gRPCServer started, listening on " + port);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOGGER.warning("Shutting down gRPC server since JVM is shutting down");
            this.stop();
            LOGGER.info("Server shut down");
        }));
    }

    public void stop() {
        if (server != null) {
            server.shutdown();
        }
    }

    public void blockUntilShutdown() throws InterruptedException {
        if (server != null) {
            server.awaitTermination();
        }
    }

    class SensorServiceImpl extends SensorServiceGrpc.SensorServiceImplBase {

        @Override
        public void requestSensorData(Sensor.SensorDataRequest request,
                                      StreamObserver<Sensor.SensorDataResponse> responseObserver) {
            SensorReading reading = sensorImpl.getCurrentReading();
            Sensor.SensorDataResponse response = Sensor.SensorDataResponse.newBuilder()
                    .setTemperature(reading.getTemperature())
                    .setPressure(reading.getPressure())
                    .setHumidity(reading.getHumidity())
                    .setCO(reading.getCO())
                    .setNO2(reading.getNO2())
                    .setSO2(reading.getSO2())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
}
