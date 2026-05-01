import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.ArrayList;

import javax.swing.JPanel;


public class Canvas extends JPanel {

    ArrayList<Vehicle> allVehicles;
    int[][] visitCount;

    Canvas(ArrayList<Vehicle> allVehicles, int[][] visitCount) {
        this.allVehicles = allVehicles;
        this.visitCount = visitCount;
        this.setBackground(Color.WHITE);
        setSize(5000, 5000);
    }

    public Polygon kfzInPolygon(Vehicle fz) {
        Polygon q = new Polygon();
        int l = (int) (fz.FZL / Simulation.SCALE);
        int b = (int) (fz.FZB / Simulation.SCALE);
        int x = (int) (fz.pos[0] / Simulation.SCALE);
        int y = (int) (fz.pos[1] / Simulation.SCALE);
        int dia = (int) (Math.sqrt(Math.pow(l / 2, 2) + Math.pow(b / 2, 2)));
        double t = VectorCalculation.angle(fz.vel);
        double phi1 = Math.atan(fz.FZB / fz.FZL);
        double phi2 = Math.PI - phi1;
        double phi3 = Math.PI + phi1;
        double phi4 = 2 * Math.PI - phi1;
        int x1 = (int) (x + (dia * Math.cos(t + phi1)));
        int y1 = (int) (y + (dia * Math.sin(t + phi1)));
        int x2 = (int) (x + (dia * Math.cos(t + phi2)));
        int y2 = (int) (y + (dia * Math.sin(t + phi2)));
        int x3 = (int) (x + (dia * Math.cos(t + phi3)));
        int y3 = (int) (y + (dia * Math.sin(t + phi3)));
        int x4 = (int) (x + (dia * Math.cos(t + phi4)));
        int y4 = (int) (y + (dia * Math.sin(t + phi4)));
        q.addPoint(x1, y1);
        q.addPoint(x2, y2);
        q.addPoint(x3, y3);
        q.addPoint(x4, y4);
        return q;
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Calculate the maximum visits count of the grid
        int maxVisits = 1;
        for (int r = 0; r < visitCount.length; r++) {
            for (int c = 0; c < visitCount[r].length; c++) {
                if (visitCount[r][c] > maxVisits) {
                    maxVisits = visitCount[r][c];
                }
            }
        }
        // Draw visitCount grid heatmap
        for (int r = 0; r < visitCount.length; r++) {
            for (int c = 0; c < visitCount[r].length; c++) {
                // position of the cell
                int x = (int) (c * Simulation.CELL_SIZE[0] / Simulation.SCALE);
                int y = (int) (r * Simulation.CELL_SIZE[1] / Simulation.SCALE);
                // size of the cell
                int width = (int) (Simulation.CELL_SIZE[0] / Simulation.SCALE);
                int height = (int) (Simulation.CELL_SIZE[1] / Simulation.SCALE);

                // Create heatmap color based on visit count
                float heatIntensity = maxVisits > 0 ? (float) visitCount[r][c] / maxVisits : 0; // percentage of visit compared to max visits count
                Color heatColor;

                if (heatIntensity == 0) { // cell not visited yet
                    heatColor = new Color(255, 255, 255);
                } else if (heatIntensity < 0.33f) {
                    // Color between Blue and Cyan (depend on heatIntensity factor)
                    heatColor = new Color(0, (int) (255 * (heatIntensity / 0.33f)), 255);
                } else if (heatIntensity < 0.66f) {
                    // Color between Cyan and Yellow (depend on heatIntensity factor)
                    float t = (heatIntensity - 0.33f) / 0.33f;
                    heatColor = new Color((int) (255 * t), 255, (int) (255 * (1 - t)));
                } else {
                    // Color between Yellow and Red (depend on heatIntensity factor)
                    float t = (heatIntensity - 0.66f) / 0.34f;
                    heatColor = new Color(255, (int) (255 * (1 - t)), 0);
                }

                g2d.setColor(heatColor);
                g2d.fillRect(x, y, width, height);
                g2d.setColor(new Color(200, 200, 200));
                g2d.drawRect(x, y, width, height);
            }
        }

        // Draw vehicles
        for (int i = 0; i < allVehicles.size(); i++) {
            Vehicle fz = allVehicles.get(i);
            Polygon q = kfzInPolygon(fz);

            g2d.setColor(Color.BLACK);
            g2d.draw(q);

            int x = (int) (fz.pos[0] / Simulation.SCALE);
            int y = (int) (fz.pos[1] / Simulation.SCALE);

            if (fz.type == 1) {
                int seite = (int) (fz.rad_neighbour / Simulation.SCALE);
                g2d.drawOval(x - seite, y - seite, 2 * seite, 2 * seite);
                seite = (int) (fz.rad_collision / Simulation.SCALE);
                g2d.drawOval(x - seite, y - seite, 2 * seite, 2 * seite);
            }
        }
    }
}
