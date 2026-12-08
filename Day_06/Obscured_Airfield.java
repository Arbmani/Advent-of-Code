import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;


public class Obscured_Airfield {
    private static Map<Integer, List<Integer>> adjList = new HashMap<>();

    private static void readInput(String filename) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(filename));

        for (String line : lines){
            String [] parts         = line.split("-");
            int       source        = Integer.parseInt(parts[0]);
            String [] destinations  = parts[1].split(",");

            for (String destination : destinations){
                int neighbor = Integer.parseInt(destination);
                adjList.computeIfAbsent(source, k -> new ArrayList<>()).add(neighbor);
                adjList.computeIfAbsent(neighbor, k -> new ArrayList<>()).add(source);
            }
        }
    }

    private static int bfs(int start) {
        Set<Integer>   visisted = new HashSet<>();
        Queue<Integer> queue     = new LinkedList<>();

        visisted.add(start);
        queue.add(start);

        int dist = -1;
        while(!queue.isEmpty()){
            int nodesInLayer = queue.size();
            dist++;

            for (int i = 0; i < nodesInLayer; i++){
                int curr = queue.poll();
                for (int neighbor : adjList.get(curr)){
                    if (visisted.add(neighbor)) queue.add(neighbor);
                }
            }
        }
        return dist;
    }

    private static Map<Integer, Integer> getDistances(int start){
        Map<Integer, Integer> distances = new HashMap<>();
        Queue<Integer>        queue     = new LinkedList<>();

        distances.put(start, 0);
        queue.add(start);

        while(!queue.isEmpty()) {
            int curr = queue.poll();
            for (int neighbor : adjList.get(curr)){
                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, distances.get(curr) + 1);
                    queue.add(neighbor);
                }
            }
        }
        return distances;
    }


    private static int findCenter(){
        int min     = Integer.MAX_VALUE;
        int center  = -1;
    
        for (int node : adjList.keySet()) {
            int curr = bfs(node);
            if (min > curr){
                center = node;
                min    = curr; 
            }
        }
        return center;
    }

    private static List<int[]> triangulate(int d1, int d2, int d3) {
        List<int[]> candidates = new ArrayList<>();

        for (int x = 47 - d1; x <= 47 + d1; x++) {
            int remaining = d1 - Math.abs(x - 47);
            for (int sign : new int[]{-1, 1}){
                int y = 30 + sign * remaining;
                int distance2 = Math.abs(x - 29) + Math.abs(y - 59);
                int distance3 = Math.abs(x - 56) + Math.abs(y - 35);
                if (distance2 == d2 && distance3 == d3) candidates.add(new int[]{x, y});
            }
        }
        return candidates;
    }

    private static Map<Integer, List<int[]>> getAllCandidates(Map<Integer, Integer> d1, Map<Integer, Integer> d2, Map<Integer, Integer> d3) {
        Map<Integer, List<int[]>> allCandidates = new HashMap<>();
        for (int node : adjList.keySet()){
            List<int[]> candidates = triangulate(d1.get(node), d2.get(node), d3.get(node));
            allCandidates.put(node, candidates);
        }

        return allCandidates;
    }

    private static boolean isAdjacent(int[] a, int [] b){
        return Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) == 1;
    }

    private static void resolveCandidates(Map<Integer, List<int[]>> candidates){
        boolean changed;
        do {
            changed = false;
            for (int node : adjList.keySet()){
                List<int[]> currentCandidates   = candidates.get(node);
                Iterator<int[]> iterator        = currentCandidates.iterator();

                while(iterator.hasNext()){
                    int [] position = iterator.next();
                    boolean valid = true;

                    for (int neighbor : adjList.get(node)) {
                        boolean hasSupport = false;

                        for (int[] neighborPosition : candidates.get(neighbor)){
                            if (isAdjacent(position, neighborPosition)){
                                hasSupport = true;
                                break;
                            }
                        }
                        if (!hasSupport){
                            valid = false;
                            break;
                        }
                    }
                    if (!valid){
                        iterator.remove();
                        changed = true;
                    }
                }
            }
        } while(changed);
    }



    public static void main(String[] args) throws IOException {
        readInput("input.txt");

        System.out.println("Center is : " + findCenter());

        Map<Integer, Integer> distancesFrom1 = getDistances(1);
        Map<Integer, Integer> distancesFrom2 = getDistances(2);
        Map<Integer, Integer> distancesFrom3 = getDistances(3);
        
        System.out.println("1 -> 2 is : " + distancesFrom1.get(2));
        System.out.println("1 -> 3 is : " + distancesFrom1.get(3));
        System.out.println("2 -> 3 is : " + distancesFrom2.get(3));

        System.out.println("1 -> 2026 is : " + distancesFrom1.get(2026));
        System.out.println("2 -> 2026 is : " + distancesFrom2.get(2026));
        System.out.println("3 -> 2026 is : " + distancesFrom3.get(2026));

        System.out.println(adjList.get(2026));


        Map<Integer, List<int[]>> allCandidates = getAllCandidates(distancesFrom1, distancesFrom2, distancesFrom3);
        resolveCandidates(allCandidates);
        
        //for (int node : allCandidates.keySet()){
        //    List<int[]> positions = allCandidates.get(node);
        //    if (positions.size() > 1){
        //        System.out.println("Ambiguous node : " + node);
        //        for (int[] p : positions) System.out.println("      :" + Arrays.toString(p));
        //    }
        //}
        System.out.println("2026 candidates : ");
        for (int[] p : allCandidates.get(2026)){
            System.out.println(Arrays.toString(p));
        }
        
        int minCandidates       = Integer.MAX_VALUE;
        int maxCandidates       = 0;
        int uniqueCandidates    = 0;

        for (int node : allCandidates.keySet()){
            int count = allCandidates.get(node).size();
            minCandidates = Math.min(minCandidates, count);
            maxCandidates = Math.max(maxCandidates, count);
            if (count == 1) uniqueCandidates++;
            //System.out.println("Node " + node + "Candidates : " + count);
        }
        


        System.out.println("minCandidates " + minCandidates);
        System.out.println("maxCandidates " + maxCandidates);
        System.out.println("uniqueCandidates " + uniqueCandidates);
    }
}
