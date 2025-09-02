package hr.rassus.temperaturemicroservice.service;

import hr.rassus.temperaturemicroservice.domain.TemperatureData;
import hr.rassus.temperaturemicroservice.dto.TempDataDto;
import hr.rassus.temperaturemicroservice.repo.TemperatureRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TemperatureService {

    @Autowired
    private TemperatureRepo temperatureRepo;

    @Autowired
    private ResourceLoader resourceLoader;
    public TempDataDto getTempData() {
        try {
            TemperatureData tempData = readTemperatureDataFromCSV();
            System.out.println("uspjelo");
            saveTemperatureData(tempData);
            return new TempDataDto("Temperature", tempData.getUnit(), tempData.getTempValue());
        } catch (IOException e) {
            // Handle the exception (e.g., log it or return an error response)
            e.printStackTrace();
            System.out.println("NIJE uspjelo");
        }
        return null;
    }

    private TemperatureData readTemperatureDataFromCSV() throws IOException {
        List<String> allLines = Files.readAllLines(Paths.get("/app/data/mjerenja.csv"));
        allLines.removeFirst();

        long brojAktivnihSekundi = System.currentTimeMillis() / 1000L;
        int lineToRead = (int) ((brojAktivnihSekundi % 100) + 1);

        String line = allLines.get(lineToRead - 1);
        String[] data = line.split(",");

        Integer value = Integer.parseInt(data[0]);

        return new TemperatureData("C", value);
    }

    private void saveTemperatureData(TemperatureData tempData) {
        temperatureRepo.save(tempData);
    }


    public ResponseEntity<List<TempDataDto>> getAllTempData() {
        List<TemperatureData> temperatureDataList = temperatureRepo.findAll();

        List<TempDataDto> tempDataDtoList = temperatureDataList.stream()
                .map(tempData -> new TempDataDto("Temperature", tempData.getUnit(), tempData.getTempValue()))
                .collect(Collectors.toList());

        return new ResponseEntity<>(tempDataDtoList, HttpStatus.OK);
    }
}
