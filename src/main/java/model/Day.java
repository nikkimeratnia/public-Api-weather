package model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Day {
    private String datetime;
    private double tempmax;
    private double tempmin;
    private double humidity;
    private double temp;
    private double windspeed;
    private double cloudcover;
    private String sunrise;
    private String sunset;
    private String conditions;
    public String getDatetime() {
        return datetime;
    }

    public double getTemp() {
        return temp;
    }

    public double getTempmax() {
        return tempmax;
    }

    public double getTempmin() {
        return tempmin;
    }

    public double getHumidity() {
        return humidity;
    }

    public double getWindspeed() {
        return windspeed;
    }

    public double getCloudcover() {
        return cloudcover;
    }

    public String getSunrise() {
        return sunrise;
    }

    public String getSunset() {
        return sunset;
    }

    public String getConditions() {
        return conditions;
    }
    @Override
    public String toString(){
        return"model.Day: "+ datetime+
                "\nTemperature: "+temp+
                "\nMax Temperature: "+tempmax+
                "\nMin Temperature: "+tempmin+
                "\nHumidity: "+humidity+
                "\nWind Speed: "+windspeed+
                "\nCloud Cover: "+cloudcover+
                "\nSunrise: "+sunrise+
                "\nSunset: "+sunset+
                "\nCondition: "+conditions;
    }

}
