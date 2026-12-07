import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class shovel{
    record Fraction(BigInteger n, BigInteger d){
        static Fraction of(long n){
            return new Fraction(BigInteger.valueOf(n), BigInteger.ONE);
        }
        static Fraction make(BigInteger n, BigInteger d){
            if (d.signum() < 0) {
                n = n.negate();
                d = d.negate();
            }
            BigInteger gcd = n.gcd(d);
            return new Fraction(n.divide(gcd), d.divide(gcd));
        }
        Fraction add(Fraction b){
            return make(n.multiply(b.d).add(b.n.multiply(d)), d.multiply(b.d));
        }
        Fraction sub(Fraction b){
            return make(n.multiply(b.d).subtract(b.n.multiply(d)), d.multiply(b.d));
        }
        Fraction mul(Fraction b){
            return make(n.multiply(b.n), d.multiply(b.d));
        }
        Fraction div(Fraction b){
            return make(n.multiply(b.d), d.multiply(b.n));
        }
        boolean isZero() {
            return n.signum() == 0;
        }
        public String toString(){
            return d.equals(BigInteger.ONE) ? n.toString() : n + "/" + d;
        }
    }

    static class Equation {
        Map<Integer, Fraction> coefficients = new TreeMap<>();
        Fraction x = Fraction.of(0);
        Fraction y = Fraction.of(0);

        void add(int label, long coefficient){
            Fraction ans = coefficients
            .getOrDefault(label, Fraction.of(0))
            .add(Fraction.of(coefficient));

            if (ans.isZero())   coefficients.remove(label);
            else                coefficients.put(label, ans);

        }

        void subtract(Equation other, Fraction multiplier){
            for (int label : other.coefficients.keySet()){
                Fraction ans = coefficients
                    .getOrDefault(label, Fraction.of(0))
                    .sub(multiplier.mul(other.coefficients.get(label)));
                if (ans.isZero())   coefficients.remove(label);
                else                coefficients.put(label, ans);
            }
            x = x.sub(multiplier.mul(other.x));
            y = y.sub(multiplier.mul(other.y));    
        }

        void divide(Fraction divisor){
            coefficients.replaceAll((label, value) -> value.div(divisor));
            x = x.div(divisor);
            y = y.div(divisor);
        }
    }

    static Map<String, Integer> labels = new HashMap<>();
    static int getID(String name){
        return labels.computeIfAbsent(name, k -> labels.size());
    }

    static List<Equation> readCSV(String filename) throws IOException {
        List<Equation> equaitons = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            reader.readLine();
            String line;

            while ((line = reader.readLine()) != null) {
                String[] p = line.split(",", -1);
                if (p.length < 6) continue;

                String name = p[0].trim();
                String type = p[1].trim();

                Equation e = new Equation();
                switch (type) {
                    case "ABS" -> {
                        e.add(getID(name), 1);
                        e.x = Fraction.of(Long.parseLong(p[2].trim()));
                        e.y = Fraction.of(Long.parseLong(p[3].trim()));
                    }
                    case "REL" -> {
                        e.add(getID(name), 1);
                        e.add(getID(p[4].trim()), -1);
                        e.x = Fraction.of(Long.parseLong(p[2].trim()));
                        e.y = Fraction.of(Long.parseLong(p[3].trim()));
                    }
                    case "MID" -> {
                        e.add(getID(name), 2);
                        e.add(getID(p[4].trim()), -1);
                        e.add(getID(p[5].trim()), -1);
                    }
                    default -> {
                        continue;
                    }
                }
                equaitons.add(e);
            }
        }
        return equaitons; 
    }
    static Map<Integer, Equation> solve(List<Equation> equations) {
        Map<Integer, Equation> solved = new HashMap<>();
        int contradictions = 0;
        for (Equation e : equations){
            for (int label : new ArrayList<>(e.coefficients.keySet())){
                Equation known = solved.get(label);
                if (known != null) e.subtract(known,e.coefficients.get(label));
            }
            if (e.coefficients.isEmpty()){
                if (!e.x.isZero() || !e.y.isZero()) contradictions++;
                continue;
            }

            int pivot = e.coefficients.keySet().iterator().next();
            e.divide(e.coefficients.get(pivot));
            for (Equation old : solved.values()) {
                Fraction coefficent = old.coefficients.get(pivot);
                if (coefficent != null) old.subtract(e, coefficent);
            }
            solved.put(pivot, e);
        }
        System.out.println("Labels : " + labels.size());
        System.out.println("Equations : " + equations.size());
        System.out.println("Independent equations : " + solved.size());
        System.out.println("Contradictions : " + contradictions);
        return solved;
    }

    static boolean isDetermined(Map<Integer, Equation> solved, int label){
        Equation e = solved.get(label);
        return e != null && e.coefficients.size() == 1;
    }

    public static void main(String[] args) throws IOException{
        List<String>   find      = List.of("SHOVEL", "X");
        List<Equation> equations = readCSV("coordinates.csv");
        Map<Integer, Equation> solved = solve(equations);

        for (String name : find){
            Integer id = labels.get(name);
            if (id != null && isDetermined(solved, id)){
                Equation e = solved.get(id);
                System.out.println(name + " = ("+e.x+","+e.y+")");
            } else System.out.println(name + " : IS UNDEFINED");
        }
    }
    
}