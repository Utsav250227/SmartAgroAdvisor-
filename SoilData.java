public class SoilData {
    private String soilType;
    private double nitrogen, phosphorus, potassium, pH;

    public SoilData(String soilType, double nitrogen, double phosphorus, double potassium, double pH) {
        this.soilType = soilType.toLowerCase();
        this.nitrogen = nitrogen; this.phosphorus = phosphorus; this.potassium = potassium; this.pH = pH;
    }
    public String getSoilType() { return soilType; }
    public double getNitrogen() { return nitrogen; }
    public double getPhosphorus() { return phosphorus; }
    public double getPotassium() { return potassium; }
    public double getPH() { return pH; }

    @Override public String toString() {
        return String.format("%s | N=%.1f P=%.1f K=%.1f pH=%.2f", soilType, nitrogen, phosphorus, potassium, pH);
    }
}
