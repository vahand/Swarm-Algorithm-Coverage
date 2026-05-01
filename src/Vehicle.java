import java.util.ArrayList;

public class Vehicle {
    static int allId = 0;
    int id;
    double rad_collision;
    double rad_neighbour;
    int type;
    final double FZL;
    final double FZB;

    double[] pos;
    double[] vel;

    final double max_acc;
    final double max_vel;


    Vehicle() {
        allId++;
        this.id = allId;
        this.FZL = 2;
        this.FZB = 1;
        this.rad_collision = 5; // radius to detect collision - separation
        this.rad_neighbour = 25; // radius to detect neighbours - cohesion and alignment
        this.max_acc = 0.2;
        this.max_vel = 1;

        pos = new double[2];
        vel = new double[2];

        pos[0] = Simulation.SCALE * 500 * Math.random();
        pos[1] = Simulation.SCALE * 500 * Math.random();
        double angle = 2 * Math.PI * Math.random();
        vel[0] = Math.cos(angle) * max_vel;
        vel[1] = Math.sin(angle) * max_vel;
    }

    ArrayList<Vehicle> neighbours(ArrayList<Vehicle> all, double radius1, double radius2) {
        ArrayList<Vehicle> neighbours = new ArrayList<Vehicle>();
        for (int i = 0; i < all.size(); i++) {
            Vehicle v = all.get(i);
            if (v.id != this.id) {
                double dist = Math.sqrt(Math.pow(v.pos[0] - this.pos[0], 2) + Math.pow(v.pos[1] - this.pos[1], 2)); // calculate distance between 2 vehicles
                if (dist >= radius1 && dist < radius2) { // check if the vehicle is in the cohesion/alignment radius, and not in separation radius
                    neighbours.add(v);
                }
            }
        }
        return neighbours;
    }

    double[] calculateAcc(double[] vel_dest) {
        double[] acc_dest = new double[2];

        if (VectorCalculation.length(vel_dest) > 1e-8) {
            vel_dest = VectorCalculation.normalize(vel_dest);
        }

        vel_dest[0] = vel_dest[0] * max_vel;
        vel_dest[1] = vel_dest[1] * max_vel;

        acc_dest[0] = vel_dest[0] - vel[0];
        acc_dest[1] = vel_dest[1] - vel[1];

        return acc_dest;
    }


    double[] cohesion(ArrayList<Vehicle> all) {
        ArrayList<Vehicle> neighbours;

        double[] pos_dest = new double[2];
        double[] vel_dest = new double[2];
        double[] acc_dest = new double[2];

        acc_dest[0] = 0;
        acc_dest[1] = 0;

        // Find neighbours of the current vehicle in the radius of cohesion and alignment (rad_zus) but not in the radius of separation (rad_sep)
        neighbours = neighbours(all, rad_collision, rad_neighbour);

        if (neighbours.size() > 0) {
            pos_dest[0] = 0;
            pos_dest[1] = 0;
            for (int i = 0; i < neighbours.size(); i++) {
                Vehicle v = neighbours.get(i);
                pos_dest[0] = pos_dest[0] + v.pos[0];
                pos_dest[1] = pos_dest[1] + v.pos[1];
            }

            // Calculate average position based on all neighbours positions
            pos_dest[0] = pos_dest[0] / neighbours.size();
            pos_dest[1] = pos_dest[1] / neighbours.size();

            // Calculate velocity from current position and target position, according to cohesion rule
            vel_dest[0] = pos_dest[0] - pos[0];
            vel_dest[1] = pos_dest[1] - pos[1];

            // Calculate the acceleration vector from actual velocity vector and destination velocity vector, according to cohesion rule
            acc_dest = calculateAcc(vel_dest);
            // Truncate it to max acceleration
            acc_dest = VectorCalculation.truncate(acc_dest, max_acc);

        }
        return acc_dest;
    }

