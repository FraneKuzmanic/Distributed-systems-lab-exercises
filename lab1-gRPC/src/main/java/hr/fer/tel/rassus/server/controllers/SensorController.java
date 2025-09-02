package hr.fer.tel.rassus.server.controllers;

import hr.fer.tel.rassus.server.beans.Sensor;
import hr.fer.tel.rassus.server.beans.SensorRegisterRequest;
import hr.fer.tel.rassus.server.services.SensorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/sensor")
public class SensorController {

    @Autowired
    public SensorService sensorService;

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody SensorRegisterRequest request){

        Sensor sensor = new Sensor(request.getLatitude(), request.getLongitude(), request.getIp(), request.getPort());

        sensor = sensorService.registerSensor(sensor);

        if (sensor.getId() != null) {
            String location = String.format("/api/sensors/%d", sensor.getId());
            HttpHeaders headers = new HttpHeaders();
            headers.add("Location", location);
            return new ResponseEntity<>(headers, HttpStatus.CREATED);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/allSensors")
    public ResponseEntity<List<Sensor>> getAllSensors() {
        List<Sensor> sensors = sensorService.getAllSensors();
        return ResponseEntity.ok(sensors);
    }

    @GetMapping("/{sensorId}/nearest")
    public ResponseEntity<Sensor> findNearestSensor(@PathVariable Long sensorId) {
        Optional<Sensor> sensorOptional = sensorService.getSensorById(sensorId);

        if (!sensorOptional.isPresent()) {
            ResponseEntity.noContent().build();
        }

        Sensor sensor = sensorOptional.get();
        Sensor closestSensor = sensorService.findClosestSensor(sensor.getLatitude(), sensor.getLongitude());
        if (closestSensor != null) {
            return new ResponseEntity<>(closestSensor, HttpStatus.OK);
        } else {
            return ResponseEntity.noContent().build();
        }
    }

}
