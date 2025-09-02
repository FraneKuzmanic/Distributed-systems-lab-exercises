package hr.fer.rassus.client.models;

public class SensorReading {
    private double temperature;
    private double pressure;
    private double humidity;
    private double CO;
    private double NO2;
    private double SO2;

    public SensorReading() {
    }

    public SensorReading(double temperature, double pressure, double humidity, double CO, double NO2, double SO2) {
        this.temperature = temperature;
        this.pressure = pressure;
        this.humidity = humidity;
        this.CO = CO;
        this.NO2 = NO2;
        this.SO2 = SO2;
    }

    public SensorReading(final String entry) {
        if (entry != null) {
            String[] splittedEntry = entry.split(",", -1);
            if (!((splittedEntry[0] == null) || splittedEntry[0].isEmpty())) {
                temperature = Double.valueOf(splittedEntry[0]);
            }
            if (!((splittedEntry[1] == null) || splittedEntry[1].isEmpty())) {
                pressure = Double.valueOf(splittedEntry[1]);
            }
            if (!((splittedEntry[2] == null) || splittedEntry[2].isEmpty())) {
                humidity = Double.valueOf(splittedEntry[2]);
            }
            if (!((splittedEntry[3] == null) || splittedEntry[3].isEmpty())) {
                CO = Double.valueOf(splittedEntry[3]);
            }
            if (!((splittedEntry[4] == null) || splittedEntry[4].isEmpty())) {
                NO2 = Double.valueOf(splittedEntry[4]);
            }
            if (!((splittedEntry[5] == null) || splittedEntry[5].isEmpty())) {
                SO2 = Double.valueOf(splittedEntry[5]);
            }
        }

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

    public double getCO() {
        return CO;
    }

    public void setCO(double CO) {
        this.CO = CO;
    }

    public double getNO2() {
        return NO2;
    }

    public void setNO2(double NO2) {
        this.NO2 = NO2;
    }

    public double getSO2() {
        return SO2;
    }

    public void setSO2(double SO2) {
        this.SO2 = SO2;
    }
    @Override
    public String toString() {
        return "{" +
                "temperature=" + temperature +
                ", pressure=" + pressure +
                ", humidity=" + humidity +
                ", CO=" + CO +
                ", NO2=" + NO2 +
                ", SO2=" + SO2 +
                '}';
    }
}
