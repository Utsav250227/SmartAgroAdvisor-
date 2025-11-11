import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== SmartAgroAdvisor (With CropData.txt) ===");

        // Load crop data from file
        CropPlanner.loadCropsFromFile("CropData.txt");

        System.out.print("Enter location/name (optional): ");
        String location = sc.nextLine().trim();
        if (location.isEmpty()) location = "(unspecified)";

        System.out.print("Enter expected temperature (°C): "); double temp = readDouble(sc,25);
        System.out.print("Enter expected humidity (%): "); double humidity = readDouble(sc,60);
        System.out.print("Enter expected rainfall (mm): "); double rain = readDouble(sc,50);

        System.out.print("Enter soil type (loamy/sandy/clay): "); String soil = sc.nextLine().trim().toLowerCase();
        System.out.print("Enter Nitrogen (N): "); double n = readDouble(sc,50);
        System.out.print("Enter Phosphorus (P): "); double p = readDouble(sc,30);
        System.out.print("Enter Potassium (K): "); double k = readDouble(sc,30);
        System.out.print("Enter soil pH: "); double ph = readDouble(sc,6.5);

        WeatherData wd = new WeatherData(temp, (int)Math.round(humidity), rain);
        SoilData sd = new SoilData(soil, n, p, k, ph);

        System.out.println(); System.out.println("Provided weather: " + wd);
        System.out.println("Soil: " + sd);

        List<CropAdvisor.Suggestion> suggestions = CropAdvisor.suggest(wd, sd, 5);
        System.out.println("\nTop crop suggestions (with suitability score):"); 
        int idx = 1;
        for (CropAdvisor.Suggestion s : suggestions) {
            System.out.printf("%d) %s — %d%% — %s\n", idx++, s.crop, s.score, s.reasonShort);
        }

        System.out.print("\nChoose a crop number for detailed plan (0 to exit): ");
        int pick = (int) readDouble(sc, 0);
        if (pick <= 0 || pick > suggestions.size()) {
            System.out.println("Exiting. No plan selected."); sc.close(); System.exit(0);
        }
        String chosen = suggestions.get(pick-1).crop;
        System.out.println("\nGenerating detailed plan for: " + chosen + "\n");
        CropPlan plan = CropPlanner.getPlan(chosen);
        if (plan == null) {
            System.out.println("No detailed plan available for " + chosen);
        } else {
            System.out.println(plan.toText());

            String fert = CropPlanner.calculateFertilizer(sd, chosen);
            System.out.println("\nFertilizer recommendation: " + fert);

            List<String> tips = CropPlanner.getTips(chosen);
            if (tips != null && !tips.isEmpty()) {
                System.out.println("\nAdditional tips:"); 
                for (String t: tips) System.out.println(" - " + t);
            }

            StringBuilder report = new StringBuilder();
            report.append("===== Farm Report =====\n");
            report.append("Date: " + java.time.LocalDateTime.now() + "\n");
            report.append("Location: " + location + "\n");
            report.append("Weather (expected): " + wd + "\n");
            report.append("Soil: " + sd + "\n\n");
            report.append(plan.toText()).append("\n");
            report.append("Fertilizer recommendation: " + fert + "\n\n");
            report.append("Tips:\n"); for (String t: tips) report.append(" - " + t + "\n");
            report.append("\n------------------------------\n\n");

            ReportManager.appendReport("Farm_Report.txt", report.toString());
        }

        sc.close();
        System.out.println("\nDone. Report appended to Farm_Report.txt"); 
    }

    private static double readDouble(Scanner sc, double def) {
        String s = sc.nextLine().trim();
        if (s.isEmpty()) return def;
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }
}
