//tests for cost function (WrongStickerCost)
//AI recommended I make something similar to MoveTests.java which I had it generate for testing the Cost functions

public class CostTests {
    private static int failures = 0;

    public static void main(String[] args) {
        CostFunction costFunction = new WrongStickerCost();
        Cube solved = Cube.solved();

        //check for a solved cube (ie: cost = 0)
        //use same logic as AI Assisted MoveTests.java
        check(costFunction.cost(solved) == 0, "Solved cube costs 0");
        
        //each move misplaces 12 stickers
        for (Move move : Move.values()) {
            int cost = costFunction.cost(solved.apply(move));
            check(cost == 12, move + " costs " + cost + " (expected 12)");
        }
        
        //check a scrambled cube
        Move[] scramble = new Scrambler(42L).scramble(20);
        int scrambleCost = costFunction.cost(solved.apply(scramble));
        check(scrambleCost >= 1 && scrambleCost <= 48, "Scramble costs " + scrambleCost + " (expected 1 to 48)");
        
        //two cubes in the same state are equal
        Cube first = solved.apply(Move.R, Move.U);
        Cube second = solved.apply(Move.R).apply(Move.U);
        check(first.equals(second), "Both applications of R U give equal cubes");
        check(costFunction.cost(first) == costFunction.cost(second), "Equal cubes have the same cost");

        System.out.println(failures == 0 ? "All cost tests passed." : failures + " test(s) FAILED.");
    }

    //same helper as MoveTests
    private static void check(boolean ok, String name) {
        if (!ok) {
            failures++;
            System.out.println("FAIL: " + name);
        }
    }
}
