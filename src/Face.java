//Foundation AI Generated
//Personally, went through to understand and tweak

//represent the six faces in a fixed (solved) order
//the Color faces are given orders like up, right, left, front

//enum for face orders and the colors that they match to
public enum Face {
    //order U,R,F,D,L,B is fixed: face.ordinal() picks this face's 9-slot slice of Cube's array (U=0–8, R=9–17, ...). Don't reorder once moves exist.
    U(Color.WHITE),   // Up
    R(Color.RED),     // Right
    F(Color.GREEN),   // Front
    D(Color.YELLOW),  // Down
    L(Color.ORANGE),  // Left
    B(Color.BLUE);    // Back
    
    //store the solvedColor meaning the color that the face should be when solved
    //this is because later the face will consist of numerous colors when scrambled
    private final Color solvedColor;
    
    //constructor
    Face(Color solvedColor) {
        this.solvedColor = solvedColor;
    }
    
    //getter
    public Color solvedColor() {
        return solvedColor;
    }
}
