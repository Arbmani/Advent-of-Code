import java.util.*;

public class Map {
    char [] grid;
    int rows, cols;
    int [][] distances;
    List<Integer> robots    = new ArrayList<>();
    List<Integer> shelters  = new ArrayList<>(); 


    int [] occupied;
    int [] nearest;


    public Map(List<String> lines) {
        rows = lines.size();
        cols = lines.get(0).length();
        grid = new char[rows * cols];
        for (int row = 0; row < rows; row++){
            for (int col = 0; col < cols; col++){
                int pos = row * cols + col;
                grid[pos] = lines.get(row).charAt(col);
                if      (grid[pos] == '@')  robots.add(pos);
                else if (grid[pos] == 'S')  shelters.add(pos);
            }
        }
    }

    static final class Key {
        final int [] positions;
        final int    hash;

        Key(int [] positions){
            this.positions = positions;
            this.hash      = Arrays.hashCode(positions);
        }
        @Override
        public int hashCode() {return hash;}

        @Override
        public boolean equals(Object o) {return o instanceof Key k && Arrays.equals(positions, k.positions);}
    }

    static final class Node {
        final   int []  positions;
        final   int     g;
        final   int     f;
        Node(int[] positions, int g, int f){
            this.positions  = positions;
            this.g          = g;
            this.f          = f; 
        }
    }

    int [] bfs(int start){
        int [] dist = new int[grid.length];
        Arrays.fill(dist, -1);

        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        dist[start] = 0;

        int [] directions = {-cols, cols, -1, 1};
        while (!queue.isEmpty()) {
            int pos = queue.poll();
            for (int dir : directions){
                int next = pos + dir;
                if (next < 0 || next >= grid.length || dist[next] != -1) continue;
                if (dir == -1 && pos % cols == 0)                        continue;
                if (dir ==  1 && pos % cols == cols -1)                  continue;
                if (grid[next] == '#')                                   continue;
                dist[next] = dist[pos] + 1;
                queue.add(next);
            }
        }
        return dist;
    }   
    void calculateDistances(){
        distances = new int[robots.size()][shelters.size()];
        for (int i = 0; i < shelters.size(); i++){
            int [] dist = bfs(shelters.get(i));
            for (int j = 0; j < robots.size(); j++){
                distances[j][i] = dist[robots.get(j)];
            }
        }
    }


    long minimumDistance() {
        int robotCount   = robots.size();
        int shelterCount = shelters.size();
        if (robotCount > shelterCount) return -1;
        long FORBIDDEN  = (long) robotCount * grid.length + 1;
        long INF        = Long.MAX_VALUE / 4;

        long [] robotPotential   = new long[robotCount + 1];
        long [] shelterPotential = new long[shelterCount + 1];

        int  [] assignedRobot    = new int[shelterCount + 1];
        int  [] previousShelter  = new int[shelterCount + 1];

        for (int robot = 1; robot <= robotCount; robot++){
            assignedRobot[0] = robot;
            long [] minCost = new long[shelterCount + 1];
            Arrays.fill(minCost, INF);
            boolean [] visited = new boolean[shelterCount + 1];
            int currShelter    = 0;

            do {
                visited[currShelter] = true;
                int currRobot = assignedRobot[currShelter];
                long delta = INF;
                int nextShelter = 0;
                for (int shelter = 1; shelter <= shelterCount; shelter++){
                    if (visited[shelter]) continue;
                    long dist = distances[currRobot - 1][shelter - 1];
                    long cost = dist == -1 ? FORBIDDEN : dist;
                    long reductionCost = cost - robotPotential[currRobot] - shelterPotential[shelter];
                    if (reductionCost < minCost[shelter]){
                        minCost[shelter] = reductionCost;
                        previousShelter[shelter] = currShelter;
                    }
                    if (minCost[shelter] < delta){
                        delta = minCost[shelter];
                        nextShelter = shelter;
                    }
                }

                for (int shelter = 0; shelter <= shelterCount; shelter++){
                    if (visited[shelter]){
                        robotPotential[assignedRobot[shelter]] += delta;
                        shelterPotential[shelter] -= delta;
                    } else{
                        minCost[shelter] -= delta;
                    }
                }
                currShelter = nextShelter;
            } while(assignedRobot[currShelter] != 0);

            do {
                int previous = previousShelter[currShelter];
                assignedRobot[currShelter] = assignedRobot[previous];
                currShelter = previous;
            } while(currShelter != 0);
        }
        long ans = 0;
        for (int shelter = 1; shelter <= shelterCount; shelter++){
            int robot = assignedRobot[shelter];
            if (robot == 0) continue;
            int dist = distances[robot - 1][shelter -1];
            if (dist == -1) return -1;
            ans += dist;
        }

        return ans;
    }

