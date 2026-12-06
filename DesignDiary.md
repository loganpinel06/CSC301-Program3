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

### Terminology

Front Tree means starting from a scrambled cube
Back Tree means starting from a solved cube
