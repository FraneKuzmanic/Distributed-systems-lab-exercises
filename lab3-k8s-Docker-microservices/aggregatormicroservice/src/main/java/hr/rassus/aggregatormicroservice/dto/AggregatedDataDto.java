package hr.rassus.aggregatormicroservice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AggregatedDataDto {

    @JsonProperty("temperatureData")
    private TempDataDto temperatureData;

    @JsonProperty("humidityData")
    private HumidityDataDto humidityData;

    public AggregatedDataDto() {
    }

    public AggregatedDataDto(TempDataDto temperatureData, HumidityDataDto humidityData) {
        this.temperatureData = temperatureData;
        this.humidityData = humidityData;
    }

    public TempDataDto getTemperatureData() {
        return temperatureData;
    }

    public void setTemperatureData(TempDataDto temperatureData) {
        this.temperatureData = temperatureData;
    }

    public HumidityDataDto getHumidityData() {
        return humidityData;
    }

    public void setHumidityData(HumidityDataDto humidityData) {
        this.humidityData = humidityData;
    }

    @Override
    public String toString() {
        return "AggregatedDataDto{" +
                "temperatureData=" + temperatureData +
                ", humidityData=" + humidityData +
                '}';
    }


}

