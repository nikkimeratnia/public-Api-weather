package app;

import api.OpenMeteoClient;
import api.WeatherApi;
import api.WeatherApiClient;
import cache.CacheManager;
import exception.WeatherApiException;
import model.WeatherResponse;
import service.WeatherService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Scanner scanner=new Scanner(System.in);
        String inputCity;
        while (true) {
            System.out.println("please enter the name of the city you want to have weather info about: ");
             inputCity = scanner.nextLine();
            if (inputCity.trim().isEmpty()) {
                System.out.println("City name cannot be empty. Please try again. ");
                continue;

            }
            if(inputCity.trim().length() < 2){
                System.out.println("City name is too short");
                continue;
            }

                break;
        }
        String date;
        while(true) {
            System.out.println("now please enter the date that you want to have weather info about: ");
            date = scanner.nextLine();
            if (date.trim().isEmpty()) {
                System.out.println("Date cannot be empty. Please try again.");
                continue;

            }

            try {
                LocalDate.parse(date);
                break;
            }
            catch(DateTimeParseException e){
                System.out.println("Invalid date. Please use the format YYYY-MM-DD (e.g. 2026-08-03).");
            }
        }
        try {
            WeatherApi primaryApi = new WeatherApiClient();
            WeatherApi backupApi = new OpenMeteoClient();
        CacheManager cacheManager= new CacheManager();
        WeatherService weatherService=new WeatherService(primaryApi,backupApi , cacheManager);

            WeatherResponse wr = weatherService.getWeather(inputCity, date);
            System.out.println(wr);
        }
        catch (WeatherApiException e)
        {
            System.out.println("Weather service error: "+e.getMessage());
        }
        catch (RuntimeException e){
            e.printStackTrace();
        }
    }

}
