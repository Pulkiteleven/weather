package com.aspora.weather.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventWindowDTO {
    private String time;
    private int rain_prob;
    private int wind_kmh;

}


