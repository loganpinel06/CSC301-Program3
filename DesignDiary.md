# Design Diary

### How to run in terminal

javac -d out src/*.java
java -cp out Main

### Development order (AI Suggestions)

| Phase                         | What to build                                                                                                                         | Who writes it                                | You're done when                                                                                           |
| ----------------------------- | ------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| 0. Setup                      | Folder layout, how you'll build it (plain `javac` is fine), git, a `diary.md`, a folder for AI chat logs, who in your group does what | —                                            | It compiles and runs "hello"                                                                               |
| 1. Cube state and visualizer  | `Color`, `Cube` storing the solved state, `AsciiRenderer`                                                                             | AI may help                                  | The solved cube prints correctly                                                                           |
| 2. Moves                      | `Move` enum, the 6 clockwise permutations, the 180° and counter-clockwise moves derived from them                                     | AI may help                                  | Tests pass: any move ×4 = solved; a move then its inverse = solved; (R U R' U') ×6 = solved                |
| 3. Scramble and demo skeleton | Turn notation like `"R U2 F'"` into moves; a scrambler that never turns the same face twice in a row; `Main` prints a scrambled cube  | AI may help                                  | You can scramble a cube and watch it change                                                                |
| 4. Search foundations         | `CostFunction`, `MisplacedFaceletCost`, `SearchNode`, rebuilding the path from a node                                                 | **You**                                      | Solved cube costs 0; a node at depth 3 rebuilds its 3 moves                                                |
| 5. Front BFS                  | Search to `limitBFS`, checking for cost 0                                                                                             | **You**                                      | It solves any scramble of ≤ `limitBFS` moves                                                               |
| 6. Back tree                  | BFS from the solved cube into the HashMap; matching on cost first, then the full state                                                | **You**                                      | Your table of how many states have each cost looks roughly like the paper's Table 1                        |
| 7. DLS and matching           | DLS from each front-tree edge node, looking each node up in the back tree; join the paths and invert the back-tree half               | **You**                                      | It solves scrambles up to the combined limit, and applying the printed solution really does solve the cube |
| 8. Benchmark and experiments  | Benchmark mode; try different limits, pruning on or off, and different representations or cost functions                              | Benchmark: AI may help. Experiments: **you** | The diary has tables of results                                                                            |
| 9. Cleanup and video          | Javadoc, README run instructions, record the video                                                                                    | —                                            | Ready to submit                                                                                            |

# Overall Design Decisions

This section describes the overall structure of our code and the design decisions we made prior to experiments and testing.
The next section "Experiments & Updates" documents any experiments we tested and updates we made to make the code better.

### Terminology

Front Tree means starting from a scrambled cube
Back Tree means starting from a solved cube

### Cube Representation

- Cube is represented in a 54 byte array which represents each "sticker" on the cube and holds a value 0-5 for the color as ordered by the enum in Color.java
  - A single face is represented by 9 consecutive entries following the face order described below
  - This decision to store the color as a 0-5 is so that each sticker uses 1 single byte and the display information can stay shared in Color.java to save memory space.
  - In Color.java there is a function to get the actual value when needed to print in the terminal
- Stickers were chosen so we could easily implement the papers suggested misplaced-sticker cost function
- Faces are stored in U (up) R (right) F (front) D (down) L (left) B (back) and is visualized in the terminal just like the image linked in the README.md
  - Each face is stored row by row so we can calculate the position of a sticker using its face, row, and column.
  - Keeping this order fixed means the move functions, cost function, and renderer all use the same positions when reading the array.
- Center stickers stay in place during face turns so they provide a fixed color reference for each face.
- Cubes are immutable, this was decided so that a move in one search branch cannot change a cube state already stored in another node.
  - The apply() method which applies moves to a cube returns a new cube object
  - The trade-off is creating a new cube and array for every move.
- For the graph representation a single cube state is stored in a node and an edge represents the move to the connected nodes cube state.
  - Nodes are only generated when searches reach them, this is because a full graph has 43 quintillion states as stated by the paper

### Moves

- Moves allowed: clockwise, counterclockwise, and half turns (R, R', R2) this gives 18 possible moves (3 moves * 6 faces)
- We defined the clockwise moves first and used those to generate the half turns and counterclockwise turns so there was less repeated move logic to write and test.
- Moves are defined by precomputed permutations of the 54 byte array that stores the cube state.
  - This means that the permutation of a move like R tells each position in the new array which poition in the old array to copy its sticker from.
  - This has nothing to do with the actual colors just where a specific sticker on a face ends up after performing a single move
  - The apply() method copies the current sticker colors into a new array using the permutation.
  - Precomputing the permutations means the search can reuse the same position mapping every time a move is applied.
- Defined Inverse for each move, this decision was made so that the path from solved -> matching cube in the back tree could be reversed and inverted to get matching cube -> solved.

### Visualizer

- We defined a CubeRenderer interface so that the way the cube is displayed can be changed without changing the solver
- AsciiCubeRenderer implements the interface and prints the cube as an unfolded layout in the terminal just like the example linked in the starting repo.
- Renderer supports the color blocks with ANSI values.
- The B face is drawn upside down because it sits below D (down) in this layout.

### Scrambler

- The scrambler generates random move sequences and skips consecutive turns of the same face because those turns could be combined or canceled.
- We included a constructor that takes a seed so experiments can use repeatable scrambles.
  - Starting with the same seed produces the same move sequences
  - This allows us to compare different search settings using the same scrambles so the comparison is more consistent.
- The scramble length is the number of moves applied, the cube may have a shorter solution because some moves can cancel or combine or it may have a longer solution since the algorithms might not find the optimal one.

### Cost Function

- For cost functions we defined an interface for each to follow to make the code modular and easily extendable
- One class would have been simpler but this allows someone to easily go in and create a new cost function and use it in the code
- The CostFunction.java interface defines what a cost function must have which is simply a cost() function that takes in a cube and returns an int
- We defined the WrongStickerCost.java class which implements our interface and the exact cost function from the paper.
- Our WrongStickerCost function works by checking the center sticker and determining if the other 8 stickers on the face match or do not match the center color and update the counter accordingly for each face.
  - Center is found by getting to where the face starts in the 54 byte array representation of the cube and adding 4 to that value.
  - The function then loops through the 9 stickers on the face and updates the counter for every sticker that doesnt match the color of the center.
  - Then moves onto the next face until all faces have been checked.
  - Since the center is left out, the max cost is 48.
  - Using the center sticker gives us the correct color for each face since centers stay in place during moves.
- A Cost of 0 represents a solved cube just like defined in the paper.
- Different cube states can have the same cost so the cost is used to group cubes for matching and we still compare the full cube states to confirm a match with .equals().

### SearchNode

- The SearchNode represents the node that stores a cube state in our graph
- SearchNodes hold the cube state, the parent SearchNode, the move that turned the parent into the current cube state, and the cubes depth level
  - Storing the parent and move lets us rebuild the solution without storing a seperate copy of the entire move sequence in every node.
  - Storing the depth makes it easy for the algorithms to check when they have reached ther limit.
- Also defined two methods path and pathToRoot which return the moves between the root and the current SearchNode in either direction.
- path() starts from the root and finds all the moves to get to the current SearchNodes cube state
- pathToRoot() starts from the current search node and returns an array of the moves which are inverses to get to the root cubes state. (this is for the BackTree which goes from solved to current)

### SearchConfig

- We decided to define a simple class called SearchConfig which stores the values for the limits defined by the paper
- (limitBFS, limitDFS, limitHash)
- This was designed so that the code stays modular and easy to follow and also allows for any extension if there were to be other algorithms or limits defined at a later date.
- Additionally this makes it very easy to define all the limits in one line in the Main program.
- Keeping the limits together makes it easier to change settings between experiments and keep track of which settings produced each result.

### Search class

- The search abstract class was recommended to us by AI as we were asking it questions and we really liked the design decision.
- This abstract class defines the blueprint for all Search methods (BFS, DLS, and BackTreeBFS), it defines the things that each search algorithm needs regardless of implementation.
- First the class initializes the cost function passed into the algorithm since we made cost functions modular.
- Second the class has a children() method that is used by all search algorithms to determine the children of a SearchNode that they need to search through.
  - This works by taking in the SearchNode passed to the function and looping through all defined moves and applying them to the cube and returning a list of the new nodes.
  - Putting children() in one shared class prevents us from repeating the move generation and same-face checks in all three algorithms.
  - One design decision was to skip consecutive moves on the same face because they can be replaced by one move (ex: R R = R2)
  - This brings the total children down to 15 instead of 18 after the root and avoids unnecessary branches while preserving the ability to find a shortest solution.
- Any updated to child generation can be made in one place and used by all searches.

### Front BFS

- FrontBFS extends the Search abstract class
- It is designed to take in the SearchConfig and CostFunction when constructed and use the abstract class method to initialize the cost function and assign limitBFS to the object from the search config.
- The core search algorithm is just a simple BFS implementation using a Queue data structure.
  - We used BFS first because the queue processes every node at one depth before moving deeper, so the first solved cube found has the shortest solution within limitBFS.
- The algorithm searches nodes for a cube state that has a cost of 0 meaning a solved cube and returns if found
- If the depth limit (limitBFS) is reached we defined a list of search nodes called depthLimitNodes which stores all the SearchNodes at the limitBFS depth and is passed to the DLS algorithm
  - Passing these nodes to DLS lets it continue where BFS stopped while keeping the parent links needed to rebuild the full solution.
- Additionally, we designed the algorithm to return a Result object that we defined ourselves which stores a list of moves to the solution (solved cube) or null if there was no solution found and the depthLimitNodes to pass onto DLS
- Result(solution moves, depthLimitNodes)
- Returning a Result object keeps the solution and the nodes needed for DLS together as the output of one search.

### Back Tree (BFS)

- Extends the Search abstract class
- takes in the limitHash value and the cost function passed in
- The BackTree object holds a HashMap with a list of SearchNodes mapped to keys (cost values) as defined by the paper.
- This represents cube configurations (SearchNodes) that are rechable from the solved cube state with a depth of limitHash.
- Building from the solved cube gives us known paths back to solved that the front search can connect to.
- We store every level from 0 through limitHash so matches can be found with cubes at any of those depths.
- The main algorithm is in the build function which uses BFS (same approach as FrontBFS) to build the HashMap.
- While within the bounds of the limitHash depth the algorithm calculates the cost of each SearchNode and adds the node to the appropriate list keyed by the cost.
- The find() method takes in a cube state and determines if it is present in the BackTree HashMap and returns the cube node if that is true.
- Grouping nodes by cost means find() only compares cubes in the matching cost list.
- We kept repeated states so we could compare our node counts with Table 1 in the paper.

### Depth Limited Search (DLS)

- Extends the Search abstract class
- Takes in limitDFS, a cost function (required by Search abstract class), and a BackTree
  - Cost function is used indirectly from the BackTree.
- Also designed to have a boolean flag called checkEveryDepth which will determine if DLS checks the BackTree at every depth or just the bottom Node
  - This was decided to allow the algorithm to potentially find solutions earlier with the trade-off of additional BackTree lookups, since the paper just has DLS look at the bottom node.
- The core DLS algorithm follows a traditional recursive DFS approach up to limitDFS.
  - The algorithm searches with DFS for a SearchNode that has a match in the BackTree
  - If a match is found the solution is returned by combining the path from scrambled -> current node and current node -> solved from the BackTree
  - We switched to DLS to search deeper without keeping every deeper level in a BFS queue.
  - Recursion lets each call explore its children and then return to the previous node when the branch reaches the limit.
  - limitDFS counts additional moves from each depthLimitNode so it is clear how far DLS searches after BFS.

### Solver and Main

- The Solver class takes in the SearchConfig and a CostFunction and creates the BFS, BackTree, and DLS objects.
  - The Solver builds the BackTree once and reuses it because the states reachable from solved stay the same for every scramble.
- The Solver also defines the solve methods which perform the BFS and DLS algorithms appropriately and retuns the solution which is a list of Moves
- Main.java handles scrambling the cube, defining the SearchConfigs (limits) and initializing the solver.
- Main also initializes the renderer which outputs the cube to the terminal and any print statements.
- Keeping the search coordination in Solver lets Main focus on input, output, and running the program.

### Testing

- We had AI generate test files for every major CORE coding piece we had to complete.
  - This was to primarily check our work and ensure that our implementations worked correctly
- MoveTests checks that moves and their inverses work correctly
- CostTests check that solved cubes = 0 and single moves have cost 12 and equal cubes have equal costs
- SearchNodeTests check parent links, depth, path() and pathToRoot()
- FrontBFSTests checks the depthLimitNodes and verifies that returned solutions solve the scrambled cubes.
- BackTreeTests compares node counts with Table 1 in the paper and checks that every sequence of up to 3 moves is found and solves.
- DepthLimitedSearchTests checks matching with BackTree, depth limits, and both checkEveryDepth settings
- TestReport gives all the test files the same output format and groups repeated checks so thousands of results are easier to read.

# Experiments & Updates

### Baseline Benchmark

- limitBFS = 2, limitDFS = 2, limitHash = 3, Scramble = 7 moves, Benchmark runs 1000 scrambles of 7 moves. Seed = 2026 (default).
- BackTree build time ~8ms
- Solved 1000/1000 cubes
- Solve Time: average 6.2ms, median 5.61ms max 23.56ms, total time taken 6.26s
- Solution Length: average 6.92 moves, 0 longer than 7-move scramble

### More Benchmarking

Note: each benchmark used the same default seed (2026) for testing so that it remained fair

| #        | limitBFS | limitDFS | limitHash | Reach | Scramble length | Cubes | Avg solve time | BackTree build | Solved    |
| -------- | -------- | -------- | --------- | ----- | --------------- | ----- | -------------- | -------------- | --------- |
| Baseline | 2        | 2        | 3         | 7     | 7               | 1000  | 6.20 ms        | ~8.0 ms        | 1000/1000 |
| 1        | 3        | 1        | 3         | 7     | 7               | 1000  | 6.78 ms        | ~8.2 ms        | 1000/1000 |
| 2        | 1        | 3        | 3         | 7     | 7               | 1000  | 6.21 ms        | ~8.6 ms        | 1000/1000 |
| 3        | 3        | 2        | 2         | 7     | 7               | 1000  | 60.90 ms       | ~3.6 ms        | 1000/1000 |
| 4        | 2        | 1        | 4         | 7     | 7               | 1000  | 15.75 ms       | ~28.6 ms       | 1000/1000 |
| 5        | 2        | 2        | 4         | 8     | 8               | 50    | 186.56 ms      | ~29.8 ms       | 50/50     |
| 6        | 3        | 1        | 4         | 8     | 8               | 50    | 186.46 ms      | ~31.4 ms       | 50/50     |
| 7        | 4        | 1        | 3         | 8     | 8               | 50    | 80.96 ms       | ~8.4 ms        | 50/50     |

Findings:

- limitHash = 3 seemed to be the best value keeping BackTree build time fast and average solve speed fast.
- When limitHas decreased, solves were about 10x slower since this adds an extra level DLS has to search through.
- Interestingly when the limitHash was 4 (greater than 3) we thought this would increase performance but it actually slightly hurt it.
- We think this is because the HashMap for the backtree consists of a list of SearchNodes to the more levels the backtree has the more things it has to search through in each list
  - This could be something to experiment with and change to see if performance improves.
- Recommended values: limitBFS = 2, limitDFS = 2, limitHash = 3

### Faster Back Tree Lookups

We noticed that in our original implementation the BackTree HashMap handled SearchNode lookups poorly.
The HashMap helped make lookups by cost O(1) becuase they were keys but then the program had to search through the List of SearchNodes to find the match.
This was ultimately O(n) time.
We decided to expirement with Storing another HashMap as the value that maps the Cube to the SearchNode.
This makes matching lookups O(1) just like cost lookups.
Additionally, we noticed that we were storing duplicate Cube States, which is now removed thanks to the HashMap putIfAbsent method.
Below are the benchmarks from a few tests ran.

| #        | limitBFS | limitDFS | limitHash | Reach | Scramble length | Cubes | Avg solve time | BackTree build | Solved    |
| -------- | -------- | -------- | --------- | ----- | --------------- | ----- | -------------- | -------------- | --------- |
| Baseline | 2        | 2        | 3         | 7     | 7               | 1000  | 4.03 ms        | ~6.4 ms        | 1000/1000 |
| 1        | 2        | 2        | 4         | 8     | 8               | 50    | 4.03 ms        | ~33.4 ms       | 50/50     |
| 2        | 2        | 2        | 4         | 8     | 8               | 1000  | 4.33 ms        | ~35.1 ms       | 1000/1000 |
| 3        | 2        | 2        | 5         | 9     | 9               | 200   | 4.71 ms        | ~274.7 ms      | 200/200   |

This clearly shows that this experiment and update significantly increased the speed of the program, dropping the average solve time when limitHash = 3 by 2 ms.
Also worth noting is that the benchmark #3 in the table above was not realistically solvable with out previous approach.

### BFS Checks BackTree

When playing with the benchmarks and discussing our thoughts with AI, we realized that DLS is the most time consuming algorithm in this program.
That is because the list of SearchNodes it gets from FrontBFS is extremely long so having to run DLS on each Nodes makes the time taken exponential.
One experiment we thought of to try and limit the DLS usage and solve short solutions really fast is to allow FrontBFS to check the BackTree.
Especially now that we updated the BackTree implementation to use a nested HashMap this performance change would be negligable and potentially allow short solutions to skip DLS entirely.

| #        | limitBFS | limitDFS | limitHash | Reach | Scramble length | Cubes | Avg solve time | BackTree build | Solved    |
| -------- | -------- | -------- | --------- | ----- | --------------- | ----- | -------------- | -------------- | --------- |
| Baseline | 2        | 2        | 3         | 7     | 7               | 1000  | 3.93 ms        | ~6.3 ms        | 1000/1000 |
| 1        | 2        | 2        | 5         | 7     | 7               | 500   | 0.06 ms        | ~273.1 ms      | 500/500   |
| 2        | 2        | 2        | 5         | 9     | 9               | 200   | 4.58 ms        | ~270.4 ms      | 200/200   |
| 3        | 2        | 1        | 5         | 8     | 8               | 1000  | 0.38 ms        | ~270.5 ms      | 1000/1000 |

Skipped DLS:

- Baseline: 81/1000
- #1: 500/500
- #2: 25/200
- #3: 203/1000

Based on the benchmarks ran above this shows a significant improvement in short solves that the computer can handle.
Most notably is the run #1 where the average solve time was only 0.06ms which is a crazy difference from previously being around 4.3ms.
We believe this approach is the best for this program and context as it provides the fastest speeds for finding solutions and allows a good amount of DLS skips.
In the context of this paper, the program really focuses on shorter scrambles and solves because a computer physically cant handle the 43 quintillion possibilities so we feel this is a great benchmark.

### Larger Scrambles

After talking with Dr. Kutub in class I decided to look into larger scrambles to see if there was any performance increases I could make.
But after running more benchmarks I think that our program already handles all cubes, even larger scrambles, in a respectable amount of time.
One specific benchmark example:

- limitBFS = 3, limitDFS = 3, limitHash = 6, Scramble = 12, Cubes = 50
- BackTree = 14,645,089 nodes, build time ~ 5074ms
- Average solve time = 1412ms = ~1.4seconds
- Solved all 50 cubes
- Total time = 70.61seconds
  From running this benchmark I realized that given the sheer amount of nodes the program has to handle and run through that an average of 1.4 seconds per solve
  on a scramble of 12 moves is actually not bad at all. I feel that this is actually a reasonable amount of time and that performance enhancements would only offer really small improvements for
  the amount of work required to change the implementations and algorithms.
