package Project;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WorldModel {
    private final int size;
    private final List<Creature> creatures;
    private final List<Food> foods;
    private final Random random;
    private int tickCount;

    public WorldModel(int size) {
        this.size = size;
        this.creatures = new ArrayList<>();
        this.foods = new ArrayList<>();
        this.random = new Random();
        reset();
    }

//resets everything an places food and creature randomly
    public void reset() {
        creatures.clear();
        foods.clear();
        tickCount = 0;

        for (int i = 0; i < SimulationConfig.INITIAL_FOOD; i++) {
            spawnFoodRandomly();
        }

        for (int i = 0; i < SimulationConfig.INITIAL_CREATURES; i++) {
            int[] pos = findEmptyCell();
            if (pos != null) {
                creatures.add(new Creature(pos[0], pos[1]));
            }
        }
    }

//each step checks for nearest food, if can move, has eaten, or died
    public void step() {
        tickCount++;

        // 1. Move and feed creatures
        List<Creature> deadCreatures = new ArrayList<>();

        for (Creature c : creatures) {
            Food target = findNearestFood(c);

            int nextRow = c.getRow();
            int nextCol = c.getCol();

            if (target != null) {
                int dRow = Integer.compare(target.getRow(), c.getRow());
                int dCol = Integer.compare(target.getCol(), c.getCol());

                // Move along the axis with greater distance first
                if (Math.abs(target.getRow() - c.getRow()) >= Math.abs(target.getCol() - c.getCol())) {
                    if (dRow != 0 && isCellFreeForCreature(c.getRow() + dRow, c.getCol(), c)) {
                        nextRow += dRow;
                    } else if (dCol != 0 && isCellFreeForCreature(c.getRow(), c.getCol() + dCol, c)) {
                        nextCol += dCol;
                    }
                } else {
                    if (dCol != 0 && isCellFreeForCreature(c.getRow(), c.getCol() + dCol, c)) {
                        nextCol += dCol;
                    } else if (dRow != 0 && isCellFreeForCreature(c.getRow() + dRow, c.getCol(), c)) {
                        nextRow += dRow;
                    }
                }
            } else {
                int[] randomMove = pickRandomAdjacentFreeCell(c);
                nextRow = randomMove[0];
                nextCol = randomMove[1];
            }

            c.setPosition(nextRow, nextCol);

            // Check if creature eats food at its new cell
            Food eaten = getFoodAt(c.getRow(), c.getCol());
            if (eaten != null) {
                foods.remove(eaten);
                c.resetHunger();
            }
            else {
                c.incrementHunger();
                if (c.isStarving(SimulationConfig.MAX_HUNGER)) {
                    deadCreatures.add(c);
                }
            }
        }

        creatures.removeAll(deadCreatures);

        // 2. Randomly respawn food
        if (foods.size() < SimulationConfig.MAX_FOOD) {
            int roll = random.nextInt(100);
            if (roll < SimulationConfig.FOOD_RESPAWN_CHANCE) {
                spawnFoodRandomly();
            }
        }
    }

//compares creature location to food location
//returns closest food location
    private Food findNearestFood(Creature c) {
        Food best = null;
        int bestDist = Integer.MAX_VALUE;

        for (Food f : foods) {
            int dist = Math.abs(f.getRow() - c.getRow()) + Math.abs(f.getCol() - c.getCol());
            if (dist < bestDist) {
                bestDist = dist;
                best = f;
            }
        }
        return best;
    }

//for each direction check can move there
    private int[] pickRandomAdjacentFreeCell(Creature c) {
        int[][] dirs = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };
        List<int[]> valid = new ArrayList<>();

        for (int[] d : dirs) {
            int r = c.getRow() + d[0];
            int col = c.getCol() + d[1];
            if (inBounds(r, col) && isCellFreeForCreature(r, col, c)) {
                valid.add(new int[]{r, col});
            }
        }

        if (valid.isEmpty()) {
            return new int[]{c.getRow(), c.getCol()};
        }
        return valid.get(random.nextInt(valid.size()));
    }

//spawns food in empty cells up to max food int
    private void spawnFoodRandomly() {
        int[] pos = findEmptyCell();
        if (pos != null) {
            foods.add(new Food(pos[0], pos[1]));
        }
    }

    
    
//functions used in other blocks of code
//function names are self explanatory
    private int[] findEmptyCell() {
        List<int[]> empty = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (getCreatureAt(r, c) == null && getFoodAt(r, c) == null) {
                    empty.add(new int[]{r, c});
                }
            }
        }
        if (empty.isEmpty()) {
            return null;
        }
        return empty.get(random.nextInt(empty.size()));
    }

    private boolean isCellFreeForCreature(int row, int col, Creature self) {
        if (!inBounds(row, col)) {
            return false;
        }
        Creature occupant = getCreatureAt(row, col);
        return occupant == null || occupant == self;
    }

    private boolean inBounds(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public Creature getCreatureAt(int row, int col) {
        for (Creature c : creatures) {
            if (c.getRow() == row && c.getCol() == col) {
                return c;
            }
        }
        return null;
    }

    public Food getFoodAt(int row, int col) {
        for (Food f : foods) {
            if (f.getRow() == row && f.getCol() == col) {
                return f;
            }
        }
        return null;
    }

    public int getSize() {return size;}

    public int getTickCount() {return tickCount;}

    public int getCreatureCount() {return creatures.size();}

    public int getFoodCount() {return foods.size();}
}