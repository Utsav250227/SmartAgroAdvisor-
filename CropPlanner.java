import java.io.*;
import java.util.*;

public class CropPlanner {

    // Map crop name (lowercase) -> CropPlan
    private static Map<String, CropPlan> crops = new LinkedHashMap<>();
    // Also maintain CropDef list for advisor
    private static List<CropAdvisor.CropDef> cropDefs = new ArrayList<>();

    public static void loadCropsFromFile(String filename) {
        crops.clear(); cropDefs.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            CropPlan current = null;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("CROP:")) {
                    if (current != null) {
                        crops.put(current.crop.toLowerCase(), current);
                        // also create cropDef from current
                        addCropDefFromPlan(current);
                    }
                    String name = line.split(":",2)[1].trim();
                    current = new CropPlan(name);
                } else if (current != null) {
                    if (line.startsWith("DURATION:")) current.durationDays = Integer.parseInt(line.split(":",2)[1].trim());
                    else if (line.startsWith("SEASON:")) current.season = line.split(":",2)[1].trim();
                    else if (line.startsWith("SOIL:")) current.soilType = line.split(":",2)[1].trim();
                    else if (line.startsWith("STAGES:")) current.stages = splitList(line.split(":",2)[1]);
                    else if (line.startsWith("IRRIGATION:")) current.irrigation = splitList(line.split(":",2)[1]);
                    else if (line.startsWith("FERTILIZER:")) current.fertilizer = splitList(line.split(":",2)[1]);
                    else if (line.startsWith("TIPS:")) current.tips = splitList(line.split(":",2)[1]);
                    else if (line.equals("====")) {
                        if (current != null) { crops.put(current.crop.toLowerCase(), current); addCropDefFromPlan(current); current = null; }
                    }
                }
            }
            if (current != null) { crops.put(current.crop.toLowerCase(), current); addCropDefFromPlan(current); }
            // set crop defs into advisor
            CropAdvisor.setDB(cropDefs);
            System.out.println("Loaded " + crops.size() + " crops from file."); 
        } catch (Exception e) {
            System.out.println("Error reading crop data: " + e.getMessage());
        }
    }

    private static List<String> splitList(String s) {
        String[] parts = s.split("\s*,\s*");
        List<String> out = new ArrayList<>();
        for (String p: parts) if (!p.isEmpty()) out.add(p.trim());
        return out;
    }

    private static void addCropDefFromPlan(CropPlan p) {
        // For simplicity set some default numerical suitability ranges based on crop name heuristics
        double minT=10,maxT=30,minR=20,maxR=200;
        double idealN=50, idealP=30, idealK=40, minPH=5.5, maxPH=7.5;
        String low = p.soilType.toLowerCase();
        List<String> soils = new ArrayList<>();
        if (low.contains("loamy")) soils.add("loamy"); if (low.contains("sandy")) soils.add("sandy"); if (low.contains("clay")) soils.add("clay");
        // quick heuristics per crop name
        String name = p.crop.toLowerCase();
        if (name.contains("rice")) { minT=20; maxT=35; minR=80; maxR=500; idealN=80; idealP=60; idealK=50; minPH=5.5; maxPH=7.5; }
        else if (name.contains("wheat")) { minT=5; maxT=25; minR=30; maxR=80; idealN=60; idealP=40; idealK=40; minPH=6.0; maxPH=8.0; }
        else if (name.contains("maize")) { minT=18; maxT=32; minR=50; maxR=200; idealN=70; idealP=50; idealK=50; }
        else if (name.contains("cotton")) { minT=20; maxT=35; minR=50; maxR=150; idealN=60; idealP=40; idealK=50; }
        else if (name.contains("tomato")) { minT=18; maxT=30; minR=50; maxR=120; idealN=50; idealP=40; idealK=40; }
        else if (name.contains("onion")) { minT=13; maxT=25; minR=30; maxR=120; idealN=50; idealP=30; idealK=40; }
        else if (name.contains("potato")) { minT=10; maxT=24; minR=40; maxR=150; idealN=60; idealP=50; idealK=60; minPH=5.0; maxPH=6.5; }
        else if (name.contains("gram")) { minT=10; maxT=25; minR=20; maxR=70; idealN=40; idealP=30; idealK=30; }
        else if (name.contains("groundnut")) { minT=20; maxT=35; minR=30; maxR=120; idealN=50; idealP=30; idealK=40; minPH=5.5; maxPH=6.5; }
        else if (name.contains("millet") || name.contains("millets")) { minT=20; maxT=40; minR=20; maxR=100; idealN=30; idealP=20; idealK=30; }
        else if (name.contains("soybean")) { minT=20; maxT=30; minR=50; maxR=200; idealN=60; idealP=40; idealK=50; }
        else if (name.contains("sunflower")) { minT=20; maxT=30; minR=40; maxR=120; idealN=50; idealP=30; idealK=40; }
        else if (name.contains("barley")) { minT=5; maxT=25; minR=30; maxR=100; idealN=40; idealP=30; idealK=30; }
        else if (name.contains("sorghum")) { minT=20; maxT=38; minR=20; maxR=150; idealN=35; idealP=25; idealK=30; }
        else if (name.contains("sugarcane")) { minT=20; maxT=35; minR=80; maxR=500; idealN=90; idealP=50; idealK=80; }

        CropAdvisor.CropDef cd = new CropAdvisor.CropDef(p.crop, minT, maxT, minR, maxR, soils, idealN, idealP, idealK, minPH, maxPH);
        cropDefs.add(cd);
    }

    public static CropPlan getPlan(String crop) {
        if (crop == null) return null;
        return crops.get(crop.toLowerCase());
    }

    public static String calculateFertilizer(SoilData sd, String cropName) {
        // simple mapping for ideals (same as in addCropDefFromPlan heuristics)
        Map<String, double[]> map = new HashMap<>();
        map.put("rice", new double[]{80,60,50});
        map.put("wheat", new double[]{60,40,40});
        map.put("sugarcane", new double[]{90,50,80});
        map.put("maize", new double[]{70,50,50});
        map.put("cotton", new double[]{60,40,50});
        map.put("tomato", new double[]{50,40,40});
        map.put("onion", new double[]{50,30,40});
        map.put("potato", new double[]{60,50,60});
        map.put("gram", new double[]{40,30,30});
        map.put("groundnut", new double[]{50,30,40});
        map.put("millets", new double[]{30,20,30});
        map.put("soybean", new double[]{60,40,50});
        map.put("sunflower", new double[]{50,30,40});
        map.put("barley", new double[]{40,30,30});
        map.put("sorghum", new double[]{35,25,30});
        double[] ideal = map.getOrDefault(cropName.toLowerCase(), new double[]{50,40,40});
        double needN = Math.max(0, ideal[0] - sd.getNitrogen());
        double needP = Math.max(0, ideal[1] - sd.getPhosphorus());
        double needK = Math.max(0, ideal[2] - sd.getPotassium());
        StringBuilder sb = new StringBuilder();
        if (needN>0) sb.append(String.format("Add %.1f units N; ", needN));
        if (needP>0) sb.append(String.format("Add %.1f units P; ", needP));
        if (needK>0) sb.append(String.format("Add %.1f units K; ", needK));
        if (sb.length()==0) sb.append("Soil nutrients are adequate for this crop.");
        return sb.toString();
    }

    public static List<String> getTips(String crop) {
        CropPlan p = getPlan(crop);
        if (p == null) return Arrays.asList("General care: monitor pests, follow local advice");
        return p.tips;
    }
}
