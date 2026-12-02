import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;


public class second{
    static class Color{
        int index;
        int freq;

        Color(int index){
            this.index = index;
            this.freq  = 0;
        }

    }


    public static void main(String[] args) throws Exception {
        
        String input  = Files.readString(Path.of("input.txt")).trim();
        char [] chars = input.toCharArray();

        HashMap<Character, Color> map = new HashMap<>();
        char[] colors = {'r', 'o', 'y', 'g', 'b', 'v'};
        int [] order  = {0, 5, 4, 3, 2, 1};

        map.put('r', new Color(1));
        map.put('o', new Color(2));
        map.put('y', new Color(3));
        map.put('g', new Color(4));
        map.put('b', new Color(5));
        map.put('v', new Color(6));

        
        for (int i = 0; i < chars.length; i++){
            map.get(chars[i]).freq++;
        }
        long ans  = 0;
        int  prev = 1; 
        for (int index : order){

            char  color = colors[index];
            Color curr  = map.get(color);
            int freq    = curr.freq;

            if (freq == 0) continue;
            ans += (6L * (freq - 1)) + Math.floorMod(curr.index - prev - 1, 6) + 1;
            prev = curr.index;


        }




        System.out.println(ans);
    }
}