package com.aspora.weather.Service.impl;

import com.aspora.weather.DTO.*;
import com.aspora.weather.Service.WeatherService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherServiceImpl implements WeatherService {

    @Value("${weather.api.url}")
    private String BASE_URL;
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public WeatherResponseDTO getWeatherForecast(WeatherRequestDTO request) {
        // 1. Fetch data from Open-Meteo
        ExternalWeatherResponse externalData = fetchOpenMeteoData(request);

        if (externalData == null || externalData.getHourly() == null) {
            throw new RuntimeException("Failed to fetch weather data");
        }

        // 2. Map Columnar arrays to EventWindowDTO list and prepare for classification
        List<EventWindowDTO> windowForecast = new ArrayList<>();
        ExternalWeatherResponse.Hourly hourly = externalData.getHourly();

        // We also need weather codes for classification, so we iterate by index
        List<Integer> weatherCodes = new ArrayList<>();

        for (int i = 0; i < hourly.getTime().size(); i++) {
            // Check bounds just in case
            if (i >= hourly.getPrecipitation().size() || i >= hourly.getWindSpeed().size())
                break;

            windowForecast.add(new EventWindowDTO(
                    hourly.getTime().get(i).substring(11), // Extract HH:mm from ISO string
                    hourly.getPrecipitation().get(i).intValue(), // precipitation_probability is %, so int is fine
                    hourly.getWindSpeed().get(i).intValue()));

            if (hourly.getWeatherCode() != null && i < hourly.getWeatherCode().size()) {
                weatherCodes.add(hourly.getWeatherCode().get(i).intValue());
            } else {
                weatherCodes.add(0); // Default to clear if missing
            }
        }

        // 3. Classify based on Rules
        return classifyEvent(windowForecast, weatherCodes);
    }

    private ExternalWeatherResponse fetchOpenMeteoData(WeatherRequestDTO request) {
        // Open-Meteo requires ISO8601 format (YYYY-MM-DDThh:mm)
        String startTimeStr = request.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        String endTimeStr = request.getEndTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        String url = UriComponentsBuilder.fromUriString(BASE_URL)
                .queryParam("latitude", request.getLocation().getLatitude())
                .queryParam("longitude", request.getLocation().getLongitude())
                .queryParam("hourly", "temperature_2m,precipitation_probability,wind_speed_10m,weather_code")
                .queryParam("start_hour", startTimeStr)
                .queryParam("end_hour", endTimeStr)
                .queryParam("timezone", "auto")
                .toUriString();

        // System.out.println("Fetching URL: " + url); // Debugging
        return restTemplate.getForObject(url, ExternalWeatherResponse.class);
    }

    private WeatherResponseDTO classifyEvent(List<EventWindowDTO> window, List<Integer> weatherCodes) {
        List<String> reasons = new ArrayList<>();
        String classification = "Safe";

        boolean isUnsafe = false;
        boolean isRisky = false;

        for (int i = 0; i < window.size(); i++) {
            EventWindowDTO hour = window.get(i);
            int code = (i < weatherCodes.size()) ? weatherCodes.get(i) : 0;

            // Rule 1: Explicity Unsafe Conditions (Thunderstorm, Heavy Rain)
            // WMO Codes: 95, 96, 99 (Thunderstorm)
            // WMO Codes: 65 (Rain, heavy), 82 (Rain showers, violent)
            if (code == 95 || code == 96 || code == 99) {
                classification = "Unsafe";
                reasons.add("Thunderstorm forecast at " + hour.getTime());
                isUnsafe = true;
                break; // Highest severity, stop checking
            }
            if (code == 65 || code == 82) {
                classification = "Unsafe";
                reasons.add("Heavy rain forecast at " + hour.getTime());
                isUnsafe = true;
                break;
            }

            // Rule 2: Risky Check (if not already Unsafe)
            // Rain Probability > 60% OR Wind > 30km/h
            if (!isUnsafe) {
                if (hour.getRain_prob() > 60) {
                    isRisky = true;
                    reasons.add("Rain probability is " + hour.getRain_prob() + "% at " + hour.getTime());
                }
                if (hour.getWind_kmh() > 30) {
                    isRisky = true;
                    reasons.add("High wind speed (" + hour.getWind_kmh() + " km/h) at " + hour.getTime());
                }
            }
        }

        if (isUnsafe) {
            classification = "Unsafe";
        } else if (isRisky) {
            classification = "Risky";
        }

        double severityScore = weatherCodes.isEmpty() ? 0.0
                : weatherCodes.stream().mapToInt(Integer::intValue).average().orElse(0.0);

        String summary = switch (classification) {
            case "Unsafe" -> "Event is unsafe due to severe weather conditions.";
            case "Risky" -> "Event is risky due to high chance of rain or wind.";
            default -> "Weather conditions are safe for the event.";
        };

        return new WeatherResponseDTO(classification, summary, reasons, severityScore, window);
    }
}