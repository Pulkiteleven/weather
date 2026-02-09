package com.aspora.weather.Service;

import com.aspora.weather.DTO.WeatherRequestDTO;
import com.aspora.weather.DTO.WeatherResponseDTO;

public interface WeatherService {

    WeatherResponseDTO getWeatherForecast(WeatherRequestDTO request);
}
