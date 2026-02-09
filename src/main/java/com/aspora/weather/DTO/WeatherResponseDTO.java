package com.aspora.weather.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponseDTO {
    private String classification;
    private String summary;
    private List<String> reason;
    private double severityScore;
    private List<EventWindowDTO> event_window_forecast;

}
