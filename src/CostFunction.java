//Logan

//CostFunction interface that holds the blueprint every cost function must at least follow
//This design decision is because the rubric says to experiment with different cost functions
//"whats a good cost function to use" so this interface design will help keep it modular and 
//allow us to easily try different approaches / experiments 

public interface CostFunction {
    //any cost function must return a cost
    //solved cubes have a cost of 0
    //
    //cost method takes a cube and returns an int
    int cost(Cube cube);
}
