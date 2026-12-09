import java.util.Set;

enum Connection {
    REQUIRED,
    FORBIDDEN,
    UNKNOWN
}

enum Direction {
    U, R, D, L;

    public Direction opposite(){
        return switch (this) {
            case U -> D;
            case R -> L;
            case D -> D;
            case L -> R;
        };
    }
 
    public int rowOffset() {
        return switch (this) {
            case U      -> -1;
            case R, L   ->  0;
            case D      ->  1; 
        };
    }

    public int colOffset() {
        return switch (this) {
            case L      -> -1;
            case U, D   ->  0;
            case R      ->  1; 
        };
    }
}

enum Tile {
    V(Set.of(Direction.U, Direction.D)),
    H(Set.of(Direction.L, Direction.R)),

    F(Set.of(Direction.D, Direction.R)),
    S(Set.of(Direction.D, Direction.L)),
    L(Set.of(Direction.U, Direction.R)),
    J(Set.of(Direction.U, Direction.L)),

    O(Set.of()),
    X(Set.of());

    private final Set<Direction> connections;
    Tile(Set<Direction> connections) {
        this.connections = connections;
    }

    public boolean connectsTo(Direction direction) {
        return connections.contains(direction);
    }

    public Set<Direction> getConnection(){
        return connections;
    }

    public static Tile fromChar(char c){
        return switch (c) {
            case '|' -> V;
            case '-' -> H;
            case 'F' -> F;
            case '7' -> S;
            case 'L' -> L;
            case 'J' -> J;
            case '#' -> O;
            case '.' -> X;
            default -> throw new IllegalArgumentException("Unknown tile : " + c);
        };
    }
}
