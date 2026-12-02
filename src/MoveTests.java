//AI Assisted

//Simple checks for the moves (phase 2 of the design diary). Run with: java -cp out MoveTests
public class MoveTests {
    private static int failures = 0;

    public static void main(String[] args) {
        Cube solved = Cube.solved();

        //1. any move done 4 times returns to solved
        for (Move m : Move.values()) {
            check(solved.apply(m, m, m, m).isSolved(), m + " x4 = solved");
        }

        //2. a move followed by its inverse returns to solved
        for (Move m : Move.values()) {
            check(solved.apply(m, m.inverse()).isSolved(), m + " then " + m.inverse() + " = solved");
        }

        //3. (A B A' B') x6 = solved for every pair of neighbouring faces.
        //   This is the test that catches a wrong strip in the cycle table.
        Move[] quarters = {Move.U, Move.R, Move.F, Move.D, Move.L, Move.B};
        for (Move a : quarters) {
            for (Move b : quarters) {
                if (a == b || isOpposite(a.face(), b.face())) {
                    continue;
                }
                Cube c = solved;
                for (int i = 0; i < 6; i++) {
                    c = c.apply(a, b, a.inverse(), b.inverse());
                }
                check(c.isSolved(), "(" + a + " " + b + " " + a.inverse() + " " + b.inverse() + ") x6 = solved");
            }
        }

        //4. a single move really changes the cube, and equals/hashCode agree
        check(!solved.apply(Move.R).isSolved(), "R changes the cube");
        check(solved.apply(Move.R, Move.U).equals(solved.apply(Move.R, Move.U)), "same moves give equal cubes");
        check(solved.apply(Move.R, Move.U).hashCode() == solved.apply(Move.R, Move.U).hashCode(), "equal cubes, equal hashes");
        check(!solved.apply(Move.R, Move.U).equals(solved.apply(Move.U, Move.R)), "R U differs from U R");

        //5. after R from solved, U's right column is green (F's color)
        Cube r = solved.apply(Move.R);
        check(r.getSticker(Face.U, 0, 2) == Color.GREEN && r.getSticker(Face.U, 2, 2) == Color.GREEN,
              "R puts green on U's right column");

        System.out.println(failures == 0 ? "All move tests passed." : failures + " test(s) FAILED.");
    }

    private static boolean isOpposite(Face a, Face b) {
        //in the order U,R,F,D,L,B the opposite face is 3 places away
        return Math.abs(a.ordinal() - b.ordinal()) == 3;
    }

    private static void check(boolean ok, String name) {
        if (!ok) {
            failures++;
            System.out.println("FAIL: " + name);
        }
    }
}
