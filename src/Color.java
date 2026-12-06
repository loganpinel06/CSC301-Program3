//Foundation AI Generated
//Personally, went through to understand and tweak

//the six Rubiks Cube colors.

//define an enum for the Rubiks Cube colors
//enum so that we have set variables for the color names (ie: Color.RED)
public enum Color {
    WHITE ('W', "\u001B[47m"),
    YELLOW('Y', "\u001B[103m"),
    GREEN ('G', "\u001B[42m"),
    BLUE  ('B', "\u001B[44m"),
    RED   ('R', "\u001B[41m"),
    ORANGE('O', "\u001B[48;5;208m");
    
    //store the color values in an array
    private static final Color[] VALUES = values();

    //define variables constructor uses for each color
    private final char letter;
    private final String ansiBackground;

    //sets the letter and ansi formatting for terminal output of colors
    Color(char letter, String ansiBackground) {
        this.letter = letter;
        this.ansiBackground = ansiBackground;
    }
    
    //getters
    public char letter() {
        return letter;
    }

    public String ansiBackground() {
        return ansiBackground;
    }
    
    //for Cube.java
    //Cube has to store 54 colors for each cube so storing the ansi value is costly
    //Cube just stores a single byte 0-5 to represent the color and then calls this method to get the color value
    public static Color fromIndex(int index) {
        return VALUES[index];
    }
}
