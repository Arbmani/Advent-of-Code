import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class Ice_Cream {
    public static Tile[][] readInput(String input) throws IOException{
        List<String> lines = Files.readAllLines(Path.of(input));
        int rows = lines.size(), cols = lines.get(0).length();
        Tile[][] board = new Tile[rows][cols];

        for (int row = 0; row < rows; row++)
            for (int col = 0; col < cols; col++)
                board[row][col] = Tile.fromChar(lines.get(row).charAt(col));
        return board;
    }

    static boolean areCompatible(Tile a, Tile b, Direction direction){
        return a.connectsTo(direction) && b.connectsTo(direction.opposite());
    }

    static Tile getNeighbor(Tile[][] board, int row, int col, Direction dir) {
        int newRow = row + dir.rowOffset();
        int newCol = col + dir.colOffset();

        if (newRow < 0 || newRow >= board.length ||
            newCol < 0 || newCol >= board[0].length) return Tile.O;
        return board[newRow][newCol];
    }

    static Connection getConnection(Tile neighbor, Direction direction){
        if (neighbor == Tile.O) return Connection.FORBIDDEN;
        if (neighbor == Tile.X) return Connection.UNKNOWN;

        return neighbor.connectsTo(direction.opposite()) ? Connection.REQUIRED : Connection.FORBIDDEN;
    }

    static Connection[] getConnections(Tile[][] board, int row, int col) {
        Connection[] connections = new Connection[4];
        for (Direction dir : Direction.values()){
            Tile neighbor = getNeighbor(board, row, col, dir);
            connections[dir.ordinal()] = getConnection(neighbor, dir);
        }
        return connections;
    }    

    static List<Tile> getCandidates(Tile[][] board, int row, int col){
        List<Tile> candidates = new ArrayList<>();
        if (board[row][col] != Tile.X) return candidates;
        for (Tile candidate : Tile.values()){
            if (candidate == Tile.O || candidate == Tile.X) continue;
            boolean valid = true;
            for (Direction dir : Direction.values()){
                Connection connection = getConnection(getNeighbor(board, row, col, dir), dir);
                //if (connection == )


            }


        }
        return candidates;
    }

    public static void main(String[] args) throws IOException {
        Tile[][] board = readInput("input2.txt");

        for (Direction dir : Direction.values()){
            System.out.println(dir + ": " + getNeighbor(board, 2, 2, dir));
        }

    }
}
