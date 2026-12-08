import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Microwave {

    private static void readInput(String filename) throws IOException {
        String   input  = Files.readString(Path.of(filename));
        String[] tokens = input.trim().split("\\s+");

        for (String token : tokens) {
            token = token.substring(1, token.length() - 1);
            if      (token.equals("oct"))  buttons.add(new Button(Button.Type.OCTAL, 0, 0));
            else if (token.equals("bksp")) buttons.add(new Button(Button.Type.BACKSPACE, 0, 0));
            else if (token.startsWith("*")){
                int value = Integer.parseInt(token.substring(1));
                buttons.add(new Button(Button.Type.MULTIPLY, value, 0));
            } 
            else if (token.startsWith("/")){
                int value = Integer.parseInt(token.substring(1));
                buttons.add(new Button(Button.Type.DIVIDE, value, 0));
            } 
            else if (token.contains("->")){
                String [] values = token.split("->");
                int from = Integer.parseInt(values[0]);
                int to   = Integer.parseInt(values[1]);
                buttons.add(new Button(Button.Type.REPLACE, from, to));
            } else {
                int value = Integer.parseInt(token);
                buttons.add(new Button(Button.Type.APPEND, value, 0));
            }
        }
    }


    private static List<Button> buttons             = new ArrayList<>();
    private static Set<Long>    reachableNumbers    = new HashSet<>();


    private static void dfs (long currentValue, int depth) {
        reachableNumbers.add(currentValue);
        if (depth == 0) return;
        for (Button button : buttons){
            long nextValue = button.press(currentValue);
            dfs(nextValue, depth - 1);
        }
    }

private static void dfs_noLimit (long currentValue) {
        reachableNumbers.add(currentValue);
        for (Button button : buttons){
            long nextValue = button.press(currentValue);
            if (nextValue < 10_000 && !reachableNumbers.contains(nextValue)) dfs_noLimit(nextValue);
        }
    }


    public static void main(String[] args) throws IOException{
        readInput("input2.txt");

        dfs(0, 3);
        long sum = reachableNumbers.stream().mapToLong(Long::longValue).sum();
        System.out.println("Sum : " + sum);
        reachableNumbers.clear();
        dfs_noLimit(0);
        long sum2 = reachableNumbers.stream().mapToLong(Long::longValue).sum();
        System.out.println("Sum2 : " + sum2);
    }
}
// 35332647
// 35332647
// 40767683