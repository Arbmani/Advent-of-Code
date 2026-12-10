import java.nio.file.*;
import java.util.*;

public class Ice_Cream {
    final int           rows, cols, width;
    final int       []  dirs;
    final char      []  board;
    final boolean   []  isTrace;

    static final byte       UNKNOWN = 0, ON = 1, OFF = 2;
    static final String     TILES   = "|-F7LJ";
    static final int    []  MASKS   = {5, 10, 6, 12, 3, 9};
    static final int    []  COSTS   = {2, 3, 5, 7, 11, 13};
    static final char   []  SHAPES  = new char[16];

    static {
        for (int i = 0; i < 6; i++){
            SHAPES[MASKS[i]] = TILES.charAt(i);
        }
    }
    final  byte  []   edges;
    int     traceCount = 0, startCell = -1;
    boolean isClosed;
    final ArrayDeque<Integer> history = new ArrayDeque<>();

    Ice_Cream(List<String> lines) {
        rows    = lines.size();
        cols    = lines.get(0).length();
        width   = cols + 2;
        dirs    = new int  [] {-width, 1, width, -1};
        board   = new char [(rows + 2) * width];
        isTrace = new boolean[board.length];  
        edges   = new byte[2 * board.length];
        Arrays.fill(board, '#');
        for (int row = 0; row < rows; row++){
            for (int col = 0; col < cols; col++){
                char tile   = lines.get(row).charAt(col);
                int cell    = index(row, col);
                board[cell] = tile;
                if (tile != '#'){
                    isTrace[cell] = true;
                    traceCount++;
                    if (startCell < 0) startCell = cell;
                }
            }
        }
    }

    int index(int r, int c) {return (r  + 1) * width + c + 1;}
    int edgeIndex(int cell, int dir) {
        return 2 * (dir == 0 || dir == 3 ? cell + dirs[dir] : cell) + (dir % 2 == 0 ? 1 : 0);
    }
    boolean connects(char tile, int dir) {
        int i = TILES.indexOf(tile);
        return i >= 0 && (MASKS[i] >> dir & 1) == 1;
    }
    boolean setEdge(int edge, byte state) {
        if (edges[edge] == state)   return true;
        if (edges[edge] != UNKNOWN) return false;
        history.push(edge);
        edges[edge]     = state;
        return true;
    }
    void rollback(int mark) {
        while(history.size() > mark) edges[history.pop()] = UNKNOWN;
    }

    int countEdges(int cell, byte state) {
        int n = 0;
        for (int dir = 0; dir < 4; dir++) if (edges[edgeIndex(cell, dir)] == state) n++;
        return n;
    }

    boolean initialize() {  
        boolean ok = true;
        for (int row = 0; row < rows; row++){
            for (int col = 0; col < cols; col++){
                int cell = index(row, col);
                for (int dir = 0; dir < 4; dir++){
                    int edge = edgeIndex(cell, dir);
                    if (!isTrace[cell] || !isTrace[cell + dirs[dir]]) ok &= setEdge(edge, OFF);
                    if (isTrace[cell]  && board[cell] != '.')         ok &= setEdge(edge, connects(board[cell], dir) ? ON : OFF);
                }
            }
        }
        return ok;
    }

    boolean propagate() {
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int cell = 0; cell < isTrace.length; cell++) if (isTrace[cell]) queue.add(cell);
        while (!queue.isEmpty()){
            int cell = queue.poll();
            int on   = countEdges(cell, ON), unknown = countEdges(cell, UNKNOWN);
            if (on > 2 || on + unknown < 2) return false;

            byte forced = on == 2 ? OFF : on + unknown == 2 ? ON : UNKNOWN;
            if (unknown == 0 || forced == UNKNOWN) continue;
            for (int dir = 0; dir < 4; dir++){
                int edge = edgeIndex(cell, dir);
                if (edges[edge] != UNKNOWN) continue;
                if (!setEdge(edge, forced)) return false;
                queue.add(cell + dirs[dir]);
            }
        }
        return true;
    }

    int floodFill(int start, boolean[] visited, boolean onOnly) {
        int [] queue = new int[visited.length];
        int head = 0, tail = 0;
        queue[tail++]  = start;
        visited[start] = true;
        isClosed       = true;

        while(head < tail) {
            int cell = queue[head++];
            if (countEdges(cell, ON) != 2) isClosed = false;
            for (int dir = 0; dir < 4; dir++){
                byte state = edges[edgeIndex(cell, dir)];
                int  next  = cell + dirs[dir];

                if ((onOnly ? state == ON : state != OFF) && !visited[next]){
                    visited[next] = true;
                    queue[tail++] = next;
                }
            }
        }
        return tail;
    }

    int chooseEdge(){
        int best = -1, bestScore = Integer.MAX_VALUE, bestTie = Integer.MAX_VALUE;
        for (int dir = 1; dir <= 2; dir++)
            for (int cell = 0; cell < isTrace.length; cell++){
                if (!isTrace[cell] || edges[edgeIndex(cell, dir)] != UNKNOWN) continue;

                int x       = countEdges(cell, UNKNOWN);
                int y       = countEdges(cell + dirs[dir], UNKNOWN);
                int score   = Math.min(x, y), tie = x + y;
                if (score < bestScore || (score == bestScore && tie < bestTie)){
                    best        = edgeIndex(cell, dir);
                    bestScore   = score;
                    bestTie     = tie;
                } 
            }
        return best;
    }

    boolean hasPrematureCycle(){
        boolean [] visited = new boolean[isTrace.length];
        for (int cell = 0; cell < isTrace.length; cell++){
            if (isTrace[cell] && !visited[cell]){
                int count = floodFill(cell, visited, true);
                if (count < traceCount && isClosed) return true;
            }
        }
        return false;
    }

    boolean search() {
        if(!propagate() || 
            floodFill(startCell, new boolean[isTrace.length], false) != traceCount ||
            hasPrematureCycle()) 
            return false;
        int edge = chooseEdge();
        if (edge < 0) return true;
        int mark = history.size();
        for (byte state : new byte[]{ON, OFF}){
            setEdge(edge, state);
            if (search()) return true;
            rollback(mark);
        }

        return false;
    }

    long calculateTotal(boolean requireComplete) {
        long sum = 0;
        for (int row = 0; row < rows; row++){
            for (int col = 0; col < cols; col++){
                int cell = index(row, col);
                if (!isTrace[cell]) continue;

                int mask = 0;
                for (int dir = 0; dir < 4; dir++){
                    if (edges[edgeIndex(cell, dir)] == ON)
                        mask |= 1 << dir;
                }
                char shape = SHAPES[mask];
                if (shape == 0){
                    if (requireComplete) throw new IllegalStateException("Invalid Solution");
                    continue;
                }
                sum += (1L + row + 1000L * col) * COSTS[TILES.indexOf(shape)];
            }
        }
        return sum;
    }

    public static void main(String[] args) throws Exception{
        List<String> lines = Files.readAllLines(Path.of("input.txt"));
        Ice_Cream solver = new Ice_Cream(lines);
        
        if (!solver.initialize() || !solver.propagate()) throw new IllegalStateException("Invalid input");

        System.out.println("Part One Costs : " + solver.calculateTotal(false));

        if (!solver.search()) throw new IllegalStateException("No Solution Found");
        System.out.println("Part Two Costs : " + solver.calculateTotal(true));

    }
}
