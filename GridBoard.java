package Project;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GridBoard {
    private final int size;
    private final Random random;

    public GridBoard(int size, Random random) {
        this.size = size;
        this.random = random;
    }

    public int getSize() {
        return size;
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    public boolean isCellFreeForCreature(int row, int col, Creature self, WorldModel model) {
        if (!inBounds(row, col)) {
            return false;
        }
        Creature occupant = model.getCreatureAt(row, col);
        return occupant == null || occupant == self;
    }

    public int[] pickRandomAdjacentFreeCell(Creature c, WorldModel model) {
        int[][] dirs = { {-1, 0}, {1, 0}, {0, -1}, {0, 1} };
        List<int[]> valid = new ArrayList<>();

        for (int[] d : dirs) {
            int r = c.getRow() + d[0];
            int col = c.getCol() + d[1];
            if (isCellFreeForCreature(r, col, c, model)) {
                valid.add(new int[]{r, col});
            }
        }

        if (valid.isEmpty()) {
            return new int[]{c.getRow(), c.getCol()};
        }
        return valid.get(random.nextInt(valid.size()));
    }

    public int[] findEmptyCell(WorldModel model) {
        List<int[]> empty = new ArrayList<>();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (model.getCreatureAt(r, c) == null && model.getFoodAt(r, c) == null) {
                    empty.add(new int[]{r, c});
                }
            }
        }
        if (empty.isEmpty()) {
            return null;
        }
        return empty.get(random.nextInt(empty.size()));
    }
}
