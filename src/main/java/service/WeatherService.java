package service;

import api.WeatherApi;
import cache.CacheManager;
import model.WeatherResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WeatherService {
    private static final Logger logger = LoggerFactory.getLogger(WeatherService.class);
    private final WeatherApi primaryApi;
    private final WeatherApi backupApi;
    private final CacheManager cacheManager;
    public WeatherService(WeatherApi primaryApi, WeatherApi backupApi, CacheManager cacheManager) {
        this.primaryApi=primaryApi;
        this.backupApi=backupApi;
        this.cacheManager=cacheManager;
    }
    public WeatherResponse getWeather(String city, String date) {
        try {
            WeatherResponse response = primaryApi.getWeather(city, date);
            try {
                cacheManager.save(city, date, response);
            } catch (RuntimeException e) {
                logger.warn("Cache save failed", e);
            }

            return response;

        } catch (RuntimeException primaryError) {
            logger.warn("Primary API failed. Trying backup API.",primaryError);
            try {
                WeatherResponse response = backupApi.getWeather(city, date);
                try {
                    cacheManager.save(city, date, response);
                } catch (RuntimeException e) {
                    logger.warn("Cache save failed", e);
                }

                return response;
            } catch (RuntimeException backupError) {
                logger.warn("Backup API failed. trying cache",backupError);
                if (cacheManager.hasCache(city, date)) {
                    logger.warn("Loading weather data from cache");
                    try{
                        return cacheManager.load(city,date);
                    }catch (RuntimeException cacheError){
                        logger.warn("Cache exists but could not be loaded",cacheError);
                    }
                }
                throw backupError;

            }
        }
    }

}