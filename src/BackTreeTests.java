//AI Assisted

//Test BackTree using the same failure-counter style as MoveTests.
public class BackTreeTests {
    //Track the number of failed checks.
    private static int failures = 0;

    //Run with java -cp out BackTreeTests after compiling.
    public static void main(String[] args) {
        //Use the cost function that counts misplaced stickers.
        CostFunction costFunction = new WrongStickerCost();

        //Build a tree containing only the solved root.
        BackTree rootOnly = new BackTree(new SearchConfig(0, 0, 0), costFunction);

        //Check that the solved cube is present at depth 0.
        checkRoot(rootOnly);

        //Check that the root is stored exactly once.
        check(rootOnly.countAtCost(0) == 1, "Depth-0 tree stores one solved node");

        //Check that depth 0 excludes a cube one move away.
        check(rootOnly.find(Cube.solved().apply(Move.R)) == null,
              "Depth-0 tree excludes R");

        //Build through depth 3 for Table 1 and exhaustive scramble checks.
        BackTree depthThree = new BackTree(new SearchConfig(0, 0, 3), costFunction);

        //Confirm that lookup still returns the root in a larger tree.
        checkRoot(depthThree);

        //List Table 1 counts for costs 0 through 48 at depth 3.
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

        //Compare every cost bucket and the total against Table 1.
        checkCounts(depthThree, expectedThree, 4339, 3);

        //Check every move sequence of lengths 0 through limitHash.
        checkScrambles(depthThree, Cube.solved(), 3, "");

        //Build through depth 4 to check the next Table 1 column.
        BackTree depthFour = new BackTree(new SearchConfig(0, 0, 4), costFunction);

        //Check that repeated solved states do not hide the original root.
        checkRoot(depthFour);

        //List Table 1 counts for costs 0 through 48 at depth 4.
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

        //Compare every cost bucket and the total against Table 1.
        checkCounts(depthFour, expectedFour, 65089, 4);

        //Print the final result using the same style as your other tests.
        System.out.println(failures == 0 ? "All back-tree tests passed." : failures + " test(s) FAILED.");
    }

    //Check that the solved cube is found as the original depth-0 root.
    private static void checkRoot(BackTree tree) {
        //Look up the solved cube.
        SearchNode root = tree.find(Cube.solved());

        //Report a missing root.
        check(root != null, "Solved cube is found");

        //Avoid calling methods on a missing node.
        if (root == null) {
            //End this helper after reporting the failure.
            return;
        }

        //The first matching solved node should be at depth 0.
        check(root.depth() == 0, "Solved cube is found at depth 0");

        //A root has no parent.
        check(root.parent() == null, "Solved root has no parent");

        //Returning from the root requires no moves.
        check(root.pathToRoot().length == 0, "Solved root has an empty return path");
    }

    //Compare stored node counts with one column of Table 1.
    private static void checkCounts(BackTree tree, int[] expected, int expectedTotal, int depth) {
        //Start the total stored-node count at zero.
        int total = 0;

        //Visit every possible sticker cost from 0 through 48.
        for (int cost = 0; cost < expected.length; cost++) {
            //Read the actual number of stored nodes for this cost.
            int actual = tree.countAtCost(cost);

            //Check this bucket against the paper.
            check(actual == expected[cost],
                  "Depth " + depth + ", cost " + cost
                  + ": expected " + expected[cost] + ", got " + actual);

            //Include this bucket in the total.
            total += actual;
        }

        //Check the cumulative number of nodes through this depth.
        check(total == expectedTotal, "Depth " + depth + " total is " + expectedTotal);
    }

    //Test the current cube, then recursively generate longer scrambles.
    private static void checkScrambles(BackTree tree, Cube cube, int remaining, String sequence) {
        //Look up the cube produced by the current sequence.
        SearchNode match = tree.find(cube);

        //Check that the back tree contains this cube.
        check(match != null, "Found scramble [" + sequence.trim() + "]");

        //Only test the return path when a match exists.
        if (match != null) {
            //Apply the matching node's return path to the scrambled cube.
            Cube result = cube.apply(match.pathToRoot());

            //Check that the return path reaches the solved state.
            check(result.equals(Cube.solved()), "Solved scramble [" + sequence.trim() + "]");
        }

        //Stop extending sequences when they reach the chosen limit.
        if (remaining == 0) {
            //Return to the previous recursive call.
            return;
        }

        //Try all 18 moves, including turns of the previous face.
        for (Move move : Move.values()) {
            //Extend the scramble by one move and reduce the remaining depth.
            checkScrambles(tree, cube.apply(move), remaining - 1, sequence + move + " ");
        }
    }

    //Record failures using the same helper pattern as MoveTests.
    private static void check(boolean ok, String name) {
        //Print information only when a check fails.
        if (!ok) {
            //Increase the total failure count.
            failures++;

            //Identify the failed check.
            System.out.println("FAIL: " + name);
        }
    }
}
