import java.io.FileReader;
import java.io.BufferedReader;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShamirSecretSharing {
    
    static class Point {
        BigInteger x;
        BigInteger y;
        
        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }
    
    public static BigInteger decodeValue(String value, int base) {
        return new BigInteger(value, base);
    }
    
    public static BigInteger lagrangeInterpolation(List<Point> points) {
        BigInteger secret = BigInteger.ZERO;
        int k = points.size();
        
        for (int i = 0; i < k; i++) {
            BigInteger xi = points.get(i).x;
            BigInteger yi = points.get(i).y;
            
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger xj = points.get(j).x;
                    numerator = numerator.multiply(xj.negate());
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }
            
            BigInteger term = yi.multiply(numerator).divide(denominator);
            secret = secret.add(term);
        }
        
        return secret;
    }
    
    public static String readFile(String filename) throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        StringBuilder content = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            content.append(line);
        }
        reader.close();
        return content.toString();
    }
    
    public static String extractValue(String json, String key) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)");
        matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
    
    public static BigInteger findSecret(String filename) {
        try {
            String json = readFile(filename);
            
            int n = Integer.parseInt(extractValue(json, "n"));
            int k = Integer.parseInt(extractValue(json, "k"));
            
            List<Point> points = new ArrayList<>();
            
            Pattern pointPattern = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{[^}]+\"base\"\\s*:\\s*\"(\\d+)\"[^}]+\"value\"\\s*:\\s*\"([^\"]+)\"");
            Matcher matcher = pointPattern.matcher(json);
            
            while (matcher.find() && points.size() < k) {
                int x = Integer.parseInt(matcher.group(1));
                int base = Integer.parseInt(matcher.group(2));
                String value = matcher.group(3);
                
                BigInteger xVal = BigInteger.valueOf(x);
                BigInteger yVal = decodeValue(value, base);
                
                points.add(new Point(xVal, yVal));
            }
            
            return lagrangeInterpolation(points);
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public static void main(String[] args) {
        BigInteger secret1 = findSecret("testcase1.json");
        System.out.println("Secret for test case 1: " + secret1);
        
        BigInteger secret2 = findSecret("testcase2.json");
        System.out.println("Secret for test case 2: " + secret2);
    }
}