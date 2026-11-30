public class Main {
    public static void main(String[] args) {
        CubeRenderer renderer = new AsciiCubeRenderer(true);
        System.out.println(renderer.render(Cube.solved()));
    }
}
