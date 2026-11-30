//AI Assisted

//Cube.java holds the state of the Cube
//Has 6 faces, with 9 color stickers each 
//Total 54 stickers 

//class definition
public final class Cube {
    //final variables for the number of faces, stickers per face, and total stickers
    public static final int FACES = 6;
    public static final int STICKERS_PER_FACE = 9;
    public static final int STICKERS = FACES * STICKERS_PER_FACE;

    //define the array of stickers that holds a byte which maps to the color value,
    //see fromIndex() in Color.java for understanding
    //0-5
    private final byte[] stickers;
    
    //constructor
    //private so that only Cubes methods can create a Cube
    private Cube(byte[] stickers) {
        this.stickers = stickers;
    }

    //return a new solved cube
    public static Cube solved() {
        //create a new 54-byte array to store the stickers
        byte[] s = new byte[STICKERS];
        //loop through the six faces
        for (Face face : Face.values()) {
            //loop through the number of stickers per face 0-8 (9 total)
            for (int i = 0; i < STICKERS_PER_FACE; i++) {
                //assigns the byte value that matches the color for the face to each of the 9 stickers on the face 
                //.ordinal() is a java method that converts the face position we defined in the enum to its numerical value (0-5)
                //since UP is the first face defined in the enum it gets 0
                s[face.ordinal() * STICKERS_PER_FACE + i] = (byte) face.solvedColor().ordinal();
            }
        }
        return new Cube(s);
    }
    
    //return an index value in the 54-byte array for a specific face and row/col 
    //if i wanted the index of the center sticker on the FRONT face, use this
    public static int index(Face face, int row, int col) {
        return face.ordinal() * STICKERS_PER_FACE + row * 3 + col;
    }
    
    //gets the actual color value for the terminal representation of a specific sticker
    public Color getSticker(Face face, int row, int col) {
        return Color.fromIndex(stickers[index(face, row, col)]);
    }
}
