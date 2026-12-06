//Foundation AI Generated
//Personally, went through to understand and tweak

//The 18 moves of the cube: 6 faces x 3 turn amounts (clockwise, half, counter-clockwise).
//Each move is stored as a permutation of the 54 sticker indices:
//after the move, sticker i holds whatever was at position perm[i] before the move.
//Only the 6 clockwise quarter turns are written by hand (see clockwiseCycle),
//the half and counter-clockwise turns are built by applying the quarter turn 2 or 3 times.

public enum Move {
    U(Face.U, 1, "U"), U2(Face.U, 2, "U2"), U_PRIME(Face.U, 3, "U'"),
    R(Face.R, 1, "R"), R2(Face.R, 2, "R2"), R_PRIME(Face.R, 3, "R'"),
    F(Face.F, 1, "F"), F2(Face.F, 2, "F2"), F_PRIME(Face.F, 3, "F'"),
    D(Face.D, 1, "D"), D2(Face.D, 2, "D2"), D_PRIME(Face.D, 3, "D'"),
    L(Face.L, 1, "L"), L2(Face.L, 2, "L2"), L_PRIME(Face.L, 3, "L'"),
    B(Face.B, 1, "B"), B2(Face.B, 2, "B2"), B_PRIME(Face.B, 3, "B'");

    //which face turns, and how many clockwise quarter turns (1, 2 or 3)
    private final Face face;
    private final int quarterTurns;
    //standard cube notation, used when printing a solution
    private final String notation;
    //filled in by the static block below, once, when the class loads
    private int[] perm;
    private Move inverse;

    Move(Face face, int quarterTurns, String notation) {
        this.face = face;
        this.quarterTurns = quarterTurns;
        this.notation = notation;
    }

    //build every move's permutation and inverse once, so the search never rebuilds them
    static {
        for (Move move : values()) {
            int[] quarter = clockwisePermutation(move.face);
            //start from "nothing moves" and apply the quarter turn quarterTurns times
            int[] p = identity();
            for (int i = 0; i < move.quarterTurns; i++) {
                p = compose(p, quarter);
            }
            move.perm = p;
        }
        //the inverse of a move is the same face turned the rest of the way around (4 - turns)
        for (Move move : values()) {
            for (Move other : values()) {
                if (other.face == move.face && other.quarterTurns == 4 - move.quarterTurns) {
                    move.inverse = other;
                }
            }
        }
    }

    //getters
    public Face face() {
        return face;
    }

    public int quarterTurns() {
        return quarterTurns;
    }

    public Move inverse() {
        return inverse;
    }

    //package-private and NOT copied, for speed: Cube reads it millions of times during search.
    //Never modify the returned array.
    int[] permutation() {
        return perm;
    }

    @Override
    public String toString() {
        return notation;
    }

    //---------- notation ----------

    //true when both moves turn the same face (e.g. R and R2).
    //Two same-face moves in a row are always wasteful, since they combine into one move.
    public boolean sameFace(Move other) {
        return other != null && face == other.face;
    }

    //looks up one move by its notation, e.g. "R", "U2", "F'"
    public static Move parse(String token) {
        for (Move move : values()) {
            if (move.notation.equals(token)) {
                return move;
            }
        }
        throw new IllegalArgumentException("Unknown move: \"" + token + "\"");
    }

    //parses a whole space-separated sequence, e.g. "R U2 F'"
    public static Move[] parseSequence(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return new Move[0];
        }
        //"\\s+" splits on any run of whitespace, so extra spaces don't matter
        String[] tokens = trimmed.split("\\s+");
        Move[] moves = new Move[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            moves[i] = parse(tokens[i]);
        }
        return moves;
    }

    //the reverse of parseSequence: moves back into notation, e.g. "R U2 F'"
    public static String format(Move... moves) {
        StringBuilder sb = new StringBuilder();
        for (Move move : moves) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(move.notation);
        }
        return sb.toString();
    }

    //---------- building the permutations ----------

    //the clockwise quarter turn of one face, as a 54-entry permutation
    private static int[] clockwisePermutation(Face face) {
        int[] p = identity();

        //Part 1: the 8 stickers on the turning face rotate.
        //Looking straight at the face, new (r, c) takes the sticker from old (2-c, r).
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                p[Cube.index(face, r, c)] = Cube.index(face, 2 - c, r);
            }
        }

        //Part 2: the 12 stickers on the four neighbouring faces move in a cycle.
        //strip 0 -> strip 1 -> strip 2 -> strip 3 -> strip 0, sticker i to sticker i.
        int[][] strips = clockwiseCycle(face);
        for (int k = 0; k < 4; k++) {
            int[] from = strips[k];
            int[] to = strips[(k + 1) % 4];
            for (int i = 0; i < 3; i++) {
                p[to[i]] = from[i];
            }
        }
        return p;
    }

    //The four strips of 3 stickers that move during a clockwise turn of this face,
    //listed in the order they travel. Each strip is a starting (row, col) on a face,
    //plus the step to take to reach the next sticker of the strip.
    //This is the table from the design discussion, written as data.
    private static int[][] clockwiseCycle(Face face) {
        switch (face) {
            case U: return new int[][] {
                strip(Face.F, 0, 0, 0, 1), strip(Face.L, 0, 0, 0, 1),
                strip(Face.B, 0, 0, 0, 1), strip(Face.R, 0, 0, 0, 1) };
            case D: return new int[][] {
                strip(Face.F, 2, 0, 0, 1), strip(Face.R, 2, 0, 0, 1),
                strip(Face.B, 2, 0, 0, 1), strip(Face.L, 2, 0, 0, 1) };
            case F: return new int[][] {
                strip(Face.U, 2, 0, 0, 1), strip(Face.R, 0, 0, 1, 0),
                strip(Face.D, 0, 2, 0, -1), strip(Face.L, 2, 2, -1, 0) };
            case B: return new int[][] {
                strip(Face.U, 0, 0, 0, 1), strip(Face.L, 2, 0, -1, 0),
                strip(Face.D, 2, 2, 0, -1), strip(Face.R, 0, 2, 1, 0) };
            case R: return new int[][] {
                strip(Face.F, 0, 2, 1, 0), strip(Face.U, 0, 2, 1, 0),
                strip(Face.B, 2, 0, -1, 0), strip(Face.D, 0, 2, 1, 0) };
            case L: return new int[][] {
                strip(Face.U, 0, 0, 1, 0), strip(Face.F, 0, 0, 1, 0),
                strip(Face.D, 0, 0, 1, 0), strip(Face.B, 2, 2, -1, 0) };
            default: throw new IllegalArgumentException("Unknown face " + face);
        }
    }

    //the 3 array indices of a strip: (row, col), (row + dRow, col + dCol), (row + 2dRow, col + 2dCol)
    private static int[] strip(Face face, int row, int col, int dRow, int dCol) {
        int[] s = new int[3];
        for (int i = 0; i < 3; i++) {
            s[i] = Cube.index(face, row + i * dRow, col + i * dCol);
        }
        return s;
    }

    //a permutation where every sticker stays where it is
    private static int[] identity() {
        int[] p = new int[Cube.STICKERS];
        for (int i = 0; i < p.length; i++) {
            p[i] = i;
        }
        return p;
    }

    //"do first, then second" as a single permutation.
    //After first, position j holds old[first[j]]. After second, position i holds that at j = second[i].
    private static int[] compose(int[] first, int[] second) {
        int[] c = new int[first.length];
        for (int i = 0; i < c.length; i++) {
            c[i] = first[second[i]];
        }
        return c;
    }
}
