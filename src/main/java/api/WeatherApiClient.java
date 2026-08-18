package api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import config.Config;
import exception.WeatherApiException;
import model.WeatherResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WeatherApiClient implements WeatherApi {
    private static final int MAX_RETRIES = 3;
    private final String apiKey;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    public WeatherApiClient() throws IOException {
        apiKey=new Config().getKey();
        httpClient =HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();
    }
    private JsonNode requiredField(JsonNode parent,String fieldName){
        JsonNode node = parent.get(fieldName);
        if(node == null || node.isNull()){
            throw new WeatherApiException("weather API response is missing field: "+fieldName,null);
        }
        return node;
    }
    public WeatherResponse getWeather(String city, String date){
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String url = "https://weather.visualcrossing.com/VisualCrossingWebServices/rest/services/timeline/"
                + encodedCity
                + "/"
                + date
                + "?unitGroup=metric&key="
                + apiKey;
        URI uri = URI.create(url);
        HttpRequest httpRequest= HttpRequest.newBuilder().uri(uri).GET().build();
        HttpResponse<String> httpResponse = null;
        int attempt = 0;
        long waitTime = 1000;
        while(attempt < MAX_RETRIES) {

            try {
                httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            } catch (IOException e) {
                throw new WeatherApiException("unable to connect to weather service",e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new WeatherApiException("Request was interrupted.", e);
            }
            if (httpResponse.statusCode() != 429) {
                break;
            }
            try {
                if (attempt < MAX_RETRIES-1) {
                    Thread.sleep(waitTime);
                    waitTime *=2;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new WeatherApiException("Retry was interrupted", e);
            }
            attempt++;
        }
        int statusCode = httpResponse.statusCode();
        if(statusCode != 200){
            switch (statusCode) {
                case 400:
                    throw new WeatherApiException(statusCode, "Bad Request");

                case 401:
                    throw new WeatherApiException(statusCode, "Invalid API Key");

                case 404:
                    throw new WeatherApiException(statusCode, "City not found");

                case 429:
                    throw new WeatherApiException(statusCode, "Rate limit exceeded");

                default:
                    throw new WeatherApiException(statusCode, "Http Error");
            }
        }
        try{
            JsonNode root = objectMapper.readTree(httpResponse.body());
            JsonNode cityNode = requiredField(root,"resolvedAddress");
            String cityName = cityNode.asText();
            JsonNode days = requiredField(root , "days");
            if(!days.isArray() || days.isEmpty()){
                throw new WeatherApiException("weather API contains no daily weather data",null);
            }
            JsonNode day = days.get(0);
            JsonNode datenode = requiredField(day , "datetime");
            String dateValue = datenode.asText();
            JsonNode hours = requiredField(day,"hours");
            if(!hours.isArray() || hours.isEmpty()){
                throw new WeatherApiException("Weather API response contains no hourly weather data",null);
            }
            List<String> times = new ArrayList<>();
            List<Double> temperature = new ArrayList<>();
            for(JsonNode hour: hours){
                JsonNode timeNode = requiredField(hour , "datetime");
                JsonNode tempNode = requiredField(hour,"temp");
                times.add(timeNode.asText());
                temperature.add(tempNode.asDouble());
            }
            return new WeatherResponse(cityName,dateValue,times,temperature);


        }catch (JsonProcessingException e){
            throw new WeatherApiException("Error while parsing weather JSON",e);
        }


    }
}
