package hr.fer.tel.rassus.server.controllers;

import hr.fer.tel.rassus.server.beans.Reading;
import hr.fer.tel.rassus.server.beans.Sensor;
import hr.fer.tel.rassus.server.services.ReadingService;
import hr.fer.tel.rassus.server.services.SensorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/reading")
public class ReadingController {

    @Autowired
    private ReadingService readingService;

    @Autowired
    private SensorService sensorService;

    @PostMapping("/sensor/{sensorId}")
    public ResponseEntity<Void> createReadingForSensor(@PathVariable Long sensorId, @RequestBody Reading reading) {
        Optional<Sensor> sensorOptional = sensorService.getSensorById(sensorId);

        if (sensorOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        Sensor sensor = sensorOptional.get();
        reading.setSensor(sensor);
        Reading savedReading = readingService.saveReading(reading);

        String location = String.format("/api/reading/sensor/%d/%d", sensorId, savedReading.getId());
        HttpHeaders headers = new HttpHeaders();
        headers.add("Location", location);

        return new ResponseEntity<>(headers, HttpStatus.CREATED);
    }

    @GetMapping("/sensor/{sensorId}")
    public ResponseEntity<List<Reading>> getReadingsForSensor(@PathVariable Long sensorId) {
        List<Reading> readings = readingService.getAllReadingsForSensor(sensorId);

        if(readings.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(readings);
    }

}