//Foundation AI Generated
//Personally, went through to understand and tweak

/**
 * Prints the cube as an unfolded "vertical cross" net, like rubasciicube:
 *
 *          U
 *      L   F   R
 *          D
 *          B   (shown upside down, see below)
 *
 * Why B is upside down: in this layout B sits under D, so B's bottom row
 * is the one touching D. Flipping it 180 degrees makes the net fold back
 * into a real cube.
 */

//define the class that implements the CubeRenderer Interface
public class AsciiCubeRenderer implements CubeRenderer {
    //ansi value for the terminal to go back to default color so that colors dont keep appearing
    private static final String RESET = "\u001B[0m";
    //Rubiks cube cell is 3 stickers wide
    private static final int CELL_WIDTH = 3;
    //width of one face row: "|" + 3 cells of (CELL_WIDTH + "|")
    private static final String INDENT = " ".repeat(1 + 3 * (CELL_WIDTH + 1));
    private static final String DIVIDER = INDENT + " ---".repeat(3);
    
    //variable to help determine which blocks in the terminal need to be color or regular
    private final boolean useColor;

    /**
     * @param useColor true for colored blocks (needs an ANSI-capable terminal),
     *                 false for letters like W, G, R (works everywhere)
     */
    //constructor
    public AsciiCubeRenderer(boolean useColor) {
        this.useColor = useColor;
    }
    
    //override the render method
    @Override
    public String render(Cube cube) {
        //StringBuilder is a built in java method that creates a mutable String that does not 
        //create a new object in memory everytime it is mutated, this is good for efficiency in this program
        StringBuilder sb = new StringBuilder();
        
        //start with the UP face and append to the string
        appendFace(sb, cube, Face.U, false);
        sb.append(DIVIDER).append('\n');

        //middle band: L, F, R side by side, one row at a time.
        for (int row = 0; row < 3; row++) {
            appendRow(sb, cube, Face.L, row, false);
            appendRow(sb, cube, Face.F, row, false);
            appendRow(sb, cube, Face.R, row, false);
            sb.append('\n');
        }
        
        //print the divider and then the DOWN and BACK faces
        sb.append(DIVIDER).append('\n');
        appendFace(sb, cube, Face.D, false);
        sb.append(DIVIDER).append('\n');
        appendFace(sb, cube, Face.B, true);

        return sb.toString();
    }

    //appends a whole face on its own lines, indented to line up with F
    private void appendFace(StringBuilder sb, Cube cube, Face face, boolean upsideDown) {
        //loop for the 3x3
        for (int row = 0; row < 3; row++) {
            //append the formatted face to the string
            sb.append(INDENT);
            appendRow(sb, cube, face, row, upsideDown);
            sb.append('\n');
        }
    }

    //appends one row of 3 stickers, e.g. "| W | W | W |" (no newline)
    private void appendRow(StringBuilder sb, Cube cube, Face face, int row, boolean upsideDown) {
        sb.append('|');
        for (int col = 0; col < 3; col++) {
            //upside down = rotated 180 degrees: read rows and columns backwards.
            int r = upsideDown ? 2 - row : row;
            int c = upsideDown ? 2 - col : col;
            sb.append(cell(cube.getSticker(face, r, c))).append('|');
        }
    }
    
    //formats the cell in the terminal
    private String cell(Color color) {
        if (useColor) {
            return color.ansiBackground() + " ".repeat(CELL_WIDTH) + RESET;
        }
        return " " + color.letter() + " ";
    }
}
