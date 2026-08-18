package model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeocodingResponse {
    private List<Coordinates> results;
    public List<Coordinates> getResults(){
        return results;
    }

}
