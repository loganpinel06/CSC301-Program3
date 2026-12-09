//Foundation AI Generated
//Personally, went through to understand and tweak

//tests for cost function (WrongStickerCost). Run with: java -cp out CostTests
public class CostTests {
    public static void main(String[] args) {
        TestReport report = new TestReport("Cost tests (WrongStickerCost)");
        CostFunction costFunction = new WrongStickerCost();
        Cube solved = Cube.solved();

        //check for a solved cube (ie: cost = 0)
        report.section("Solved cube",
                       "a solved cube has no misplaced stickers, so its cost must be 0");
        report.check(costFunction.cost(solved) == 0, "solved cube costs 0");

        //each move misplaces 12 stickers
        report.section("One move from solved",
                       "any single move moves 12 side stickers onto other faces, so the cost must be exactly 12");
        TestReport.Group oneMove = report.group("every single move from solved costs 12");
        for (Move move : Move.values()) {
            int cost = costFunction.cost(solved.apply(move));
            oneMove.check(cost == 12, move + " costs " + cost + " (expected 12)");
        }
        oneMove.finish();

        //check a scrambled cube
        report.section("A scrambled cube",
                       "only the 48 non-center stickers can be misplaced, so a scramble costs between 1 and 48");
        Move[] scramble = new Scrambler(42L).scramble(20);
        int scrambleCost = costFunction.cost(solved.apply(scramble));
        report.check(scrambleCost >= 1 && scrambleCost <= 48,
                     "20-move scramble costs " + scrambleCost + " (expected 1 to 48)");

        //two cubes in the same state are equal
        report.section("Equal cubes",
                       "the cost depends only on the cube's state, not on how it was reached");
        Cube first = solved.apply(Move.R, Move.U);
        Cube second = solved.apply(Move.R).apply(Move.U);
        report.check(first.equals(second), "both ways of applying R U give equal cubes");
        report.check(costFunction.cost(first) == costFunction.cost(second), "equal cubes have the same cost");

        report.finish();
    }
}
