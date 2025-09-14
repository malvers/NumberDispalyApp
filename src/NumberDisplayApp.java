import MyTools.Make;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class NumberDisplayApp extends JFrame {

    private JLabel leftLabel;
    private JLabel rightLabel;
    private JLabel sumLabel;
    private JLabel speedLabel;
    private Timer timer;
    private int currentNumber = 0;
    private boolean isRunning = false;
    private boolean showReciprocal = false;
    private double runningSum = 0.0;
    private JPanel rightPanel;
    private int timerDelay = 500; // Initial delay in milliseconds
    private final int MIN_DELAY = 50; // Minimum delay (fastest speed)
    private final int MAX_DELAY = 2000; // Maximum delay (slowest speed)

    public NumberDisplayApp() {
        setTitle("Number Display - S: Start/Stop, ESC: Reset, 1: Toggle 1/Tn, ↑↓: Speed");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 300); // Slightly taller for speed display
        setLocationRelativeTo(null);

        // Create main panel with two columns
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Left panel - Running numbers
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBorder(BorderFactory.createTitledBorder("Running Numbers"));
        leftLabel = createNumberLabel();
        leftPanel.add(leftLabel, BorderLayout.CENTER);

        // Speed display
        JPanel speedPanel = new JPanel(new BorderLayout());
        speedPanel.setBorder(BorderFactory.createTitledBorder("Speed"));
        speedLabel = createSpeedLabel();
        speedPanel.add(speedLabel, BorderLayout.CENTER);
        leftPanel.add(speedPanel, BorderLayout.SOUTH);

        // Right panel - Triangular numbers with sum display
        rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Triangular Numbers"));

        rightLabel = createNumberLabel();
        rightPanel.add(rightLabel, BorderLayout.CENTER);

        // Sum display panel
        JPanel sumPanel = new JPanel(new BorderLayout());
        sumPanel.setBorder(BorderFactory.createTitledBorder("Running Sum"));
        sumLabel = createSumLabel();
        sumPanel.add(sumLabel, BorderLayout.CENTER);

        rightPanel.add(sumPanel, BorderLayout.SOUTH);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);

        add(mainPanel);

        // Setup timer
        timer = new Timer(timerDelay, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateNumbers();
            }
        });

        // Key listener for controls
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });

        setFocusable(true);
        requestFocusInWindow();
        updateSpeedDisplay();
        updateDisplay();
    }

    private JLabel createNumberLabel() {
        JLabel label = new JLabel("0", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 48));
        label.setPreferredSize(new Dimension(300, 100));
        label.setOpaque(true);
        label.setBackground(new Color(240, 240, 240));
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        return label;
    }

    private JLabel createSumLabel() {
        JLabel label = new JLabel("0.0", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 24));
        label.setOpaque(true);
        label.setBackground(new Color(220, 220, 220));
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        return label;
    }

    private JLabel createSpeedLabel() {
        JLabel label = new JLabel("500 ms", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 18));
        label.setOpaque(true);
        label.setBackground(new Color(220, 240, 220));
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        return label;
    }

    private void updateNumbers() {
        currentNumber++;
        updateDisplay();
    }

    private void updateDisplay() {
        leftLabel.setText(String.valueOf(currentNumber));

        double currentValue;
        if (showReciprocal) {
            // Calculate 1/Tn (reciprocal of triangular number)
            if (currentNumber == 0) {
                currentValue = 0;
                rightLabel.setText("∞");
            } else {
                int triangular = calculateTriangularNumber(currentNumber);
                if (triangular == 0) {
                    currentValue = 0;
                    rightLabel.setText("∞");
                } else {
                    currentValue = 1.0 / triangular;
                    rightLabel.setText(String.format("%.6f", currentValue));
                }
            }
        } else {
            // Calculate Tn (triangular number)
            currentValue = calculateTriangularNumber(currentNumber);
            rightLabel.setText(String.valueOf((int)currentValue));
        }

        // Update running sum
        runningSum += currentValue;
        sumLabel.setText(String.format("%.6f", runningSum));

        // Update the border title
        String newTitle = showReciprocal ? "1/Triangular Numbers" : "Triangular Numbers";
        rightPanel.setBorder(BorderFactory.createTitledBorder(newTitle));

        repaint();
    }

    private void updateSpeedDisplay() {
        speedLabel.setText(timerDelay + " ms");
        // Visual feedback - change color based on speed
        if (timerDelay <= 100) {
            speedLabel.setBackground(new Color(255, 200, 200)); // Reddish for very fast
        } else if (timerDelay <= 300) {
            speedLabel.setBackground(new Color(255, 255, 200)); // Yellow for fast
        } else if (timerDelay <= 700) {
            speedLabel.setBackground(new Color(200, 255, 200)); // Green for medium
        } else {
            speedLabel.setBackground(new Color(200, 200, 255)); // Blue for slow
        }
    }

    private void changeSpeed(boolean increase) {
        if (increase) {
            // Slow down (increase delay)
            timerDelay = Math.min(MAX_DELAY, timerDelay + 50);
        } else {
            // Speed up (decrease delay)
            timerDelay = Math.max(MIN_DELAY, timerDelay - 50);
        }

        // Update timer if it's running
        if (timer.isRunning()) {
            timer.stop();
            timer.setDelay(timerDelay);
            timer.start();
        } else {
            timer.setDelay(timerDelay);
        }

        updateSpeedDisplay();
    }

    private int calculateTriangularNumber(int n) {
        return n * (n + 1) / 2;
    }

    private void handleKeyPress(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_S -> toggleTimer();
            case KeyEvent.VK_ESCAPE -> reset();
            case KeyEvent.VK_1 -> toggleReciprocal();
            case KeyEvent.VK_UP -> changeSpeed(true); // Slow down
            case KeyEvent.VK_DOWN -> changeSpeed(false); // Speed up
            case KeyEvent.VK_X -> Make.jarAndApp(getClass());
        }
    }

    private void toggleTimer() {
        if (isRunning) {
            timer.stop();
            isRunning = false;
        } else {
            timer.start();
            isRunning = true;
        }
    }

    private void toggleReciprocal() {
        showReciprocal = !showReciprocal;
        updateDisplay();
    }

    private void reset() {
        timer.stop();
        currentNumber = 0;
        runningSum = 0.0;
        isRunning = false;
        updateDisplay();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            NumberDisplayApp app = new NumberDisplayApp();
            app.setVisible(true);
        });
    }
}