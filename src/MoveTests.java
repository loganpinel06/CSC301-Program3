//Foundation AI Generated
//Personally, went through to understand and tweak

//Checks for the moves (phase 2 of the design diary). Run with: java -cp out MoveTests
public class MoveTests {
    public static void main(String[] args) {
        TestReport report = new TestReport("Move tests");
        Cube solved = Cube.solved();

        //1. any move done 4 times returns to solved
        report.section("Turning a face all the way around",
                       "any move done 4 times must return to the solved cube");
        TestReport.Group fourTimes = report.group("every move x4 returns to solved");
        for (Move m : Move.values()) {
            fourTimes.check(solved.apply(m, m, m, m).isSolved(), m + " x4");
        }
        fourTimes.finish();

        //2. a move followed by its inverse returns to solved
        report.section("Undoing a move",
                       "a move followed by its inverse must cancel out");
        TestReport.Group undo = report.group("every move followed by its inverse returns to solved");
        for (Move m : Move.values()) {
            undo.check(solved.apply(m, m.inverse()).isSolved(), m + " then " + m.inverse());
        }
        undo.finish();

        //3. (A B A' B') x6 = solved for every pair of neighbouring faces.
        //   This is the test that catches a wrong strip in the cycle table.
        report.section("Neighbouring faces connect correctly",
                       "(A B A' B') x6 = solved for every pair of adjacent faces; catches a wrong strip in the cycle table");
        TestReport.Group commutators = report.group("every adjacent-face pair (A B A' B') x6 returns to solved");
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
                commutators.check(c.isSolved(), "(" + a + " " + b + " " + a.inverse() + " " + b.inverse() + ") x6");
            }
        }
        commutators.finish();

        //4. a single move really changes the cube, and equals/hashCode agree
        report.section("Cube identity",
                       "moves really change the cube, and equals/hashCode agree (needed for HashMap lookups)");
        report.check(!solved.apply(Move.R).isSolved(), "R changes the cube");
        report.check(solved.apply(Move.R, Move.U).equals(solved.apply(Move.R, Move.U)), "the same moves give equal cubes");
        report.check(solved.apply(Move.R, Move.U).hashCode() == solved.apply(Move.R, Move.U).hashCode(),
                     "equal cubes have equal hash codes");
        report.check(!solved.apply(Move.R, Move.U).equals(solved.apply(Move.U, Move.R)), "R U is a different cube from U R");

        //5. after R from solved, U's right column is green (F's color)
        report.section("Stickers land in the right place",
                       "after R from solved, U's right column must show the front face's color");
        Cube r = solved.apply(Move.R);
        report.check(r.getSticker(Face.U, 0, 2) == Color.GREEN && r.getSticker(Face.U, 2, 2) == Color.GREEN,
                     "R puts green on U's right column");

        report.finish();
    }

    private static boolean isOpposite(Face a, Face b) {
        //in the order U,R,F,D,L,B the opposite face is 3 places away
        return Math.abs(a.ordinal() - b.ordinal()) == 3;
    }
}
