import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;


public class first{
    public static void main(String[] args) throws Exception {
        
        String input = Files.readString(Path.of("input.txt")).trim();
        char [] chars = input.toCharArray();

        HashMap<Character, Integer> map = new HashMap<>();
        map.put('r', 1);
        map.put('o', 2);
        map.put('y', 3);
        map.put('g', 4);
        map.put('b', 5);
        map.put('v', 6);

        
        for (int i = 1; i < chars.length; i++){

        }

        int diff = map.get(chars[0]) - map.get('r');
        long ans = diff == 0 ? 6 : Math.floorMod(diff, 6);

        for (int i = 1; i < chars.length; i++){
            diff = (map.get(chars[i]) - map.get(chars[i - 1]));
            ans += diff == 0 ? 6 : Math.floorMod(diff, 6);
        }
        System.out.println(ans);
    }
}