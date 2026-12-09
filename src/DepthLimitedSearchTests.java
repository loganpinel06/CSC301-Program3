//Foundation AI Generated
//Personally, went through to understand and tweak

//Tests for DepthLimitedSearch. Run with: java -cp out DepthLimitedSearchTests
public class DepthLimitedSearchTests {
    public static void main(String[] args) {
        TestReport report = new TestReport("DepthLimitedSearch tests");
        CostFunction costFunction = new WrongStickerCost();

        //limitBFS is not used by DLS itself, so it stays 0 here.
        //DLS goes 2 moves down and the back tree holds 2 moves, so it can reach 4 moves.
        SearchConfig config = new SearchConfig(0, 2, 2);
        BackTree backTree = new BackTree(config, costFunction);
        DepthLimitedSearch dls = new DepthLimitedSearch(config, costFunction, backTree);

        //A solved cube needs no moves.
        report.section("Solved cube",
                "starting from a solved cube, DLS must return an empty move list");
        Move[] none = dls.solve(new SearchNode(Cube.solved()));
        report.check(none != null && none.length == 0, "solved cube returns 0 moves");

        //Every sequence of 1 or 2 moves must be solved.
        report.section("Every scramble of 1 or 2 moves",
                "all 18 + 324 scrambles are within reach, so DLS must solve every one");
        TestReport.Group solvedAll = report.group("DLS solves every 1-2 move scramble");
        for (Move first : Move.values()) {
            checkScramble(dls, solvedAll, first.toString(), 2);
            for (Move second : Move.values()) {
                checkScramble(dls, solvedAll, first + " " + second, 4);
            }
        }
        solvedAll.finish();

        //A few scrambles at the full reach of 4 moves.
        report.section("Scrambles of 4 moves",
                "limitDFS (2) + limitHash (2) = 4, so 4-move scrambles are exactly in reach");
        TestReport.Group fourMoves = report.group("DLS solves the 4-move scrambles");
        String[] fours = {"R U F' L2", "D2 B R' U", "F2 L' D B2", "U R2 F D'"};
        for (String scramble : fours) {
            checkScramble(dls, fourMoves, scramble, 4);
        }
        fourMoves.finish();

        //A scramble beyond the reach must return null.
        report.section("Out of reach",
                "with limitDFS 1 and limitHash 1 only 2 moves are reachable, so a 3-move scramble must give null");
        SearchConfig small = new SearchConfig(0, 1, 1);
        BackTree smallTree = new BackTree(small, costFunction);
        DepthLimitedSearch smallDls = new DepthLimitedSearch(small, costFunction, smallTree);
        Cube far = Cube.solved().apply(Move.parseSequence("R U F"));
        report.check(smallDls.solve(new SearchNode(far)) == null, "3-move scramble with reach 2 returns null");

        //Bottom-level-only checking (the paper's version) must still solve the cube.
        report.section("Check only at the bottom level",
                "the paper's version still has to return a valid solution, and never a shorter one than every-depth checking");
        DepthLimitedSearch bottomOnly = new DepthLimitedSearch(config, costFunction, backTree, false);
        Cube oneMove = Cube.solved().apply(Move.R);
        Move[] everyDepthSolution = dls.solve(new SearchNode(oneMove));
        Move[] bottomSolution = bottomOnly.solve(new SearchNode(oneMove));
        report.check(everyDepthSolution != null && everyDepthSolution.length == 1,
                "every-depth finds the 1-move solution for R");
        report.check(bottomSolution != null && oneMove.apply(bottomSolution).isSolved(),
                "bottom-only returns a solution that solves the cube");
        report.check(bottomSolution != null && everyDepthSolution != null
                        && bottomSolution.length >= everyDepthSolution.length,
                "bottom-only is never shorter than every-depth");

        report.finish();
    }

    //Scramble a solved cube, run DLS, and check the returned moves solve it within maxLength.
    private static void checkScramble(DepthLimitedSearch dls, TestReport.Group group, String scramble, int maxLength) {
        Cube cube = Cube.solved().apply(Move.parseSequence(scramble));
        Move[] solution = dls.solve(new SearchNode(cube));
        if (solution == null) {
            group.check(false, "[" + scramble + "] was not solved (returned null)");
            return;
        }
        group.check(cube.apply(solution).isSolved(), "[" + scramble + "] solution does not solve the cube");
        group.check(solution.length <= maxLength,
                "[" + scramble + "] solution has " + solution.length + " moves (max " + maxLength + ")");
    }
}
