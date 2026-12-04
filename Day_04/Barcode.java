import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class Barcode {
    private static final Map<String, Integer> cache = new HashMap<>();
    private static int calculate(String s){
        int n = s.length();

        for (int k = 1; k <=n; k++){
            char [] pattern = new char[k];
            Arrays.fill(pattern, '?');
            boolean valid = true;
            for (int i = 0; i < n; i++){
                char c = s.charAt(i);

                if (c == '?') continue;
                int pos = i % k;
                if (pattern[pos] == '?'){
                    pattern[pos] = c;
                } else if (pattern[pos] != c){
                    valid = false;
                    break;
                }
            }
            if (valid) return k;
        }
        return n;

    }

    private static String normalize(String input){
        int[] mapping = new int[128];
        Arrays.fill(mapping, -1);

        StringBuilder ans = new StringBuilder(input.length());
        int next = 0;

        for (int i = 0; i < input.length(); i++){
            char c = input.charAt(i);
            if (c == '?') {
                ans.append('?');
                continue;
            }
            if (mapping[c] == -1){
                mapping[c] = next++;
            }
            ans.append((char) ('a' + mapping[c]));
        }
        return ans.toString();
    }
    

    private static int process(String input){
        String norm = normalize(input);
        return cache.computeIfAbsent(norm, Barcode::calculate);
    }


    public static void main(String[] args) throws IOException{

        try (var lines = Files.lines(Path.of("input.txt"))){
            int ans = lines.mapToInt(Barcode::process).sum();
            System.out.println("The Fewest total number of required instructions is : " + ans);
        }
        String combine = String.join("", Files.readAllLines(Path.of("input.txt")));
        int ans2 = calculate(combine);
        System.out.println("The Fewest total number of required instructions is : " + ans2);

    }    
}
