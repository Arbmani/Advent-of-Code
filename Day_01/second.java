import java.util.*;

import java.nio.file.*;
import java.io.IOException;


public class second{
    public static void main(String[] args) throws IOException {
        int [] arr = Files.readString(Path.of("input.csv"))
            .lines()
            .flatMap(String::lines)
            .map(String::trim) 
            .filter(s -> !s.isEmpty())
            .mapToInt(Integer::parseInt) 
            .toArray();

        
        HashMap<Integer, Integer> freq = new HashMap<>();

        for (int num : arr){
            freq.put(num, freq.getOrDefault(num, 0) + 1);
        }

        int min1  = Integer.MAX_VALUE, min2  = Integer.MAX_VALUE, min3  = Integer.MAX_VALUE;
        int freq1 = Integer.MAX_VALUE, freq2 = Integer.MAX_VALUE, freq3 = Integer.MAX_VALUE;

        for(Map.Entry<Integer, Integer> entry : freq.entrySet()){
            int fre = entry.getValue();
            int num = entry.getKey();
            
            if (fre < freq1){
                freq3 = freq2;
                freq2 = freq1;
                freq1 = fre;

                min3 = min2;
                min2 = min1;
                min1 = num;
            } else if (fre < freq2){
                freq3 = freq2;
                freq2 = fre;

                min3 = min2;
                min2 = num;
            } else if (fre < freq3){
                freq3 = fre;
                min3  = num;
            }
        }
        System.out.println("we get : " + min1 * min2 * min3);
        



    }
}