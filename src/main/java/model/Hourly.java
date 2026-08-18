package model;

import java.util.List;
public class Hourly {
    private List<String> time;
    private List<Double> temperature_2m;
    public List<String> getTime(){ return time; }
    public List<Double> getTemperature_2m(){
        return temperature_2m; } }