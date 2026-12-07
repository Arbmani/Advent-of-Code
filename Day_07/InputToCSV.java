import java.io.*;
import java.util.regex.*;

public class InputToCSV {
    public static void main(String[] args) throws IOException {
        Pattern ABSOLUTE = 
            Pattern.compile("^(\\w+) is at (-?\\d+),(-?\\d+)$");

        Pattern RELATIVE =
            Pattern.compile("^(\\w+) is ([+-]?\\d+),([+-]?\\d+) from (\\w+)$");

        Pattern BETWEEN = 
            Pattern.compile("^(\\w+) is between (\\w+) and (\\w+)$");

        try (
            BufferedReader in = new BufferedReader(new FileReader("input.txt"));
            PrintWriter   out = new PrintWriter(new FileWriter("coordinates.csv"))) {
                out.println("name,type,x,y,ref1,ref2");

                String line;

                while((line = in.readLine()) != null){
                    line = line.trim();
                    Matcher m;
                    if ((m = ABSOLUTE.matcher(line)).matches()){
                        out.printf("%s,ABS,%s,%s,,%n", m.group(1), m.group(2), m.group(3));
                    } else if ((m = RELATIVE.matcher(line)).matches()){
                        out.printf("%s,REL,%s,%s,%s,%n", m.group(1), m.group(2), m.group(3), m.group(4));
                    } else if ((m = BETWEEN.matcher(line)).matches()) {
                        out.printf("%s,MID,,,%s,%s%n", m.group(1), m.group(2), m.group(3));
                    }
                }

            }
        }
}
