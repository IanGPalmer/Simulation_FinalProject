package Project;

//just deals with the hunger stat, nothing else
public class Creature extends Location {
    private int hunger; // Increases each step; resets to 0 when eating

    public Creature(int row, int col) {
        super(row, col);
        this.hunger = 0;
    }

    public int getHunger() {
        return hunger;
    }

    public void incrementHunger() {
        hunger++;
    }

    public void resetHunger() {
        hunger = 0;
    }

    public boolean isStarving(int maxHunger) {
        return hunger >= maxHunger;
    }
}