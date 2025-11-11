import java.util.*;

public class CropAdvisor {

    static class CropDef {
        String name; double minT,maxT; double minR,maxR; List<String> soils;
        double idealN, idealP, idealK; double minPH, maxPH;
        CropDef(String name,double minT,double maxT,double minR,double maxR,List<String> soils,
             double idealN,double idealP,double idealK,double minPH,double maxPH){
            this.name=name;this.minT=minT;this.maxT=maxT;this.minR=minR;this.maxR=maxR;this.soils=soils;
            this.idealN=idealN;this.idealP=idealP;this.idealK=idealK;this.minPH=minPH;this.maxPH=maxPH;
        }
    }

    private static List<CropDef> db = new ArrayList<>();

    // Allow external loading of crop definitions
    public static void setDB(List<CropDef> list) { db = list; }

    public static class Suggestion { public String crop; public int score; public String reasonShort;
        Suggestion(String crop,int score,String reasonShort){this.crop=crop;this.score=score;this.reasonShort=reasonShort;}
    }

    public static List<Suggestion> suggest(WeatherData wd, SoilData sd, int topN) {
        Map<CropDef, Double> scores = new HashMap<>();
        for (CropDef c : db) {
            double score = 0;
            if (c.soils.contains(sd.getSoilType())) score += 20;
            double t = wd.getTemperature();
            if (t>=c.minT && t<=c.maxT) score+=20; else score += Math.max(0, 20 - Math.min(Math.abs(t-c.minT), Math.abs(t-c.maxT)));
            double r = wd.getRainfall();
            if (r>=c.minR && r<=c.maxR) score+=15; else score += Math.max(0, 15 - Math.min(Math.abs(r-c.minR), Math.abs(r-c.maxR))/5.0);
            score += nutrientScore(sd.getNitrogen(), c.idealN, 10);
            score += nutrientScore(sd.getPhosphorus(), c.idealP, 8);
            score += nutrientScore(sd.getPotassium(), c.idealK, 7);
            double ph = sd.getPH();
            if (ph>=c.minPH && ph<=c.maxPH) score+=20; else score += Math.max(0, 20 - Math.abs(ph - Math.max(c.minPH, c.maxPH))*5);
            scores.put(c, score);
        }
        List<Map.Entry<CropDef,Double>> list = new ArrayList<>(scores.entrySet());
        list.sort((a,b)->Double.compare(b.getValue(), a.getValue()));
        List<Suggestion> out = new ArrayList<>();
        for (int i=0;i<Math.min(topN,list.size());i++) {
            CropDef c = list.get(i).getKey();
            int sc = (int)Math.round(list.get(i).getValue());
            out.add(new Suggestion(c.name, sc, reasonShort(c, sd)));
        }
        return out;
    }

    private static String reasonShort(CropDef c, SoilData sd) {
        return String.format("Soil:%s N=%.0f P=%.0f K=%.0f pH=%.1f", sd.getSoilType(), sd.getNitrogen(), sd.getPhosphorus(), sd.getPotassium(), sd.getPH());
    }

    private static double nutrientScore(double actual, double ideal, double weight) {
        if (ideal<=0) return 0;
        double diff = Math.abs(actual-ideal);
        double ratio = Math.max(0, 1 - diff/Math.max(ideal, actual));
        return ratio * weight;
    }
}
