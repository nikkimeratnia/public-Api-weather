package api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import exception.WeatherApiException;
import model.Coordinates;
import model.GeocodingResponse;
import model.WeatherResponse;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
public class OpenMeteoClient implements WeatherApi {
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenMeteoClient()
    {
        httpClient = HttpClient.newHttpClient();
        objectMapper = new ObjectMapper();

    }
    private JsonNode requiredField(JsonNode parent , String fieldName){
        JsonNode node = parent.get(fieldName);
        if(node== null || node.isNull()){
            throw new WeatherApiException("weather API response is missing field: "+fieldName,null);

        }
        return node;
    }
    private Coordinates getCoordinates(String city){
        String encodedCity = URLEncoder.encode(city , StandardCharsets.UTF_8);
        String url="https://geocoding-api.open-meteo.com/v1/search?name="+encodedCity;
        URI uri=URI.create(url);
        HttpRequest httpRequest = HttpRequest.newBuilder().uri(uri).GET().build();
        HttpResponse <String>httpResponse;
        GeocodingResponse response;
        try{
            httpResponse=httpClient.send(httpRequest ,HttpResponse.BodyHandlers.ofString());
            if(httpResponse.statusCode() !=200){
                throw new WeatherApiException(httpResponse.statusCode(),"Geocoding service returned an error");
            }
             response = objectMapper.readValue(httpResponse.body(), GeocodingResponse.class);

        } catch (IOException e) {
            throw new WeatherApiException("Unable to connect to geocoding service",e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherApiException("Request was interrupted",e);
        }
        if(response.getResults()== null || response.getResults().isEmpty()){
            throw new WeatherApiException(404,"city not found");
        }
        for(Coordinates coordinate:response.getResults()){
            if(coordinate.getName().equalsIgnoreCase(city))
                return coordinate;
        }


        throw new WeatherApiException(404, "City not found");
    }
    @Override
    public WeatherResponse getWeather(String city, String date){
        Coordinates coordinates = getCoordinates(city);
        double latitude = coordinates.getLatitude();
        double longitude = coordinates.getLongitude();
        String URL = "https://api.open-meteo.com/v1/forecast?latitude="+latitude+"&longitude="+longitude+"&hourly=temperature_2m&start_date="+date+"&end_date="+date;
        URI uri = URI.create(URL);
        HttpRequest httpRequest = HttpRequest.newBuilder().uri(uri).GET().build();
        HttpResponse<String> httpResponse;
        try{
            httpResponse = httpClient.send(httpRequest,HttpResponse.BodyHandlers.ofString());
            if (httpResponse.statusCode() != 200) {
                throw new WeatherApiException(httpResponse.statusCode(), "Backup API returned an error: "+httpResponse.body());
            }

        }
        catch (IOException e){
            throw new WeatherApiException("Unable to connect to open-Meteo weather service",e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherApiException("Request was interrupted",e);
        }
        try{
            JsonNode root = objectMapper.readTree(httpResponse.body());
            JsonNode hourly = requiredField(root,"hourly");
            JsonNode timeNode = requiredField(hourly , "time");
            if(!timeNode.isArray()){
                throw new WeatherApiException("Open-mateo response field 'time' is not an array",null);
            }
            JsonNode temperatureNode = requiredField(hourly,"temperature_2m");
            if(!temperatureNode.isArray()){
                throw new WeatherApiException("Open-mateo response field 'temperature_2m' is not an array",null);
            }
            if (timeNode.size() != temperatureNode.size()) {
                throw new WeatherApiException("Open-Meteo response contains different numbers of time and temperature values", null);
            }
            List<String> times = new ArrayList<>();
            List<Double> temperature = new ArrayList<>();
            for(int i =0;i<timeNode.size();i++){
                times.add(timeNode.get(i).asText());
                temperature.add(temperatureNode.get(i).asDouble());
            }
            return new WeatherResponse(coordinates.getName(),date,times,temperature);
        }catch (JsonProcessingException e){

            throw new WeatherApiException("Error while parsing open-Meteo JSON",e);
        }



    }
}
