import java.io.*;
import java.util.*;
import java.util.regex.*;

public class FreshSolver {
    
    static class Point {
        double x, y;
        
        Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
    
    public static void main(String[] args) {
        try {
            List<Point> points = readAndDecodeJSON("roots2.json");
            double constantC = findConstantC(points);
            System.out.println((long)Math.round(constantC));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static List<Point> readAndDecodeJSON(String filename) throws Exception {
        List<Point> points = new ArrayList<>();
        
        StringBuilder content = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line);
            }
        }
        
        String jsonContent = content.toString();
        
        Pattern kPattern = Pattern.compile("\"k\"\\s*:\\s*(\\d+)");
        Matcher kMatcher = kPattern.matcher(jsonContent);
        int k = 7;
        if (kMatcher.find()) {
            k = Integer.parseInt(kMatcher.group(1));
        }
        
        for (int i = 1; i <= k; i++) {
            String pointPattern = "\"" + i + "\"\\s*:\\s*\\{([^}]+)\\}";
            Pattern pattern = Pattern.compile(pointPattern);
            Matcher matcher = pattern.matcher(jsonContent);
            
            if (matcher.find()) {
                String pointBlock = matcher.group(1);
                
                Pattern basePattern = Pattern.compile("\"base\"\\s*:\\s*\"([^\"]+)\"");
                Pattern valuePattern = Pattern.compile("\"value\"\\s*:\\s*\"([^\"]+)\"");
                
                Matcher baseMatcher = basePattern.matcher(pointBlock);
                Matcher valueMatcher = valuePattern.matcher(pointBlock);
                
                if (baseMatcher.find() && valueMatcher.find()) {
                    String baseStr = baseMatcher.group(1);
                    String valueStr = valueMatcher.group(1);
                    
                    int base = Integer.parseInt(baseStr);
                    double decodedY = convertFromBase(valueStr, base);
                    
                    points.add(new Point(i, decodedY));
                }
            }
        }
        
        return points;
    }
    
    public static double convertFromBase(String value, int base) {
        double result = 0;
        double power = 1;
        
        for (int i = value.length() - 1; i >= 0; i--) {
            char c = value.charAt(i);
            int digit;
            
            if (c >= '0' && c <= '9') {
                digit = c - '0';
            } else if (c >= 'a' && c <= 'f') {
                digit = c - 'a' + 10;
            } else if (c >= 'A' && c <= 'F') {
                digit = c - 'A' + 10;
            } else {
                throw new IllegalArgumentException("Invalid character: " + c);
            }
            
            result += digit * power;
            power *= base;
        }
        
        return result;
    }
    
    public static double findConstantC(List<Point> points) {
        return lagrangeInterpolation(points, 0);
    }
    
    public static double lagrangeInterpolation(List<Point> points, double x) {
        double result = 0;
        int n = points.size();
        
        for (int i = 0; i < n; i++) {
            double term = points.get(i).y;
            
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    term *= (x - points.get(j).x) / (points.get(i).x - points.get(j).x);
                }
            }
            
            result += term;
        }
        
        return result;
    }
}