    double[] separation(ArrayList<Vehicle> all) {
        ArrayList<Vehicle> neighbours;
        double[] vel_dest = new double[2];
        double[] acc_dest = new double[2];

        acc_dest[0] = 0;
        acc_dest[1] = 0;
        neighbours = neighbours(all, 0, rad_collision);

        if (neighbours.size() > 0) {
            vel_dest[0] = 0;
            vel_dest[1] = 0;

            for (int i = 0; i < neighbours.size(); i++) {
                Vehicle v = neighbours.get(i);
                double[] vel = new double[2];
                double dist;

                vel[0] = v.pos[0] - pos[0];
                vel[1] = v.pos[1] - pos[1];

                dist = rad_collision - VectorCalculation.length(vel);
                if (dist < 0) System.out.println("mistake in rad");

                if (VectorCalculation.length(vel) > 1e-8) {
                    vel = VectorCalculation.normalize(vel);
                }

                vel[0] = -vel[0] * dist;
                vel[1] = -vel[1] * dist;

                vel_dest[0] = vel_dest[0] + vel[0];
                vel_dest[1] = vel_dest[1] + vel[1];
            }

            acc_dest = calculateAcc(vel_dest);
            acc_dest = VectorCalculation.truncate(acc_dest, max_acc);

        }

        return acc_dest;
    }

    double[] alignment(ArrayList<Vehicle> all) {


        ArrayList<Vehicle> neighbours = new ArrayList<Vehicle>();
        double[] vel_dest = new double[2];
        double[] acc_dest = new double[2];
        acc_dest[0] = 0;
        acc_dest[1] = 0;

        neighbours = neighbours(all, 0, rad_neighbour);


        if (neighbours.size() > 0) {
            vel_dest[0] = 0;
            vel_dest[1] = 0;

            for (int i = 0; i < neighbours.size(); i++) {
                Vehicle v = neighbours.get(i);
                vel_dest[0] = vel_dest[0] + v.vel[0];
                vel_dest[1] = vel_dest[1] + v.vel[1];
            }
            vel_dest[0] = vel_dest[0] / neighbours.size();
            vel_dest[1] = vel_dest[1] / neighbours.size();


            acc_dest = calculateAcc(vel_dest);
            acc_dest = VectorCalculation.truncate(acc_dest, max_acc);

        }

        return acc_dest;
    }

    double[] exploration(ArrayList<Vehicle> all, int[][] visitCount) {
        // exploration return a steering vector toward nearby cells with a low visit count
        double[] pos_dest = new double[2];
        double[] vel_dest = new double[2];
        double[] acc_dest = new double[2];

        // check nearby cells and find those with the lowest visit count
        int currentCol = (int) (pos[0] / Simulation.CELL_SIZE[0]);
        int currentRow = (int) (pos[1] / Simulation.CELL_SIZE[1]);

        int minVisitCount = Simulation.MAX_VISIT;
        int selectedRow = -1;
        int selectedCol = -1;
        for (int row = currentRow - 1; row <= currentRow + 1; row++) {
            for (int col = currentCol - 1; col <= currentCol + 1; col++) {
                if (row >= 0 && row < visitCount.length && col >= 0 && col < visitCount[0].length) { // check if the cell is in the grid
                    if (visitCount[row][col] < minVisitCount) {
                        minVisitCount = visitCount[row][col];
                        selectedRow = row;
                        selectedCol = col;
                    }
                }
            }
        }

        // create velocity vector to selected cell
        if (selectedRow != -1 && selectedCol != -1) {
            pos_dest[0] = (selectedCol + 0.5) * Simulation.CELL_SIZE[0]; // target position is the center of the cell
            pos_dest[1] = (selectedRow + 0.5) * Simulation.CELL_SIZE[1];

            vel_dest[0] = pos_dest[0] - pos[0];
            vel_dest[1] = pos_dest[1] - pos[1];

            acc_dest = calculateAcc(vel_dest);
            acc_dest = VectorCalculation.truncate(acc_dest, max_acc);
        }
        return acc_dest;
    }

