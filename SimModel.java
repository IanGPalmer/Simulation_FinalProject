package Project;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WorldModel {
    private final GridBoard board;
    private final FoodManager foodManager;
    private final SimReset resetter;
    private final List<Creature> creatures;
    private int tickCount;

    public WorldModel(int size) {
        Random random = new Random();
        this.board = new GridBoard(size, random);
        this.foodManager = new FoodManager(random);
        this.resetter = new SimReset();
        this.creatures = new ArrayList<>();
        reset();
    }

    public void reset() {
        tickCount = 0;
        resetter.resetWorld(this, board, foodManager, creatures);
    }

    public void step() {
        tickCount++;

        List<Creature> deadCreatures = new ArrayList<>();

        for (Creature c : creatures) {
            Food target = foodManager.findNearestFood(c);

            int nextRow = c.getRow();
            int nextCol = c.getCol();

            if (target != null) {
                int dRow = Integer.compare(target.getRow(), c.getRow());
                int dCol = Integer.compare(target.getCol(), c.getCol());

                if (Math.abs(target.getRow() - c.getRow()) >= Math.abs(target.getCol() - c.getCol())) {
                    if (dRow != 0 && board.isCellFreeForCreature(c.getRow() + dRow, c.getCol(), c, this)) {
                        nextRow += dRow;
                    } else if (dCol != 0 && board.isCellFreeForCreature(c.getRow(), c.getCol() + dCol, c, this)) {
                        nextCol += dCol;
                    }
                } else {
                    if (dCol != 0 && board.isCellFreeForCreature(c.getRow(), c.getCol() + dCol, c, this)) {
                        nextCol += dCol;
                    } else if (dRow != 0 && board.isCellFreeForCreature(c.getRow() + dRow, c.getCol(), c, this)) {
                        nextRow += dRow;
                    }
                }
            } else {
                int[] randomMove = board.pickRandomAdjacentFreeCell(c, this);
                nextRow = randomMove[0];
                nextCol = randomMove[1];
            }

            c.setPosition(nextRow, nextCol);

            Food eaten = foodManager.getFoodAt(c.getRow(), c.getCol());
            if (eaten != null) {
                foodManager.removeFood(eaten);
                c.resetHunger();
            } else {
                c.incrementHunger();
                if (c.isStarving(SimConfig.MAX_HUNGER)) {
                    deadCreatures.add(c);
                }
            }
        }

        creatures.removeAll(deadCreatures);
        foodManager.maybeRespawnFood(board, this);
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
        return foodManager.getFoodAt(row, col);
    }

    public int getSize() {
        return board.getSize();
    }

    public int getTickCount() {
        return tickCount;
    }

    public int getCreatureCount() {
        return creatures.size();
    }

    public int getFoodCount() {
        return foodManager.getFoodCount();
    }
}
