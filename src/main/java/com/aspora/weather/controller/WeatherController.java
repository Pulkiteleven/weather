package com.aspora.weather.controller;


import com.aspora.weather.DTO.WeatherRequestDTO;
import com.aspora.weather.DTO.WeatherResponseDTO;
import com.aspora.weather.Service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;

    @PostMapping("/event-forecast")
    public ResponseEntity<WeatherResponseDTO> getEventForecast(@RequestBody WeatherRequestDTO weatherRequestDTO){
        return ResponseEntity.status(HttpStatus.OK).body(weatherService.getWeatherForecast(weatherRequestDTO));
    }
}
