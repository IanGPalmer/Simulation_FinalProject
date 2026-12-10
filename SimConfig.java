package Project;

//changes settings for sim
public class SimConfig {
    public static int GRID_SIZE = 20;            // 20x20 grid
    public static int TICK_SPEED = 180;       // Milliseconds per step

    public static int INITIAL_CREATURES = 8;
    public static int MAX_HUNGER = 25;           // Steps without food before starving
    
    public static int INITIAL_FOOD = 15;
    public static int MAX_FOOD = 25;
    public static int FOOD_RESPAWN_CHANCE = 25;  // Percentage (0-100) chance per tick
}
