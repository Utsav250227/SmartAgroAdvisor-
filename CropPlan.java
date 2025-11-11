import java.util.*;

public class CropPlan {
    public String crop;
    public int durationDays;
    public String season;
    public String soilType;
    public List<String> stages = new ArrayList<>();
    public List<String> irrigation = new ArrayList<>();
    public List<String> fertilizer = new ArrayList<>();
    public List<String> tips = new ArrayList<>();

    public CropPlan(String crop) { this.crop = crop; }

    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Cultivation Plan: ").append(crop).append(" ===\n");
        sb.append("Duration: ").append(durationDays).append(" days\n");
        sb.append("Season: ").append(season).append("\n");
        sb.append("Soil: ").append(soilType).append("\n\n");
        sb.append("Stages:\n"); for (String s: stages) sb.append(" - ").append(s).append('\n');
        sb.append("\nIrrigation:\n"); for (String s: irrigation) sb.append(" - ").append(s).append('\n');
        sb.append("\nFertilizer Schedule:\n"); for (String f: fertilizer) sb.append(" - ").append(f).append('\n');
        sb.append("\nTips:\n"); for (String t: tips) sb.append(" - ").append(t).append('\n');
        return sb.toString();
    }
}