    int [] moveRobots(int [] positions, char dir){
        int move = switch (dir) {
            case 'U' -> -cols;
            case 'D' ->  cols;
            case 'L' -> -1;
            case 'R' ->  1;
            default -> throw new IllegalArgumentException("Invalid direction");
        };
        int     n            = positions.length;
        int []  newPositions = new int[n];

        if (occupied == null) {
            occupied = new int[grid.length];
            Arrays.fill(occupied, -1);
        }
        for (int i = 0; i < n; i++) occupied[positions[i]] = i;
        for (int k = 0; k < n; k++) {
            int  i      = move > 0 ? n - 1 - k : k;
            int pos     = positions[i];
            int nextPos = pos + move;  

            boolean canMove = nextPos >= 0 && nextPos < grid.length && grid[nextPos] != '#';
            if (canMove && dir == 'L' && pos % cols == 0)           canMove = false;
            if (canMove && dir == 'R' && pos % cols == cols - 1)    canMove = false;
            if (canMove){
                int j = occupied[nextPos];
                if (j != -1 && newPositions[j] == positions[j]) canMove = false;
            }
            newPositions[i] = canMove ? nextPos : pos;
        }
        for (int i = 0; i < n; i++) occupied[positions[i]] = -1;
        return newPositions; 
    }
    void calculateNearest() {
        nearest = new int[grid.length];
        Arrays.fill(nearest, -1);
        Queue<Integer> queue = new ArrayDeque<>();
        for (int s : shelters){
            nearest[s] = 0;
            queue.add(s);
        }

        int [] directions = {-cols, cols, -1, 1};
        while (!queue.isEmpty()){
            int pos = queue.poll();
            for (int dir : directions){
                int next = pos + dir;
                if (next < 0 || next >= grid.length || nearest[next] != -1) continue;
                if (dir == -1 && pos % cols == 0)                           continue;
                if (dir == 1  && pos % cols == cols - 1)                    continue;
                if (grid[next] == '#')                                      continue;

                nearest[next] = nearest[pos] + 1;
                queue.add(next);
            }
        }
    }

    int largestDist(int [] positions) {
        int largestDist = 0;
        for (int pos : positions) {
            int dist = nearest[pos];
            if (dist < 0) return -1;
            largestDist = Math.max(largestDist, dist);
        }
        return largestDist;
    }

    int minimumBroadcastInstruction(){
        if (robots.size() > shelters.size()) return -1;
        calculateNearest();
        int [] start = new int[robots.size()];
        for (int i = 0; i < start.length; i++){
            start[i] = robots.get(i);
        }
        Arrays.sort(start);
        int largestDist = largestDist(start);
        if (largestDist < 0) return -1;
        PriorityQueue<Node> pq = new PriorityQueue<>(
            Comparator.
            <Node>comparingInt(n -> n.f)
            .thenComparingInt(n -> -n.g));        
        HashMap<Key, Integer> best = new HashMap<>();
        pq.add(new Node(start, 0, largestDist));
        best.put(new Key(start), 0);
        
        char [] dirs = {'U', 'D', 'L', 'R'};
        while(!pq.isEmpty()){
            Node cur = pq.poll();
            if (cur.g > best.get(new Key(cur.positions))) continue;
            if (cur.f == cur.g) return cur.g;
            for (char dir : dirs){
                int [] newPos = moveRobots(cur.positions, dir);
                Arrays.sort(newPos);
                largestDist = largestDist(newPos);
                if (largestDist < 0) continue;
                int ng = cur.g + 1;
                Key key = new Key(newPos);
                Integer old = best.get(key);
                if (old != null && old <= ng) continue;
                best.put(key, ng);
                pq.add(new Node(newPos, ng, ng + largestDist));
            }
        }
        return -1;
        

    }

}
