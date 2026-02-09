package com.aspora.weather.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalWeatherResponse {
    private Hourly hourly;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Hourly {
        private List<String> time;

        @JsonProperty("precipitation_probability")
        private List<Double> precipitation; // mm

        @JsonProperty("wind_speed_10m")
        private List<Double> windSpeed; // km/h

        @JsonProperty("temperature_2m")
        private List<Double> temperature;

        @JsonProperty("weather_code")
        private List<Double> weatherCode;
    }
}