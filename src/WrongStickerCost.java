//Logan

//Wrong Sticker Cost handles determining how many stickers on a face are not correct
//and returns the cost associated with the cube representation
//this is as defined in the research paper where it talks about having a HashMap where keys 
//are costs of the misplaced facelets "stickers" in the cube structure.

public class WrongStickerCost implements CostFunction {
    //override the cost method
    @Override
    public int cost(Cube cube) {
        //define the counter
        int counter = 0;

        //loop through each face
        for (Face f : Face.values()) {
            //find where the face starts in the array (face number * stickers per face (9))
            int start = f.ordinal() * Cube.STICKERS_PER_FACE;
            //get the center color to know which color the face is supposed to be
            int centerColor = cube.colorAt(start + 4);
            //loop through each sticker on the face
            for (int position = 0; position < Cube.STICKERS_PER_FACE; position++) {
                //determine if the sticker is different than the center color
                if (position != 4 && cube.colorAt(start + position) != centerColor) {
                    //increment cost counter
                    counter++;
                }
            }
        }
        
        return counter;
    }
}