    public double[] calculateWeightedAcc(ArrayList<Vehicle> allVehicles, int[][] visitCount) {
        double[] acc_dest = new double[2];
        double[] acc_dest1;
        double[] acc_dest2;
        double[] acc_dest3;
        double[] acc_dest4;

        // factor for rules - can be changed to see different behaviour of the swarm (between 0 and 1)
        double f_zus = 0.05; // cohesion. Increase when swarm becomes too scattered
        double f_sep = 0.50; // separation
        double f_aus = 0.25; // alignment
        double f_exp = 0.20; // exploration. Increase when swarm clumps too much

        // calculate 4 acceleration vectors for the 4 rules
        acc_dest1 = cohesion(allVehicles);
        acc_dest2 = separation(allVehicles);
        acc_dest3 = alignment(allVehicles);
        acc_dest4 = exploration(allVehicles, visitCount);

        // calculate the final acceleration vector from 4 rules vectors and their respective factors
        acc_dest[0] = (f_zus * acc_dest1[0]) + (f_sep * acc_dest2[0] + (f_aus * acc_dest3[0]) + (f_exp * acc_dest4[0]));
        acc_dest[1] = (f_zus * acc_dest1[1]) + (f_sep * acc_dest2[1] + (f_aus * acc_dest3[1]) + (f_exp * acc_dest4[1]));

        acc_dest = VectorCalculation.truncate(acc_dest, max_acc);
        return acc_dest;
    }

    void move(ArrayList<Vehicle> allVehicles, int[][] visitCount, int[] gridCellSize, int[] worldSize) {
        //STEP 1: Calculate Acceleration or Force for the vehicle based on the 4 rules and their factors and other vehicles
        double[] acc = calculateWeightedAcc(allVehicles, visitCount);

        //STEP 2: Speed - Update velocity with calculated acceleration
        vel[0] = vel[0] + acc[0];
        vel[1] = vel[1] + acc[1];

        // if length of velocity vector is > 0,00000001 -> normalise it to be able to multiply it by the max_vel
        // thanks to that, norm of vector is not considered in velocity
        if (VectorCalculation.length(vel) > 1e-8) {
            vel = VectorCalculation.normalize(vel);
        }
        vel[0] = vel[0] * max_vel;
        vel[1] = vel[1] * max_vel;

        //STEP 3: Update position with velocity vector
        pos[0] = pos[0] + vel[0];
        pos[1] = pos[1] + vel[1];

        //STEP 4: Box-Simulation
        position_Box();

        //STEP 5: Update visitCount grid
        int col = (int) (pos[0] / gridCellSize[0]);
        int row = (int) (pos[1] / gridCellSize[1]);
        if (row >= 0 && row < visitCount.length && col >= 0 && col < visitCount[0].length) {
            visitCount[row][col] = Math.min(visitCount[row][col] + 1, Simulation.MAX_VISIT); // increment visit count for the cell where the vehicle is, and limit it to 2000 to avoid overflow
        }
    }

    // this function is used to change vehicle direction when it hits a side (based on worldSize * pix)
    public void position_Box() {
        if (pos[0] < 0) { // hit the left side
            vel[0] = Math.abs(vel[0]);
            pos[0] = pos[0] + vel[0];
        }
        if (pos[0] > Simulation.WORLD_SIZE[0] * Simulation.SCALE) { // hit the right side
            vel[0] = -Math.abs(vel[0]);
            pos[0] = pos[0] + vel[0];
        }
        if (pos[1] < 0) { // hit the top
            vel[1] = Math.abs(vel[1]);
            pos[1] = pos[1] + vel[1];
        }
        if (pos[1] > Simulation.WORLD_SIZE[1] * Simulation.SCALE) { // hit the bottom
            vel[1] = -Math.abs(vel[1]);
            pos[1] = pos[1] + vel[1];
        }
    }


}
