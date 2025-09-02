package hr.rassus.aggregatormicroservice.controller;

import hr.rassus.aggregatormicroservice.dto.AggregatedDataDto;
import hr.rassus.aggregatormicroservice.dto.HumidityDataDto;
import hr.rassus.aggregatormicroservice.dto.TempDataDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/aggregation")
public class AggregationController {

    @Value("${temperature-unit}")
    private String temperatureUnit;

    @Value("${temperature.service.url}")
    private String temperatureURL;

    @Value("${humidity.service.url}")
    private String humidityURL;

    @Autowired
    RestTemplate restTemplate;


    @GetMapping("/get-aggregated-data")
    public ResponseEntity<AggregatedDataDto> getAggregatedData() {
        String urlTemperature = temperatureURL + "/get-temperature-data";

        TempDataDto tempDataDto = restTemplate.getForObject(urlTemperature, TempDataDto.class);

        String urlHumidity = humidityURL + "/get-humidity-data";
        HumidityDataDto humidityDataDto = restTemplate.getForObject(urlHumidity, HumidityDataDto.class);

        if (temperatureUnit.equals("K")) {
            tempDataDto.setValue(tempDataDto.getValue() + 273);
            tempDataDto.setUnit("K");
        }

        AggregatedDataDto aggregatedDataDto = new AggregatedDataDto(tempDataDto, humidityDataDto);

        return new ResponseEntity<>(aggregatedDataDto, HttpStatus.OK);
    }
}
