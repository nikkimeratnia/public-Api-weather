package exception;

public class WeatherApiException extends RuntimeException {

    private final int statusCode;

    public WeatherApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }
    public WeatherApiException(String message ,Throwable cause){
        super(message,cause);
        this.statusCode = -1;
    }

    public int getStatusCode() {
        return statusCode;
    }
}