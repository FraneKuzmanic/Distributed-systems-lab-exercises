package hr.fer.tel.rassus.server.services;

import hr.fer.tel.rassus.server.beans.Reading;
import hr.fer.tel.rassus.server.beans.Sensor;
import hr.fer.tel.rassus.server.repo.ReadingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ReadingService {

    @Autowired
    private ReadingRepository readingRepository;


    public List<Reading> getAllReadingsForSensor(Long sensorId) {
        return readingRepository.findBySensorId(sensorId);
    }

    public Optional<Reading> getReadingById(Long id) {
        return readingRepository.findById(id);
    }

    public Reading saveReading(Reading reading) {
        return readingRepository.save(reading);
    }

    public void deleteReading(Long id) {
        readingRepository.deleteById(id);
    }

    public Reading saveReadingForSensor(Reading reading, Sensor sensor) {
        reading.setSensor(sensor);
        return readingRepository.save(reading);
    }

}