
import java.util.ArrayList;

import javax.swing.*;

public class Simulation extends JFrame {
    static int SLEEP = 8;
    static double SCALE = 0.2; // scale / zoom
    static int[] WORLD_SIZE = {1000, 700}; // size of the world in pixels
    static int[] CELL_SIZE = {10, 10};
    static int MAX_VISIT = 2000;
    static int TOTAL_STEPS = 2000;
    static int NB_VEHICLES = 100; // number of vehicles

    int[][] visitCount; // contains each time a vehicle visits a cell, to visualize the traffic density

    int stepWhen50PercentCoverage = 0;
    int stepWhen80PercentCoverage = 0;
    int stepWhen90PercentCoverage = 0;
    int stepWhen100PercentCoverage = 0;
    
    int currentStep = 0; // Track current simulation step

    ArrayList<Vehicle> allVehicles = new ArrayList<>();

    float getCurrentCoverage() {
        int nbCells = visitCount.length * visitCount[0].length;
        int nbVisitedCells = 0;

        for (int r = 0; r < visitCount.length; r++) {
            for (int c = 0; c < visitCount[r].length; c++) {
                if (visitCount[r][c] > 0) {
                    nbVisitedCells++;
                }
            }
        }

        return (float) nbVisitedCells / nbCells;
    }

    void printResults() {
        int nbCells = visitCount.length * visitCount[0].length;
        int nbVisitedCells = 0;
        int nbVisitsInTotal = 0;
        int nbVisitsInACellMax = 0;
        int nbVisitsInACellMin = MAX_VISIT;
        for (int r = 0; r < visitCount.length; r++) {
            for (int c = 0; c < visitCount[r].length; c++) {
                if (visitCount[r][c] > 0) {
                    nbVisitedCells++;
                }
                nbVisitsInTotal += visitCount[r][c];
                if (visitCount[r][c] > nbVisitsInACellMax) {
                    nbVisitsInACellMax = visitCount[r][c];
                }
                if (visitCount[r][c] < nbVisitsInACellMin) {
                    nbVisitsInACellMin = visitCount[r][c];
                }
            }
        }
        int averageNbVisitsPerCell = nbVisitsInTotal / nbCells;
        float totalCoverage = (float) nbVisitedCells / nbCells;

        int sigma = 0;
        for (int r = 0; r < visitCount.length; r++) {
            for (int c = 0; c < visitCount[r].length; c++) {
                if (visitCount[r][c] > 0) {
                    sigma += (visitCount[r][c] - averageNbVisitsPerCell)^2;
                }
            }
        }
        float variance = (float) sigma / nbCells;

        float redundancyRatio = (float) nbVisitsInTotal / nbVisitedCells;
        int gapNbVisitsInACell = nbVisitsInACellMax - nbVisitsInACellMin;

        System.out.println("Total coverage: " + totalCoverage);
        System.out.println(nbVisitedCells + " cells visited among " + nbCells + " cells in total");

        System.out.println("Average visits per cell: " + averageNbVisitsPerCell);
        System.out.println("Coverage uniformity (variance): " + variance);
        System.out.println("Redundancy ratio: " + redundancyRatio);

        System.out.println("50% coverage reached at step " + stepWhen50PercentCoverage);
        System.out.println("80% coverage reached at step " + stepWhen80PercentCoverage);
        System.out.println("90% coverage reached at step " + stepWhen90PercentCoverage);
        System.out.println("100% coverage reached at step " + stepWhen100PercentCoverage);

        System.out.println("Most visited cell = " + nbVisitsInACellMax + " / Least visited cell = " + nbVisitsInACellMin);
        System.out.println("Gap between most and least visited cell: " + gapNbVisitsInACell);
    }

    Simulation() {
        setTitle("Swarm");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Initialize vehicles
        for (int k = 0; k < NB_VEHICLES; k++) {
            Vehicle car = new Vehicle();
            if (k == 0) car.type = 1;
            allVehicles.add(car);
        }

        // Create grid
        double cols = ((double) WORLD_SIZE[0] / CELL_SIZE[0]) * SCALE;
        double rows = ((double) WORLD_SIZE[1] / CELL_SIZE[1]) * SCALE;
        this.visitCount = new int[(int)rows][(int)cols];

        // Initialise Canva
        add(new Canvas(allVehicles, this.visitCount));
        setSize(WORLD_SIZE[0], WORLD_SIZE[1] + 30); // size on the window. Add 30 cause to header took into account
        setVisible(true);

        // Start loop for vehicles moving
        Timer timer = new Timer(SLEEP, null);
        timer.addActionListener(e -> {
            if (currentStep >= TOTAL_STEPS) {
                timer.stop();
                // Close window
                Simulation.this.dispose();

                System.out.println("\n=== Simulation completed after " + TOTAL_STEPS + " steps ===");
                printResults();
                return;
            }
            
            for (Vehicle v : allVehicles) {
                v.move(allVehicles, this.visitCount, CELL_SIZE, WORLD_SIZE); // make each vehicle moving depending on other vehicles
            }

            // Check coverage
            float coverage = getCurrentCoverage();
            if (coverage >= 0.5f && stepWhen50PercentCoverage == 0) {
                stepWhen50PercentCoverage = currentStep;
            }
            if (coverage >= 0.8f && stepWhen80PercentCoverage == 0) {
                stepWhen80PercentCoverage = currentStep;
            }
            if (coverage >= 0.9f && stepWhen90PercentCoverage == 0) {
                stepWhen90PercentCoverage = currentStep;
            }
            if (coverage >= 1.0f && stepWhen100PercentCoverage == 0) {
                stepWhen100PercentCoverage = currentStep;
            }

            currentStep++;
            repaint();
        });
        timer.start();
    }

    public static void main(String[] args) {
        new Simulation();
    }
}