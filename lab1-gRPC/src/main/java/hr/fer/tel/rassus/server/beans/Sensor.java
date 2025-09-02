package hr.fer.tel.rassus.server.beans;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Sensor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private double latitude;
    private double longitude;
    private String ip;
    private int port;
    @OneToMany(mappedBy = "sensor", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Reading> readings = new ArrayList<>();

    public Sensor() {
    }

    public Sensor(double latitude, double longitude, String ip, int port) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.ip = ip;
        this.port = port;
    }

    public List<Reading> getReadings() {
        return readings;
    }

    public void setReadings(List<Reading> readings) {
        this.readings = readings;
    }

    public void addReading(Reading reading) {
        readings.add(reading);
        reading.setSensor(this);
    }

    public void removeReading(Reading reading) {
        readings.remove(reading);
        reading.setSensor(null);
    }

    public double getLatitude() {
        return latitude;
    }

    public Long getId() {
        return id;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    @Override
    public String toString() {
        return "Sensor{" +
                "sensorId=" + id +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", ipAddress='" + ip + '\'' +
                ", port=" + port +
                '}';
    }
}
