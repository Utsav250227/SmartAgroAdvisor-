public class WeatherData {
    private double temperature;
    private int humidity;
    private double rainfall;

    public WeatherData(double temperature, int humidity, double rainfall) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.rainfall = rainfall;
    }

    public double getTemperature() { return temperature; }
    public int getHumidity() { return humidity; }
    public double getRainfall() { return rainfall; }

    @Override public String toString() {
        return String.format("Temp: %.1f°C | Humidity: %d%% | Rainfall: %.1fmm", temperature, humidity, rainfall);
    }
}
