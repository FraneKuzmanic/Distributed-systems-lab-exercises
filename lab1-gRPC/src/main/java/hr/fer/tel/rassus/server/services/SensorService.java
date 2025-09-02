package hr.fer.tel.rassus.server.services;

import hr.fer.tel.rassus.server.beans.Sensor;
import hr.fer.tel.rassus.server.repo.SensorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SensorService {
    @Autowired
    private SensorRepository sensorRepository;
    public Sensor registerSensor(Sensor sensor) {
        return sensorRepository.save(sensor);
    }
    public List<Sensor> getAllSensors() {
        return sensorRepository.findAll();
    }
    public Sensor findClosestSensor(double latitude, double longitude) {
        List<Sensor> sensors = sensorRepository.findAll();

        double shortestDistance = Double.MAX_VALUE;
        Sensor closestSensor = null;

        if(sensors.size() == 1){
            return null;
        }

        for (Sensor sensor : sensors) {
            if (sensor.getLatitude() == latitude && sensor.getLongitude() == longitude)
                continue;

            double distance = HaversineDistance(latitude, longitude, sensor.getLatitude(), sensor.getLongitude());
            if (distance < shortestDistance) {
                shortestDistance = distance;
                closestSensor = sensor;
            }
        }

        return closestSensor;
    }
    public Optional<Sensor> getSensorById(Long id) {
        return sensorRepository.findById(id);
    }
    public void deleteSensor(Long id) {
        sensorRepository.deleteById(id);
    }
    public static double HaversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371;

        double dlon = Math.toRadians(lon2 - lon1);
        double dlat = Math.toRadians(lat2 - lat1);

        double a = Math.pow(Math.sin(dlat / 2), 2) + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dlon / 2), 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distance = R * c;

        return distance;
    }
}
