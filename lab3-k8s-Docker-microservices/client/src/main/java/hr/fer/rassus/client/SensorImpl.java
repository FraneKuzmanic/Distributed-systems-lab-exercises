package hr.fer.rassus.client;

import hr.fer.rassus.client.models.SensorReading;
import hr.fer.rassus.client.models.SensorRegisterRequest;
import hr.fer.rassus.client.models.Sensor;
import io.grpc.StatusRuntimeException;
import org.springframework.http.HttpStatus;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Random;
import java.util.logging.Logger;

import static java.lang.System.exit;
import static java.lang.Thread.sleep;

public class SensorImpl {
    private static final Logger LOGGER = Logger.getLogger(SensorImpl.class.getName());
    private int port;
    private String ip = "127.0.0.1";
    private double latitude;
    private double longitude;
    private SensorReading currentReading;
    private int id;
    private long startTime;
    private SensorServer sensorServer;
    private SensorClient sensorClient;
    private SensorReading neighbourSensorReading;
    private Sensor nearestNeighbourSensor;
    private boolean foundNeighbour=false;
    RetrofitConfig.SensorApi sensorApi = RetrofitConfig.getSensorApi();
    public SensorImpl(int port){
        this.port = port;
        this.startTime = System.currentTimeMillis();
        Random rand = new Random();
        this.latitude = 45.75 + (45.85 - 45.75) * rand.nextDouble();
        this.longitude = 15.87 + (16.00 - 15.87) * rand.nextDouble();
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public SensorReading getCurrentReading() {
        return this.currentReading;
    }
    public void setCurrentReading(SensorReading currentReading) {
        this.currentReading = currentReading;
    }

    public void loadReading(){
        try {
            long currentTime = System.currentTimeMillis();
            long activeSeconds = ((currentTime - startTime) / 1000);
            int lineNumber = (int) (activeSeconds % 100);

            String reading = Files.readAllLines(
                    Paths.get("C:/Users/Frane/intellij projekti/client/src/main/resources/readingsCSV.csv")).get(
                    lineNumber);
            currentReading = new SensorReading(reading);

            LOGGER.info("Current reading from a sensor:" + currentReading);
        } catch (IOException ex) {
            System.err.println("Exception caught while reading from CSV: " + ex);
        }

    }

    public void register(){
        SensorRegisterRequest sensor = new SensorRegisterRequest(this.latitude, this.longitude, this.ip, this.port);

        Call<Void> call = sensorApi.registerSensor(sensor);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    String locationHeader = response.headers().get("Location");
                    if (locationHeader != null) {
                        // Extract the sensor ID from the "Location" header
                        String[] parts = locationHeader.split("/");
                        String sensorId = parts[parts.length - 1];
                        id = Integer.parseInt(sensorId);
                        LOGGER.info("Sensor registered with ID " + sensorId + " and coordinates: " +  "(" + latitude + ", " + longitude + ")");
                    } else {
                        LOGGER.warning("No ID found in Location header.");
                    }
                } else {
                    LOGGER.severe("Failed to register sensor: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                LOGGER.severe("Failed to register sensor: " + t.getMessage());
            }
        });
    }

    public void findNearestNeighbour(){
        Call<Sensor> call = sensorApi.getNearestSensor(id);
        call.enqueue(new Callback<Sensor>() {
            @Override
            public void onResponse(Call<Sensor> call, Response<Sensor> response) {
                if (response.isSuccessful() && response.body() != null) {
                    nearestNeighbourSensor = response.body();
                    foundNeighbour = true;
                    LOGGER.info("Found nearest sensor with ID " + nearestNeighbourSensor.getId() +
                            " at location (" + nearestNeighbourSensor.getLatitude() +
                            ", " + nearestNeighbourSensor.getLongitude() + ")");
                } else if (response.code() == HttpStatus.NO_CONTENT.value()) {
                    foundNeighbour=false;
                    LOGGER.warning("No nearest sensor found.");
                } else {
                    foundNeighbour=false;
                    LOGGER.warning("Failed to find nearest sensor: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Sensor> call, Throwable t) {
                LOGGER.severe("Error in finding nearest sensor: " + t.getMessage());
            }
        });
    }

    public void requestNeighbourSensorData(){
        try{
            sensorClient = new SensorClient(nearestNeighbourSensor.getIp(),nearestNeighbourSensor.getPort());
            neighbourSensorReading = sensorClient.requestNeighborSensorData(this.id);
            LOGGER.info("Got a reading from a nearest neighbour sensor: " + neighbourSensorReading);
        } catch(StatusRuntimeException e){
            LOGGER.warning("Failed to get data from nearest sensor. gRPC connection closed. Moving forward without a neighbour");
            foundNeighbour=false;
        }
    }

    public void calibrateReading(){
        if (neighbourSensorReading.getTemperature() > 0 && currentReading.getTemperature() > 0) {
            double calibratedTemperature = (currentReading.getTemperature() + neighbourSensorReading.getTemperature()) / 2;
            currentReading.setTemperature(calibratedTemperature);
        }
        if (neighbourSensorReading.getPressure() > 0 && currentReading.getPressure() > 0) {
            double calibratedPressure = (currentReading.getPressure() + neighbourSensorReading.getPressure()) / 2;
            currentReading.setPressure(calibratedPressure);
        }
        if (neighbourSensorReading.getHumidity() > 0 && currentReading.getHumidity() > 0) {
            double calibratedHumidity = (currentReading.getHumidity() + neighbourSensorReading.getHumidity()) / 2;
            currentReading.setHumidity(calibratedHumidity);
        }
        if (neighbourSensorReading.getCO() > 0 && currentReading.getCO() > 0) {
            double calibratedCOLevel = (currentReading.getCO() + neighbourSensorReading.getCO()) / 2;
            currentReading.setCO(calibratedCOLevel);
        }
        if (neighbourSensorReading.getNO2() > 0 && currentReading.getNO2() > 0) {
            double calibratedNO2Level = (currentReading.getNO2() + neighbourSensorReading.getNO2()) / 2;
            currentReading.setNO2(calibratedNO2Level);
        }
        if (neighbourSensorReading.getSO2() > 0 && currentReading.getSO2() > 0) {
            double calibratedSO2Level = (currentReading.getSO2() + neighbourSensorReading.getSO2()) / 2;
            currentReading.setSO2(calibratedSO2Level);
        }

        LOGGER.info("Reading after calibration: " + currentReading);
    }

    public void sendReading(){
        Call<Void> call = sensorApi.sendReading(id, currentReading);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    String locationHeader = response.headers().get("Location");
                    if (locationHeader != null) {
                        LOGGER.info("Reading created at: " + locationHeader);
                    } else {
                        LOGGER.info("Reading created, but no Location header found.");
                    }
                    LOGGER.info("Sensor reading sent successfully.");
                } else {
                    LOGGER.warning("Failed to send sensor reading: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                LOGGER.severe("Error sending sensor reading: " + t.getMessage());
            }
        });
    }

    private void shutdownConnectionsAndServer() {
        try {
            if (sensorServer != null) {
                sensorServer.stop();
            }
        } catch (Exception e) {
            LOGGER.severe("error " + e.getMessage());
        } finally {
            exit(0);
        }
    }

    public void start() throws IOException, InterruptedException {
        register();
        sensorServer = new SensorServer(this);
        new Thread(() -> {
            try {
                sensorServer.start(this.port);
            } catch (IOException e) {
                LOGGER.severe("Failed to start the gRPC server: " + e.getMessage());
            }
        }).start();
        sleep(2000);
        findNearestNeighbour();
        sleep(2000);
        while(true) {
            loadReading();
            sleep(2000);
            if (foundNeighbour) {
                requestNeighbourSensorData();
                sleep(2000);
                if (foundNeighbour) {
                    calibrateReading();
                }
            }
            sendReading();
            sleep(2000);
            System.out.println();
        }
    }

    @Override
    public String toString() {
        return "SensorClient{" +
                "latitude=" + latitude +
                ", longitude=" + longitude +
                ", ip='" + ip + '\'' +
                ", port=" + port +
                ", id=" + id +
                ", startTime=" + startTime +
                ", currentReading=" + (currentReading != null ? currentReading.toString() : "null") +
                '}';
    }
}
