//Foundation AI Generated
//Personally, went through to understand and tweak

//Tests for FrontBFS. Run with: java -cp out FrontBFSTests
public class FrontBFSTests {
    public static void main(String[] args) {
        TestReport report = new TestReport("FrontBFS tests");
        CostFunction costFunction = new WrongStickerCost();

        //an 8-move scramble that can't be solved within 4 moves,
        //so the search always reaches the limitBFS level and returns a frontier
        Cube farCube = Cube.solved().apply(Move.parseSequence("R U F D L B R U"));

        //1. frontier size: 1 node at limitBFS 0, then 18 * 15^(limitBFS - 1)
        report.section("Frontier size",
                       "with no solution, the frontier is 18 * 15^(limitBFS-1) nodes: "
                       + "18 moves from the root, then 15 per node after same-face pruning");
        int[] expectedSizes = {1, 18, 270, 4050, 60750};
        for (int limit = 0; limit < expectedSizes.length; limit++) {
            FrontBFS.Result result = bfs(limit, costFunction).search(farCube);
            int size = result.depthLimitNodes().size();
            report.check(result.solution() == null && size == expectedSizes[limit],
                         "limitBFS " + limit + ": no solution, frontier has " + size
                         + " nodes (expected " + expectedSizes[limit] + ")");
        }

        //2. every frontier node is exactly limitBFS moves deep,
        //   and its path really leads from the scrambled cube to its cube
        report.section("Frontier nodes (limitBFS = 3)",
                       "DLS starts from these, so each must be exactly limitBFS deep with a correct path");
        FrontBFS.Result frontier = bfs(3, costFunction).search(farCube);
        TestReport.Group atDepth = report.group("every frontier node is at depth 3");
        TestReport.Group pathsMatch = report.group("every frontier node's path leads from the scramble to its cube");
        for (SearchNode node : frontier.depthLimitNodes()) {
            String name = Move.format(node.path());
            atDepth.check(node.depth() == 3, name + " is at depth " + node.depth());
            pathsMatch.check(farCube.apply(node.path()).equals(node.cube()), name + " leads somewhere else");
        }
        atDepth.finish();
        pathsMatch.finish();

        //3. a scramble of at most limitBFS moves is solved, the solution really works,
        //   it is never longer than the scramble, and no frontier is returned
        report.section("Short scrambles (limitBFS = 4)",
                       "200 random scrambles of 1-4 moves must all be solved by BFS alone");
        FrontBFS search = bfs(4, costFunction);
        Scrambler scrambler = new Scrambler(42L);
        TestReport.Group solvedGroup = report.group("every scramble returns a solution");
        TestReport.Group works = report.group("every solution actually solves the cube");
        TestReport.Group shortEnough = report.group("no solution is longer than its scramble");
        TestReport.Group noFrontier = report.group("no frontier is returned once solved");
        for (int i = 0; i < 200; i++) {
            int length = 1 + i % 4;
            Move[] scramble = scrambler.scramble(length);
            Cube cube = Cube.solved().apply(scramble);
            FrontBFS.Result result = search.search(cube);
            Move[] solution = result.solution();
            String name = "scramble " + Move.format(scramble);
            solvedGroup.check(solution != null, name + " was not solved");
            if (solution == null) {
                continue;
            }
            works.check(cube.apply(solution).isSolved(), name + ": " + Move.format(solution) + " doesn't solve it");
            shortEnough.check(solution.length <= length, name + ": solution " + Move.format(solution) + " is too long");
            noFrontier.check(result.depthLimitNodes().isEmpty(), name + ": a frontier was returned");
        }
        solvedGroup.finish();
        works.finish();
        shortEnough.finish();
        noFrontier.finish();

        //4. an already-solved cube gives a 0-move solution, even with limitBFS 0
        report.section("Already-solved cube",
                       "a solved input must give an empty (0-move) solution at any limit");
        for (int limit = 0; limit <= 2; limit++) {
            Move[] solution = bfs(limit, costFunction).search(Cube.solved()).solution();
            report.check(solution != null && solution.length == 0, "limitBFS " + limit + ": 0-move solution");
        }

        report.finish();
    }

    //a FrontBFS that only uses limitBFS (the other limits don't matter here)
    private static FrontBFS bfs(int limitBFS, CostFunction costFunction) {
        return new FrontBFS(new SearchConfig(limitBFS, 0, 0), costFunction);
    }
}
