import java.nio.file.Files;
import java.nio.file.Path;

public class day2 { 
    static final char[] COLORS = {'r', 'o', 'y', 'g', 'b', 'v'};
    static final char[] ORDER  = {'r', 'v', 'b', 'g', 'y', 'o'};

    static int index(char c){
        return switch (c){
            case 'r' -> 1;
            case 'o' -> 2;
            case 'y' -> 3;
            case 'g' -> 4;
            case 'b' -> 5;
            case 'v' -> 6;
            default -> throw new IllegalArgumentException("Illegal color" + c);
        };
    }

    static long first(String input){
        long ans = 0;
        int prev = 1;

        for (char c : input.toCharArray()) {
            int curr = index(c);
            ans      += Math.floorMod(curr - prev - 1, 6) + 1;
            prev      = curr;
        }
        return ans;
    }

    static long second(String input){
        int [] freq = new int[7];
        for (char c : input.toCharArray()) freq[index(c)]++;
        long ans = 0;
        int prev = 1;

        for (char c : ORDER){
            int curr = index(c);
            if (freq[curr] == 0) continue;
            ans += (6L * (freq[curr] - 1)) + Math.floorMod(curr - prev - 1, 6) + 1;
            prev = curr;
        }

        return ans;
    }

    public static void main(String[] args) throws Exception{
        String input = Files.readString(Path.of("input.txt")).trim();

        System.out.println("Ans 1 : " + first(input));
        System.out.println("Ans 2 : " + second(input));

    }

}
