package hr.fer.tel.rassus.sensor;

import com.google.gson.Gson;

import java.util.Objects;

public class Sensor {
    private static final Gson gson = new Gson();
    private int id;
    private String address;
    private int port;

    public Sensor(int id, String address, int port) {
        this.id = id;
        this.address = address;
        this.port = port;
    }

    public int getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public int getPort() {
        return port;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sensor that = (Sensor) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public static String toJson(Sensor model) {
        return gson.toJson(model);
    }

    public static Sensor fromJson(String json) {
        return gson.fromJson(json, Sensor.class);
    }
}
