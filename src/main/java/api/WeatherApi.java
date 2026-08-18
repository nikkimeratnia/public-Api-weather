package api;

import model.WeatherResponse;

public interface WeatherApi{
    WeatherResponse getWeather(String city, String date);


}
