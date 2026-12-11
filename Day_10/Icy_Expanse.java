import java.util.*;
import java.nio.file.*;



public class Icy_Expanse {
    List<Map> maps = new ArrayList<>();

    public Icy_Expanse(String filename) throws Exception {
        readInput(filename);
    }

    public static void main(String[] args) throws Exception {
        Icy_Expanse ie = new Icy_Expanse("input.txt");
        long ans = 1;
        for (Map map : ie.maps){
            map.calculateDistances();
            long distance = map.minimumDistance();
            ans *= distance;
        }
        System.out.println("Ans is : " + ans);
        ans = 1;
        for (Map map : ie.maps){
            long cur = map.minimumBroadcastInstruction();
            ans *= cur;
        }
        System.out.println("Ans is : " + ans);
    }





    void readInput(String filename) throws Exception {
        List<String>   lines = new ArrayList<>();
        for (String s : Files.readAllLines(Path.of(filename)))
            if (s.isEmpty()) {
                if (!lines.isEmpty()) {
                    maps.add(new Map(lines));
                    lines.clear();
                }
            } else lines.add(s);
        if (!lines.isEmpty()) maps.add(new Map(lines));
    }
}
