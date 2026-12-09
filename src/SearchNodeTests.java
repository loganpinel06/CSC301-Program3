//Foundation AI Generated
//Personally, went through to understand and tweak

import java.util.Arrays;

//run with: java -cp out SearchNodeTests
public class SearchNodeTests {
    public static void main(String[] args) {
        TestReport report = new TestReport("SearchNode tests");
        Cube solved = Cube.solved();
        SearchNode root = new SearchNode(solved);

        //1. The root holds the starting cube and has no moves in either direction.
        report.section("The root node",
                       "a root holds the starting cube, has no parent or move, and empty paths in both directions");
        report.check(solved.equals(root.cube()), "root stores the starting cube");
        report.check(root.parent() == null, "root has no parent");
        report.check(root.move() == null, "root has no incoming move");
        report.check(root.depth() == 0, "root has depth 0");
        report.check(Arrays.equals(root.path(), new Move[0]), "root path() is empty");
        report.check(Arrays.equals(root.pathToRoot(), new Move[0]), "root pathToRoot() is empty");

        //2. A child records the parent and the move that produced it.
        report.section("A child node",
                       "child() links to its parent, records its move and depth, and never changes the parent's cube");
        SearchNode first = root.child(Move.R);
        report.check(first.parent() == root, "first child links to the root");
        report.check(first.move() == Move.R, "first child records R");
        report.check(first.depth() == 1, "first child has depth 1");
        report.check(solved.apply(Move.R).equals(first.cube()), "first child's cube equals solved after R");
        report.check(solved.equals(root.cube()), "creating a child leaves the root cube unchanged");

        //3. The forward path lists the moves in the order they were applied.
        report.section("path(): root to node",
                       "path() lists the moves in the order they were applied");
        SearchNode node = first.child(Move.U2).child(Move.F_PRIME);
        Move[] forward = node.path();
        report.check(node.depth() == 3, "three moves give depth 3");
        report.check(Arrays.equals(forward, new Move[] {Move.R, Move.U2, Move.F_PRIME}),
                     "path() returns R U2 F' (got " + Move.format(forward) + ")");
        report.check(solved.apply(forward).equals(node.cube()), "applying path() to the root reaches the node's cube");

        //4. The return path reverses the order and inverts each move.
        report.section("pathToRoot(): node back to root",
                       "pathToRoot() reverses the order and inverts each move (socks and shoes)");
        Move[] backward = node.pathToRoot();
        report.check(Arrays.equals(backward, new Move[] {Move.F, Move.U2, Move.R_PRIME}),
                     "pathToRoot() returns F U2 R' (got " + Move.format(backward) + ")");
        report.check(node.cube().apply(backward).equals(solved), "applying pathToRoot() returns to the solved cube");

        report.finish();
    }
}
