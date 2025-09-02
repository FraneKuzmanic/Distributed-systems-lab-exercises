package hr.fer.rassus.client;

import hr.fer.rassus.client.models.SensorReading;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import sensor.Sensor;
import sensor.SensorServiceGrpc;

public class SensorClient {
    private final ManagedChannel channel;
    private SensorServiceGrpc.SensorServiceBlockingStub neighborSensorServiceStub;
    public SensorClient(String ip, int port) {
        this.channel = ManagedChannelBuilder.forAddress(ip, port).usePlaintext().build();

        neighborSensorServiceStub = SensorServiceGrpc.newBlockingStub(channel);

    }

    public SensorReading requestNeighborSensorData(int sensorId) throws StatusRuntimeException {
        Sensor.SensorDataRequest request = Sensor.SensorDataRequest.newBuilder().setSensorId(sensorId).build();

        Sensor.SensorDataResponse response = neighborSensorServiceStub.requestSensorData(request);
        SensorReading neighborSensorReading = new SensorReading(
                response.getTemperature(),
                response.getPressure(),
                response.getHumidity(),
                response.getCO(),
                response.getNO2(),
                response.getSO2()
        );

        return neighborSensorReading;
    }


}
