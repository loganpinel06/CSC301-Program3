//AI Assisted

import java.util.Arrays;

//run with: java -cp out SearchNodeTests
public class SearchNodeTests {
    private static int failures = 0;

    public static void main(String[] args) {
        Cube solved = Cube.solved();
        SearchNode root = new SearchNode(solved);

        //1. The root holds the starting cube and has no moves in either direction.
        check(solved.equals(root.cube()), "Root stores the starting cube");
        check(root.parent() == null, "Root has no parent");
        check(root.move() == null, "Root has no incoming move");
        check(root.depth() == 0, "Root has depth 0");
        check(Arrays.equals(root.path(), new Move[0]), "Root path is empty");
        check(Arrays.equals(root.pathToRoot(), new Move[0]), "Root return path is empty");

        //2. A child records the parent and the move that produced it.
        SearchNode first = root.child(Move.R);
        check(first.parent() == root, "First child links to the root");
        check(first.move() == Move.R, "First child records R");
        check(first.depth() == 1, "First child has depth 1");
        check(solved.apply(Move.R).equals(first.cube()), "First child's cube equals solved after R");
        check(solved.equals(root.cube()), "Creating a child leaves the root cube unchanged");

        //3. The forward path lists the moves in the order they were applied.
        SearchNode node = first.child(Move.U2).child(Move.F_PRIME);
        Move[] forward = node.path();
        check(node.depth() == 3, "Three moves give depth 3");
        check(Arrays.equals(forward, new Move[] {Move.R, Move.U2, Move.F_PRIME}),
              "path() returns R U2 F'");
        check(forward != null && solved.apply(forward).equals(node.cube()),
              "Applying path() reaches the node's cube");

        //4. The return path reverses the order and inverts each move.
        Move[] backward = node.pathToRoot();
        check(Arrays.equals(backward, new Move[] {Move.F, Move.U2, Move.R_PRIME}),
              "pathToRoot() returns F U2 R'");
        check(backward != null && node.cube().apply(backward).equals(solved),
              "Applying pathToRoot() returns to the solved cube");

        System.out.println(failures == 0 ? "All search node tests passed." : failures + " test(s) FAILED.");
    }

    private static void check(boolean ok, String name) {
        if (!ok) {
            failures++;
            System.out.println("FAIL: " + name);
        }
    }
}
