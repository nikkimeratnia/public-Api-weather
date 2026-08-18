package Servlet;
import api.OpenMeteoClient;
import api.WeatherApi;
import api.WeatherApiClient;
import cache.CacheManager;
import exception.WeatherApiException;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.WeatherResponse;
import service.WeatherService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;


public class WeatherServlet extends HttpServlet {
    private final WeatherService weatherService;
    public WeatherServlet() throws IOException {
        WeatherApi primaryApi = new WeatherApiClient();
        WeatherApi backupAPi = new OpenMeteoClient();
        CacheManager cacheManager = new CacheManager();
        weatherService = new WeatherService(primaryApi,backupAPi,cacheManager);
    }
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String city = req.getParameter("city");
        if(city == null || city.trim().isEmpty()){
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,"city is required");
            return;
        }

        String dateTxt = req.getParameter("date");
        if(dateTxt == null || dateTxt.trim().isEmpty()){
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,"Date is required");
            return;
        }
        try{
            LocalDate.parse(dateTxt);
        }catch (DateTimeParseException e){
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST,"Invalid date.Use format YYYY-MM-DD");
            return;
        }
        WeatherResponse weatherResponse;
        try{
            weatherResponse = weatherService.getWeather(city,dateTxt);
            req.setAttribute("weather",weatherResponse);
            req.getRequestDispatcher("/weather-result.jsp").forward(req,resp);

        }catch (WeatherApiException e){
            resp.sendError(e.getStatusCode(),e.getMessage());
        }


    }
}
