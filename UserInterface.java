package Project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class UserInterface{
    private final SimModel model;
    private final GridPanel gridPanel;
    private final JLabel statusLabel;
    private final JButton playButton;
    private final Timer timer;
    private boolean running = false;

    public UserInterface() {
        model = new SimModel(SimConfig.GRID_SIZE);
        gridPanel = new GridPanel(model, 28);
        statusLabel = new JLabel();
        playButton = new JButton("Play");
        JButton resetButton = new JButton("Reset");

        timer = new Timer(SimConfig.TICK_SPEED, e -> {
            model.step();
            refreshUI();
        });
        

        playButton.addActionListener(e -> togglePlay());
        resetButton.addActionListener(e -> resetSimulation());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(playButton);
        controls.add(resetButton);
        controls.add(statusLabel);

        JFrame frame = new JFrame("20x20 Multi-Agent Simulation");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(gridPanel, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        refreshUI();
    }

    //play button gui
    private void togglePlay() {
        running = !running;
        if (running) {
            playButton.setText("Pause");
            timer.start();
        } 
        else {
            playButton.setText("Play");
            timer.stop();
        }
    }

    //
    private void resetSimulation() {
        running = false;
        timer.stop();
        playButton.setText("Play");
        model.reset();
        refreshUI();
    }

    private void refreshUI() {
        statusLabel.setText(String.format(
            "Step: %d | Creatures: %d | Food: %d",
            model.getTickCount(), model.getCreatureCount(), model.getFoodCount()
        ));
        gridPanel.repaint();
    }

    private static class GridPanel extends JPanel {
        private final SimModel model;
        private final int cellSize;

        public GridPanel(SimModel model, int cellSize) {
            this.model = model;
            this.cellSize = cellSize;
            int px = model.getSize() * cellSize;
            setPreferredSize(new Dimension(px, px));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int size = model.getSize();

            // Draw grid lines
            g.setColor(new Color(225, 225, 225));
            for (int i = 0; i <= size; i++) {
                int pos = i * cellSize;
                g.drawLine(pos, 0, pos, size * cellSize);
                g.drawLine(0, pos, size * cellSize, pos);
            }

            // Draw agents
            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    int x = c * cellSize;
                    int y = r * cellSize;

                    Food food = model.getFoodAt(r, c);
                    if (food != null) {
                        int[] xPoints = {
                            x + cellSize / 2,     // Top vertex
                            x + 6,                // Bottom-left vertex
                            x + cellSize - 6      // Bottom-right vertex
                        };
                        int[] yPoints = {
                            y + 6,                // Top vertex
                            y + cellSize - 6,     // Bottom-left vertex
                            y + cellSize - 6      // Bottom-right vertex
                        };
                        g.setColor(new Color(46, 160, 67)); // Green triangle food
                        g.fillPolygon(xPoints, yPoints, 3);
                    }

                    Creature creature = model.getCreatureAt(r, c);
                    if (creature != null) {
                        // Shift from blue toward orange/red as hunger approaches MAX_HUNGER
                        float ratio = Math.min(1f, (float) creature.getHunger() / SimConfig.MAX_HUNGER);
                        int red = (int) (30 + ratio * 210);
                        int blue = (int) (220 - ratio * 180);
                        g.setColor(new Color(red, 80, blue));
                        g.fillOval(x + 3, y + 3, cellSize - 6, cellSize - 6);
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(UserInterface::new);
    }
}
