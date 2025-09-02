package hr.fer.tel.rassus.server.beans;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class Reading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private double temperature;
    private double pressure;
    private double humidity;
    private double CO;
    private double NO2;
    private double SO2;
    @ManyToOne
    @JoinColumn(name = "sensor_id")
    @JsonIgnore
    private Sensor sensor;

    public Reading() {}

    public Reading(double temperature, double pressure, double humidity, double co, double no2, double so2) {
        this.temperature = temperature;
        this.pressure = pressure;
        this.humidity = humidity;
        this.CO = co;
        this.NO2 = no2;
        this.SO2 = so2;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getPressure() {
        return pressure;
    }

    public void setPressure(double pressure) {
        this.pressure = pressure;
    }

    public double getHumidity() {
        return humidity;
    }

    public void setHumidity(double humidity) {
        this.humidity = humidity;
    }

    public double getCo() {
        return CO;
    }

    public void setCo(double co) {
        this.CO = co;
    }

    public double getNo2() {
        return NO2;
    }

    public void setNo2(double no2) {
        this.NO2 = no2;
    }

    public double getSo2() {
        return SO2;
    }

    public void setSo2(double so2) {
        this.SO2 = so2;
    }

    public Sensor getSensor() {
        return sensor;
    }

    public void setSensor(Sensor sensor) {
        this.sensor = sensor;
    }

    @Override
    public String  toString() {
        return "Reading{" +
                "readingId=" + id +
                ", temperature=" + temperature +
                ", pressure=" + pressure +
                ", humidity=" + humidity +
                ", coLevel=" + CO +
                ", no2Level=" + NO2 +
                ", so2Level=" + SO2 +
                '}';
    }
}

