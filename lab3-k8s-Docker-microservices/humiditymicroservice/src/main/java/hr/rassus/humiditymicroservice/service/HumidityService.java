package hr.rassus.humiditymicroservice.service;

import hr.rassus.humiditymicroservice.domain.HumidityData;
import hr.rassus.humiditymicroservice.dto.HumidityDataDto;
import hr.rassus.humiditymicroservice.repo.HumidityRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HumidityService {

    private final HumidityRepo humidityRepo;
    private final ResourceLoader resourceLoader;

    @Autowired
    public HumidityService(HumidityRepo humidityRepo, ResourceLoader resourceLoader) {
        this.humidityRepo = humidityRepo;
        this.resourceLoader = resourceLoader;
    }

    public HumidityDataDto getHumidityData() {
        try {
            HumidityData humidityData = readHumidityDataFromCSV();
            System.out.println("Successfully read humidity data");
            saveHumidityData(humidityData);
            return new HumidityDataDto("Humidity", humidityData.getUnit(), humidityData.getHumidityValue());
        } catch (IOException e) {
            // Handle the exception (e.g., log it or return an error response)
            e.printStackTrace();
            System.out.println("Failed to read humidity data");
        }
        return null;
    }

    private HumidityData readHumidityDataFromCSV() throws IOException {
        List<String> allLines = Files.readAllLines(Paths.get("/app/data/mjerenja.csv"));
        allLines.removeFirst();

        long brojAktivnihSekundi = System.currentTimeMillis() / 1000L;
        int lineToRead = (int) ((brojAktivnihSekundi % 100) + 1);

        String line = allLines.get(lineToRead - 1);
        String[] data = line.split(",");

        Integer value = Integer.parseInt(data[0]);

        return new HumidityData("%", value); // Replace with your HumidityData class and unit
    }

    private void saveHumidityData(HumidityData humidityData) {
        humidityRepo.save(humidityData);
    }

    public ResponseEntity<List<HumidityDataDto>> getAllHumidityData() {
        List<HumidityData> humidityDataList = humidityRepo.findAll();

        List<HumidityDataDto> humidityDataDtoList = humidityDataList.stream()
                .map(humidityData -> new HumidityDataDto("Humidity", humidityData.getUnit(), humidityData.getHumidityValue()))
                .collect(Collectors.toList());

        return new ResponseEntity<>(humidityDataDtoList, HttpStatus.OK);
    }
}
