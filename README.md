# Public API Consumer — Weather App

A Java-based weather application that retrieves weather information from external APIs and displays the results through a simple web interface.

The project demonstrates HTTP communication, JSON parsing, API abstraction, error handling, caching, API fallback, retry logic, configuration management, and unit testing.

## Features

* Get hourly weather information for a selected city and date
* Use an external weather API to retrieve live data
* Use a second weather API as a backup
* Cache successful API responses locally
* Fall back to cached data when both APIs fail
* Handle HTTP errors and invalid API responses
* Retry requests when the API returns HTTP `429`
* Keep API keys outside the Java source code
* Validate city and date input
* Display weather data using HTML/CSS/JSP
* Unit test the service layer using Mockito

## Project Architecture

The application is separated into several layers.

The web browser sends a request to `WeatherServlet`. The servlet passes the request to `WeatherService`. The service communicates with the weather providers through the `WeatherApi` interface.

There are two implementations of `WeatherApi`: `WeatherApiClient` and `OpenMeteoClient`.

`WeatherApiClient` communicates with the primary weather API, while `OpenMeteoClient` communicates with the backup API.

`WeatherService` also communicates with `CacheManager`, which stores successful weather responses as local JSON files.

### WeatherApi

`WeatherApi` is an interface that defines the common contract for weather providers.

This allows `WeatherService` to work with different APIs without depending directly on a specific API implementation.

### WeatherApiClient

`WeatherApiClient` is the primary adapter.

It communicates with the Visual Crossing Weather API and converts its JSON response into the application's `WeatherResponse` model.

It also handles:

* API authentication
* HTTP status codes
* HTTP `429` rate limiting
* Exponential backoff retry
* JSON validation and parsing

### OpenMeteoClient

`OpenMeteoClient` is the backup API adapter.

It communicates with Open-Meteo's geocoding service to find the city's coordinates and then retrieves hourly weather information.

Its JSON structure is different from the primary API, but it converts the result into the same `WeatherResponse` model.

This demonstrates the API adapter design: a different external API can be introduced without changing the service layer.

### WeatherService

`WeatherService` controls the fallback strategy.

When the primary API fails, the service tries the backup API.

If the backup API also fails, the service checks the local cache.

If cached data exists, it returns that data.

If no cached data is available, the service reports the error.

The complete fallback strategy is therefore:

**Primary API → Backup API → Cache → Error**

It also saves successful responses to the cache.

### CacheManager

`CacheManager` stores weather responses as JSON files inside the local `cache` directory.

For example, a cached response can be stored as:

cache/Tehran_2026-08-03.json

The city name is sanitized before being used as a file name.

### WeatherServlet

`WeatherServlet` receives requests from the web interface, validates the input, calls `WeatherService`, and sends the result to the JSP page.

## Error Handling

The application handles several types of failures:

* Empty city name
* Invalid date
* City not found
* API connection failure
* HTTP errors
* Invalid API responses
* Missing JSON fields
* Invalid JSON structure
* Rate limiting (`429`)
* Cache read/write failures

A custom `WeatherApiException` is used to represent weather-service-related errors.

## Rate Limit Handling

The primary API supports retry handling for HTTP `429`.

The retry delays use exponential backoff.

The first failed request waits for 1 second before the next attempt. If the second attempt also receives `429`, it waits for 2 seconds before the final attempt.

If the API still returns `429`, the request fails with a `Rate limit exceeded` error.

## Configuration

The API key is not hardcoded directly into the Java source code.

It is loaded from:

Config.properties

Example:

```properties
apiKey=YOUR_API_KEY
```

The configuration file should not be committed to a public Git repository if it contains a real API key.

## Web Interface

The application provides a simple web interface where the user enters:

* City
* Date

The result page displays the hourly temperature data.

The frontend is implemented using:

* HTML
* CSS
* JSP
* Jakarta Servlet

## Testing

The project contains three unit tests for `WeatherService`.

The tests use Mockito to mock the external APIs and verify the application's fallback behavior.

The tested scenarios are:

1. Primary API succeeds
2. Primary API fails and backup API succeeds
3. Both APIs fail and cached data is returned

The tests do not make real HTTP requests.

## Technologies

* Java
* Java HttpClient
* Jackson
* Jakarta Servlet
* JSP
* HTML/CSS
* Maven
* JUnit 5
* Mockito
* SLF4J
* Visual Crossing Weather API
* Open-Meteo API

## Running the Project

1. Add the required API key to `Config.properties`.
2. Build the Maven project.
3. Deploy the web application to a Jakarta-compatible servlet container such as Tomcat.
4. Open the application in a browser.
5. Enter a city and date.
6. The application retrieves and displays the weather information.

## Graceful Degradation

One of the main goals of the project is to keep providing useful results when external services fail.

The application first tries to retrieve data from the primary API. If the primary API fails, it tries the backup API. If the backup API also fails, it attempts to load previously saved data from the cache. If no cached data is available, the application returns a user-friendly error.

The fallback strategy is:

**Primary API → Backup API → Previously Cached Data → User-Friendly Error**

## Project Goal

This project was built to practice integrating external APIs into a Java application while applying real-world concepts such as abstraction, error handling, caching, configuration management, API adapters, retry logic, and testing.
cation starts from the web browser, where the user sends a request by entering a city and a date. This request is first received by the WeatherServlet, which acts as the entry point of the backend and is responsible for handling HTTP requests and responses. After receiving the request, the WeatherServlet passes the data to the WeatherService. This service contains the main business logic of the application, including validation, deciding which API should be used, and managing fallback strategies. The WeatherService then communicates with the WeatherApi layer. This layer is designed as an abstraction to allow multiple weather data providers to be used interchangeably. It has two implementations: WeatherApiClient, which connects to the primary weather API, and OpenMeteoClient, which connects to a secondary backup API. Both implementations return data in a unified format so the rest of the system does not depend on the specific API structure. These API clients are responsible for sending HTTP requests to external weather services and converting the received JSON responses into the application's internal WeatherResponse model. If both external APIs fail or are unavailable, the WeatherService relies on the CacheManager. The CacheManager is responsible for reading and writing previously successful API responses to a local storage system.