package Project;

import java.util.List;

public class SimReset {
    public void resetWorld(WorldModel model, GridBoard board, FoodManager foodManager, List<Creature> creatures) {
        creatures.clear();
        foodManager.clear();

        for (int i = 0; i < SimConfig.INITIAL_FOOD; i++) {
            foodManager.spawnFoodRandomly(board, model);
        }

        for (int i = 0; i < SimConfig.INITIAL_CREATURES; i++) {
            int[] pos = board.findEmptyCell(model);
            if (pos != null) {
                creatures.add(new Creature(pos[0], pos[1]));
            }
        }
    }
}
