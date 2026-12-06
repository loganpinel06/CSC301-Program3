//AI Generated

//Tests for BackTree. Run with: java -cp out BackTreeTests
public class BackTreeTests {
    public static void main(String[] args) {
        TestReport report = new TestReport("BackTree tests");
        //Use the cost function that counts misplaced stickers.
        CostFunction costFunction = new WrongStickerCost();

        //Build a tree containing only the solved root.
        report.section("Depth-0 tree (limitHash = 0)",
                       "a tree with no moves holds only the solved cube");
        BackTree rootOnly = new BackTree(new SearchConfig(0, 0, 0), costFunction);
        checkRoot(report, rootOnly);
        report.check(rootOnly.countAtCost(0) == 1, "the solved root is stored exactly once");
        report.check(rootOnly.find(Cube.solved().apply(Move.R)) == null, "a cube one move away (R) is not in the tree");

        //Build through depth 3 for Table 1 and exhaustive scramble checks.
        report.section("Depth-3 tree vs. the paper's Table 1",
                       "the number of stored cubes for every cost must match the paper's level-3 column");
        BackTree depthThree = new BackTree(new SearchConfig(0, 0, 3), costFunction);
        checkRoot(report, depthThree);
        //Table 1 counts for costs 0 through 48 at depth 3.
        int[] expectedThree = {
            //Costs 0 through 9.
            1, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            //Costs 10 through 19.
            0, 0, 72, 0, 24, 0, 144, 0, 48, 0,
            //Costs 20 through 29.
            24, 0, 192, 96, 546, 48, 168, 48, 528, 96,
            //Costs 30 through 39.
            576, 672, 1056, 0, 0, 0, 0, 0, 0, 0,
            //Costs 40 through 48.
            0, 0, 0, 0, 0, 0, 0, 0, 0
        };
        checkCounts(report, depthThree, expectedThree, 4339, 3);

        //Check every move sequence of lengths 0 through limitHash.
        report.section("Every sequence of up to 3 moves (depth-3 tree)",
                       "all 6,175 sequences of 0-3 moves (any of the 18 moves each time) must be found, "
                       + "and pathToRoot() must solve them");
        TestReport.Group found = report.group("every sequence is found in the tree");
        TestReport.Group solvedBack = report.group("pathToRoot() solves every found sequence");
        checkScrambles(depthThree, Cube.solved(), 3, "", found, solvedBack);
        found.finish();
        solvedBack.finish();

        //Build through depth 4 to check the next Table 1 column.
        report.section("Depth-4 tree vs. the paper's Table 1",
                       "the level-4 column must match too; 55 copies of the solved cube are stored, "
                       + "but the first one found must still be the depth-0 root");
        BackTree depthFour = new BackTree(new SearchConfig(0, 0, 4), costFunction);
        checkRoot(report, depthFour);
        //Table 1 counts for costs 0 through 48 at depth 4.
        int[] expectedFour = {
            //Costs 0 through 9.
            55, 0, 0, 0, 0, 0, 0, 0, 0, 0,
            //Costs 10 through 19.
            0, 0, 336, 0, 72, 96, 264, 0, 144, 384,
            //Costs 20 through 29.
            984, 480, 1920, 1152, 1746, 1968, 1656, 1776, 2784, 2304,
            //Costs 30 through 39.
            4176, 2592, 9144, 5184, 5424, 3456, 5424, 5472, 3456, 864,
            //Costs 40 through 48.
            1776, 0, 0, 0, 0, 0, 0, 0, 0
        };
        checkCounts(report, depthFour, expectedFour, 65089, 4);

        report.finish();
    }

    //Check that the solved cube is found as the original depth-0 root.
    private static void checkRoot(TestReport report, BackTree tree) {
        SearchNode root = tree.find(Cube.solved());
        report.check(root != null, "the solved cube is found");
        //Avoid calling methods on a missing node.
        if (root == null) {
            return;
        }
        report.check(root.depth() == 0 && root.parent() == null && root.pathToRoot().length == 0,
                     "it is the depth-0 root (no parent, empty return path)");
    }

    //Compare stored node counts with one column of Table 1.
    private static void checkCounts(TestReport report, BackTree tree, int[] expected, int expectedTotal, int depth) {
        TestReport.Group buckets = report.group("every cost bucket (0-48) matches Table 1 at depth " + depth);
        int total = 0;
        for (int cost = 0; cost < expected.length; cost++) {
            int actual = tree.countAtCost(cost);
            buckets.check(actual == expected[cost], "cost " + cost + ": expected " + expected[cost] + ", got " + actual);
            total += actual;
        }
        buckets.finish();
        report.check(total == expectedTotal, "total stored nodes: " + total + " (paper: " + expectedTotal + ")");
    }

    //Test the current cube, then recursively generate longer sequences.
    private static void checkScrambles(BackTree tree, Cube cube, int remaining, String sequence,
                                       TestReport.Group found, TestReport.Group solvedBack) {
        String name = "[" + sequence.trim() + "]";
        SearchNode match = tree.find(cube);
        found.check(match != null, name + " not found");
        //Only test the return path when a match exists.
        if (match != null) {
            solvedBack.check(cube.apply(match.pathToRoot()).equals(Cube.solved()), name + " not solved by pathToRoot()");
        }
        //Stop extending sequences when they reach the chosen limit.
        if (remaining == 0) {
            return;
        }
        //Try all 18 moves, including turns of the previous face.
        for (Move move : Move.values()) {
            checkScrambles(tree, cube.apply(move), remaining - 1, sequence + move + " ", found, solvedBack);
        }
    }
}
