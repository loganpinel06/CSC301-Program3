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
    }
}
