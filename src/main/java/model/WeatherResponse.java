package model;

import java.util.List;

public class WeatherResponse {
    private String city;
    private String date;
    private List<String> times;
    private List<Double> temperatures;

    public WeatherResponse() {
    }

    public WeatherResponse(String city, String date, List<String> times, List<Double> temperatures) {
        this.city = city;
        this.date = date;
        this.times = times;
        this.temperatures = temperatures;
    }

    public String getCity() {
        return city;
    }

    public String getDate() {
        return date;
    }

    public List<String> getTimes() {
        return times;
    }

    public List<Double> getTemperatures() {
        return temperatures;
    }

    @Override
    public String toString() {
        if (times == null || temperatures == null) {
            return "No hourly weather data available";
        }

        StringBuilder output = new StringBuilder();

        output.append("City: ").append(city).append("\n");
        output.append("Date: ").append(date).append("\n\n");

        for (int i = 0; i < times.size(); i++) {
            output.append(times.get(i)).append(" -> ").append(temperatures.get(i)).append("°C\n");
        }

        return output.toString();
    }
}