import java.io.*;
import java.util.*;


class Coordinates {
    int x;
    int y;

    Coordinates(int x, int y){
        this.x = x;
        this.y = y;
    }

}

public class FoggyForest {



    static int CountSquares(char[][] grid){
        int ans = 0;
        int rows = grid.length;
        int cols = grid[0].length;

        for (int row = 0; row < rows; row++){
            for (int x1 = 0; x1 < cols; x1++){
                if (grid[row][x1] != '#') continue;

                for (int x2 = x1 + 1; x2 < cols; x2++){
                    if (grid[row][x2] != '#') continue;

                    int dist = x2 - x1;
                    int down = row + dist;

                    if (down >= rows) continue;
                    if (grid[down][x1] == '#' && grid[down][x2] == '#') ans++;
                }
            }
        }
        return ans;
    }

    static int CountSquaresAndDiamonds(char[][] grid){
        int rows = grid.length;
        int cols = grid[0].length;
        int[] signs = {-1, 1};

        List<Coordinates> points = new ArrayList<>();

        for (int row = 0; row < rows; row++){
            for (int col = 0; col < cols; col++){
                if (grid[row][col] == '#') points.add(new Coordinates(row, col));
            }
        }

        long ans = 0;
        for (int i = 0; i < points.size(); i++){
            Coordinates a = points.get(i);
            for (int j = i + 1; j < points.size(); j++){
                Coordinates b = points.get(j);

                int dr = b.x - a.x;
                int dc = b.y - a.y;

                for (int sign : signs){
                    int r1 = a.x - sign*dc;
                    int c1 = a.y + sign*dr;
                    int r2 = b.x - sign*dc;
                    int c2 = b.y + sign*dr;

                    if (r1 < 0 || r1 >= rows ||
                        c1 < 0 || c1 >= cols ||
                        r2 < 0 || r2 >= rows ||
                        c2 < 0 || c2 >= cols
                    ) continue;
                    if (grid[r1][c1] == '#' && grid[r2][c2] == '#') ans++;
                }

            }
        }



        return (int)ans / 4;
    }


    public static void main(String[] args) throws IOException {
        List<String> lines = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader("input.txt"));

        String line;
        while((line = br.readLine()) != null) lines.add(line);
        br.close();

        int rows = lines.size();
        int cols = lines.get(0).length();
        char[][] grid = new char[rows][cols];
        for (int i = 0; i < rows; i++) grid[i] = lines.get(i).toCharArray();


        System.out.println("\nFound \"" + CountSquares(grid) + "\" Squares");
        System.out.println("\nFound \"" + CountSquaresAndDiamonds(grid) + "\" Squares and Diamonds");

    }
}