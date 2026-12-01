import java.util.*;

import java.nio.file.*;
import java.io.IOException;


public class first{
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

        int max1  = Integer.MIN_VALUE, max2  = Integer.MIN_VALUE, max3  = Integer.MIN_VALUE;
        int freq1 = Integer.MIN_VALUE, freq2 = Integer.MIN_VALUE, freq3 = Integer.MIN_VALUE;

        for(Map.Entry<Integer, Integer> entry : freq.entrySet()){
            int fre = entry.getValue();
            int num = entry.getKey();
            
            if (fre > freq1){
                freq3 = freq2;
                freq2 = freq1;
                freq1 = fre;

                max3 = max2;
                max2 = max1;
                max1 = num;
            } else if (fre > freq2){
                freq3 = freq2;
                freq2 = fre;

                max3 = max2;
                max2 = num;
            } else if (fre > freq3){
                freq3 = fre;
                max3  = num;
            }
        }
        System.out.println("we get : " + max1 * max2 * max3);
        



    }
}