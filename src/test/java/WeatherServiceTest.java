import api.WeatherApi;
import cache.CacheManager;
import model.WeatherResponse;
import org.junit.jupiter.api.Test;
import service.WeatherService;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class WeatherServiceTest {

    @Test
    void should_return_weather_when_primary_api_succeeds(){
        WeatherApi primaryApi = mock(WeatherApi.class);
        CacheManager cacheManager = mock(CacheManager.class);
        WeatherResponse fakeResponse = new WeatherResponse("Tehran","2026-08-03", List.of("10:00","11:00"),List.of(30.0,31.0));
        when(primaryApi.getWeather("Tehran","2026-08-03")).thenReturn(fakeResponse);
        WeatherService weatherService = new WeatherService(primaryApi , primaryApi ,cacheManager);
        WeatherResponse result = weatherService.getWeather("Tehran","2026-08-03");
        assertEquals("Tehran" , result.getCity());
    }
    @Test
    void failed_primary_api_should_return_weather_from_backUp_api(){
        WeatherApi primaryApi = mock(WeatherApi.class);
        WeatherApi backupApi = mock(WeatherApi.class);
        CacheManager cacheManager = mock(CacheManager.class);
        WeatherService weatherService = new WeatherService(primaryApi,backupApi,cacheManager);
        when(primaryApi.getWeather("Tehran","2026-08-03")).thenThrow(new RuntimeException("PrimaryApi failed"));
        WeatherResponse fakeResponse = new WeatherResponse("Tehran", "2026-08-03", List.of("10:00", "11:00"), List.of(30.0, 31.0));
        when(backupApi.getWeather("Tehran","2026-08-03")).thenReturn(fakeResponse);
        WeatherResponse result = weatherService.getWeather("Tehran","2026-08-03");
        assertEquals("Tehran",result.getCity());


    }
    @Test
    void when_primary_and_backup_api_failed_return_weather_from_cache(){
        WeatherApi primaryApi = mock(WeatherApi.class);
        WeatherApi backupApi = mock(WeatherApi.class);
        CacheManager cacheManager = mock(CacheManager.class);
        when(primaryApi.getWeather("Tehran","2026-08-03")).thenThrow(new RuntimeException("PrimaryApi failed"));
        when(backupApi.getWeather("Tehran","2026-08-03")).thenThrow(new RuntimeException("BackupApi failed"));
        when(cacheManager.hasCache("Tehran","2026-08-03")).thenReturn(true);
        WeatherResponse fakeResponse = new WeatherResponse("Tehran", "2026-08-03", List.of("10:00", "11:00"), List.of(30.0, 31.0));
        when(cacheManager.load("Tehran","2026-08-03")).thenReturn(fakeResponse);
        WeatherService weatherService = new WeatherService(primaryApi, backupApi, cacheManager);
        WeatherResponse result = weatherService.getWeather("Tehran","2026-08-03");
        assertEquals("Tehran",result.getCity());
        verify(cacheManager).hasCache("Tehran", "2026-08-03");
        verify(cacheManager).load("Tehran", "2026-08-03");

    }
}