import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileReader;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PolynomialSolver {

    public static void main(String[] args) {
        // Path to the JSON file
        String filePath = "input.json"; 

        JSONParser parser = new JSONParser();

        try (FileReader reader = new FileReader(filePath)) {
            JSONObject jsonObject = (JSONObject) parser.parse(reader);

            JSONObject keys = (JSONObject) jsonObject.get("keys");
            long n = (long) keys.get("n");
            long k = (long) keys.get("k");

            // Store the converted decimal roots
            List<BigInteger> roots = new ArrayList<>();

            // Read n roots and convert to BigInteger
            for (int i = 1; i <= n; i++) {
                JSONObject rootData = (JSONObject) jsonObject.get(String.valueOf(i));
                if (rootData != null) {
                    String baseStr = (String) rootData.get("base");
                    String valueStr = (String) rootData.get("value");

                    int base = Integer.parseInt(baseStr);
                    BigInteger decimalValue = new BigInteger(valueStr, base);
                    roots.add(decimalValue);
                }
            }

            // We need 'k-1' roots for a polynomial of degree 'k-1'.
            // Select the first k-1 roots from the list
            if (roots.size() < k) {
                System.out.println("Not enough roots provided to form a polynomial of degree " + (k-1));
                return;
            }

            // Coefficients array, initialized for a polynomial with one root (x-r1)
            // Initial coefficients: [1, -r1]
            List<BigInteger> coefficients = new ArrayList<>();
            coefficients.add(BigInteger.ONE);
            coefficients.add(roots.get(0).negate());

            // Iterate through the remaining roots to multiply the polynomial
            for (int i = 1; i < k; i++) {
                BigInteger newRoot = roots.get(i);
                List<BigInteger> newCoefficients = new ArrayList<>();

                // The new polynomial's degree will be one higher
                // So the new coefficients list will have one more element
                for (int j = 0; j <= i + 1; j++) {
                    newCoefficients.add(BigInteger.ZERO);
                }

                // Perform the polynomial multiplication: (P_old) * (x - newRoot)
                // This is equivalent to: x*P_old - newRoot*P_old
                for (int j = 0; j < coefficients.size(); j++) {
                    // x * P_old
                    newCoefficients.set(j + 1, newCoefficients.get(j + 1).add(coefficients.get(j)));
                    // -newRoot * P_old
                    newCoefficients.set(j, newCoefficients.get(j).add(coefficients.get(j).multiply(newRoot).negate()));
                }
                coefficients = newCoefficients;
            }
            
            // Print the resulting coefficients
            System.out.print("Coefficients of the polynomial (from highest to lowest degree): ");
            // We need to reverse the list to print in order from highest degree to constant
            Collections.reverse(coefficients);
            System.out.println(coefficients);

        } catch (IOException e) {
            e.printStackTrace();
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
