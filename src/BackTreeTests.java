//AI Generated

//Tests for BackTree. Run with: java -cp out BackTreeTests
//
//The back tree removes duplicate states (each cube is stored once, at the shallowest depth
//BFS reaches it). So the stored counts are checked against two independent sources:
//  1. The number of distinct positions at each distance from solved, published at cube20.org
//     (half-turn metric): 1, 18, 243, 3240, 43239, 574908 for distances 0-5.
//     A duplicate-free back tree to depth d must store exactly the running total of these.
//  2. The paper's Table 1, which counted duplicates. Removing duplicates can only shrink a
//     cost bucket, never grow it or empty it, so every bucket must be <= the paper's count.
public class BackTreeTests {
    //cube20.org: positions at exactly 0, 1, 2, 3, 4, 5 moves from solved
    private static final long[] POSITIONS_AT_DISTANCE = {1, 18, 243, 3240, 43239, 574908};

    //paper's Table 1 (with duplicates), costs 0 through 48, level 3
    private static final int[] TABLE1_LEVEL3 = {
        1, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 72, 0, 24, 0, 144, 0, 48, 0,
        24, 0, 192, 96, 546, 48, 168, 48, 528, 96,
        576, 672, 1056, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0
    };

    //paper's Table 1 (with duplicates), costs 0 through 48, level 4
    private static final int[] TABLE1_LEVEL4 = {
        55, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 336, 0, 72, 96, 264, 0, 144, 384,
        984, 480, 1920, 1152, 1746, 1968, 1656, 1776, 2784, 2304,
        4176, 2592, 9144, 5184, 5424, 3456, 5424, 5472, 3456, 864,
        1776, 0, 0, 0, 0, 0, 0, 0, 0
    };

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

        //Depth 3: distinct counts, bucket bounds, and every short sequence.
        report.section("Depth-3 tree: no duplicates",
                       "it must store exactly the 3,502 distinct cubes within 3 moves of solved (cube20.org), "
                       + "and no cost bucket may exceed the paper's Table 1, which counted duplicates");
        BackTree depthThree = new BackTree(new SearchConfig(0, 0, 3), costFunction);
        checkRoot(report, depthThree);
        checkDistinct(report, depthThree, 3, TABLE1_LEVEL3);

        report.section("Every sequence of up to 3 moves (depth-3 tree)",
                       "all 6,175 sequences of 0-3 moves (any of the 18 moves each time) must be found, "
                       + "pathToRoot() must solve them, and the stored copy must be the shallowest one");
        TestReport.Group found = report.group("every sequence is found in the tree");
        TestReport.Group solvedBack = report.group("pathToRoot() solves every found sequence");
        TestReport.Group shallowest = report.group("the stored node is never deeper than the sequence that reached it");
        checkScrambles(depthThree, Cube.solved(), 0, 3, "", found, solvedBack, shallowest);
        found.finish();
        solvedBack.finish();
        shallowest.finish();

        //Depth 4: the same checks one level deeper.
        report.section("Depth-4 tree: no duplicates",
                       "it must store exactly the 46,741 distinct cubes within 4 moves of solved; the paper "
                       + "stored 55 copies of the solved cube at this depth, we must store one");
        BackTree depthFour = new BackTree(new SearchConfig(0, 0, 4), costFunction);
        checkRoot(report, depthFour);
        checkDistinct(report, depthFour, 4, TABLE1_LEVEL4);

        //Depth 5: the paper's own limitHash. Table 1's level-5 column is not repeated here.
        report.section("Depth-5 tree: no duplicates",
                       "the paper's limitHash = 5 must store exactly the 621,649 distinct cubes within 5 moves "
                       + "(the paper's tree with duplicates had 976,339 nodes)");
        BackTree depthFive = new BackTree(new SearchConfig(0, 0, 5), costFunction);
        checkRoot(report, depthFive);
        report.check(depthFive.countAtCost(0) == 1, "the solved cube is stored once (the paper's tree had 163 copies)");
        long fiveTotal = totalStored(depthFive);
        long fiveExpected = distinctWithin(5);
        report.check(fiveTotal == fiveExpected, "total stored cubes: " + fiveTotal + " (cube20.org: " + fiveExpected + ")");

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

    //Check one tree against both sources: the published distinct totals and the paper's buckets.
    private static void checkDistinct(TestReport report, BackTree tree, int depth, int[] table1) {
        report.check(tree.countAtCost(0) == 1, "the solved cube is stored once (the paper's table has " + table1[0] + ")");

        TestReport.Group buckets = report.group("every cost bucket is non-empty exactly where Table 1 is, "
                                                + "and never larger than Table 1 (depth " + depth + ")");
        for (int cost = 0; cost < table1.length; cost++) {
            int actual = tree.countAtCost(cost);
            boolean sameEmptiness = (actual == 0) == (table1[cost] == 0);
            buckets.check(sameEmptiness && actual <= table1[cost],
                          "cost " + cost + ": stored " + actual + ", Table 1 has " + table1[cost]);
        }
        buckets.finish();

        long total = totalStored(tree);
        long expected = distinctWithin(depth);
        report.check(total == expected, "total stored cubes: " + total + " (cube20.org: " + expected + ")");
    }

    //Test the current cube, then recursively generate longer sequences.
    private static void checkScrambles(BackTree tree, Cube cube, int length, int maxLength, String sequence,
                                       TestReport.Group found, TestReport.Group solvedBack,
                                       TestReport.Group shallowest) {
        String name = "[" + sequence.trim() + "]";
        SearchNode match = tree.find(cube);
        found.check(match != null, name + " not found");
        //Only test the return path when a match exists.
        if (match != null) {
            solvedBack.check(cube.apply(match.pathToRoot()).equals(Cube.solved()), name + " not solved by pathToRoot()");
            //BFS reaches every cube at its shallowest depth first, and only the first copy is kept
            shallowest.check(match.depth() <= length,
                             name + " is stored at depth " + match.depth() + ", deeper than its " + length + " moves");
        }
        //Stop extending sequences when they reach the chosen limit.
        if (length == maxLength) {
            return;
        }
        //Try all 18 moves, including turns of the previous face.
        for (Move move : Move.values()) {
            checkScrambles(tree, cube.apply(move), length + 1, maxLength, sequence + move + " ",
                           found, solvedBack, shallowest);
        }
    }

    //total cubes stored across all cost buckets (costs run from 0 to 48)
    private static long totalStored(BackTree tree) {
        long total = 0;
        for (int cost = 0; cost <= 48; cost++) {
            total += tree.countAtCost(cost);
        }
        return total;
    }

    //distinct positions within `depth` moves of solved: the running total of POSITIONS_AT_DISTANCE
    private static long distinctWithin(int depth) {
        long total = 0;
        for (int d = 0; d <= depth; d++) {
            total += POSITIONS_AT_DISTANCE[d];
        }
        return total;
    }
}
