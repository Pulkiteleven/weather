# Event Weather Guard

A backend service to analyze weather forecasts and determine if outdoor events are Safe, Risky, or Unsafe.

## Features

- **Event Weather Classification**: Automatically classifies events based on weather forecast:
  - **Unsafe**: Thunderstorms (WMO 95, 96, 99) or Heavy Rain (WMO 65, 82).
  - **Risky**: Rain probability > 60% or Wind speed > 30 km/h.
  - **Safe**: Optimal conditions.
- **External Integration**: Fetches real-time hourly forecasts from [Open-Meteo](https://open-meteo.com/).
- **REST API**: Simple JSON API.

## Setup Instructions

### Prerequisites
- Java 17+
- Maven

### Build and Run
```bash
# Clone the repository (if applicable)
# git clone <repo-url>

# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`.

## API Usage

### Endpoint: `POST /event-forecast`

**Request Body:**
```json
{
  "name": "Football Match",
  "location": {
    "latitude": 19.0760,
    "longitude": 72.8777
  },
  "start_time": "2026-01-10T17:00:00",
  "end_time": "2026-01-10T19:00:00"
}
```

**Response Example:**
```json
{
  "classification": "Risky",
  "summary": "Event is risky due to high chance of rain or wind.",
  "reason": [
    "Rain probability is 65% at 17:00"
  ],
  "event_window_forecast": [
    {
      "time": "17:00",
      "rain_prob": 65,
      "wind_kmh": 10
    }
  ]
}
```

## Key Assumptions & Trade-offs
- **Timezone**: The service relies on Open-Meteo's "auto" timezone detection.
- **Hourly Granularity**: Rain probability is checked per hour. If an event spans multiple hours, the worst condition dictates the classification.
- **API Limits**: Dependent on Open-Meteo's free tier limits.
- **WMO Codes**: Thunderstorm detection relies on WMO codes 95, 96, 99.

## Testing
To run the included unit tests:
```bash
./mvnw test
```
