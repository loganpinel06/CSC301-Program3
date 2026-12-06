//Foundation AI Generated
//Personally, went through to understand and tweak

//Handles scrambling a cube with Java Random.
//Does not Move the same twice in a row

import java.util.Random;

//Generates random scrambles: sequences of moves that never turn the same face twice in a row.
public class Scrambler {
    private static final Move[] ALL_MOVES = Move.values();

    private final Random random;

    //different scrambles every run
    public Scrambler() {
        this.random = new Random();
    }

    //same seed = same scrambles every run, so benchmark runs are repeatable and comparable
    public Scrambler(long seed) {
        this.random = new Random(seed);
    }

    public Move[] scramble(int length) {
        if (length < 0) {
            throw new IllegalArgumentException("Scramble length can't be negative: " + length);
        }
        Move[] moves = new Move[length];
        Move previous = null;
        for (int i = 0; i < length; i++) {
            Move next;
            //keep picking until we get a move on a different face than the last one
            do {
                next = ALL_MOVES[random.nextInt(ALL_MOVES.length)];
            } while (next.sameFace(previous));
            moves[i] = next;
            previous = next;
        }
        return moves;
    }
}
