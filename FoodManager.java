package Project;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FoodManager {
    private final List<Food> foods;
    private final Random random;

    public FoodManager(Random random) {
        this.foods = new ArrayList<>();
        this.random = random;
    }

    public void clear() {
        foods.clear();
    }

    public int getFoodCount() {
        return foods.size();
    }

    public Food getFoodAt(int row, int col) {
        for (Food f : foods) {
            if (f.getRow() == row && f.getCol() == col) {
                return f;
            }
        }
        return null;
    }

    public void removeFood(Food food) {
        foods.remove(food);
    }

    public Food findNearestFood(Creature c) {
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

    public void spawnFoodRandomly(GridBoard board, WorldModel model) {
        int[] pos = board.findEmptyCell(model);
        if (pos != null) {
            foods.add(new Food(pos[0], pos[1]));
        }
    }

    public void maybeRespawnFood(GridBoard board, WorldModel model) {
        if (foods.size() < SimConfig.MAX_FOOD) {
            int roll = random.nextInt(100);
            if (roll < SimConfig.FOOD_RESPAWN_CHANCE) {
                spawnFoodRandomly(board, model);
            }
        }
    }
}
