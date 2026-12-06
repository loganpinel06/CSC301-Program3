//Logan & Sofija

//AI Assisted

public class Main {
    private static final int DEMO_SCRAMBLE_LENGTH = 7;

    //Run with no arguments for a random scramble, or pass your own:
    //java -cp out Main "R U2 F'"
    public static void main(String[] args) {
        CubeRenderer renderer = new AsciiCubeRenderer(true);

        Move[] scramble;
        if (args.length > 0) {
            //String.join glues the arguments back together, so quotes are optional
            scramble = Move.parseSequence(String.join(" ", args));
        } else {
            scramble = new Scrambler().scramble(DEMO_SCRAMBLE_LENGTH);
        }

        Cube cube = Cube.solved().apply(scramble);
        System.out.println("Scramble: " + Move.format(scramble));
        System.out.println(renderer.render(cube));

        //reach = 2 + 2 + 3 = 7 moves
        SearchConfig config = new SearchConfig(2, 2, 3);
        Solver solver = new Solver(config, new WrongStickerCost());

        long start = System.nanoTime();
        Move[] solution = solver.solve(cube);
        long millis = (System.nanoTime() - start) / 1_000_000;

        if (solution == null) {
            System.out.println("No solution within " + config + " (" + millis + " ms)");
        } else {
            System.out.println("Solution (" + solution.length + " moves): " + Move.format(solution));
            System.out.println("Solves the cube: " + cube.apply(solution).isSolved() + " (" + millis + " ms)");
        }
    }
}
