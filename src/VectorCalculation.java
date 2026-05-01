
public class VectorCalculation {
    static double truncate(double x, double y) {
        if (y < 0)
            System.out.println("Error while truncating");
        if (x > 0)
            return Math.min(x, y);
        else
            return Math.max(x, -y);
    }

    static double[] normalize(double[] x) {
        // normalise vector = transform vector in unit vector (norm = 1), by keeping its direction
        // (3 ; 4) -> norm = sqrt(3^2 + 4^2) = sqrt(25) = 5 -> normalise = (3 ; 4) / 5 -> (3/5 ; 4/5) = (0.6 ; 0.8)
        double[] res = new double[2];
        double norm = Math.sqrt(Math.pow(x[0], 2) + Math.pow(x[1], 2));
        res[0] = x[0];
        res[1] = x[1];
        if (norm > 1e-8) {
            res[0] = x[0] / norm;
            res[1] = x[1] / norm;
        }

        return res;
    }

    static double[] truncate(double[] x, double y) {
        if (y < 0)
            System.out.println("Error while truncating");
        double[] res = normalize(x);
        res[0] = res[0] * truncate(length(x), y);
        res[1] = res[1] * truncate(length(x), y);
        return res;
    }

    static double length(double[] x) {
        return Math.sqrt(Math.pow(x[0], 2) + Math.pow(x[1], 2));
    }

    static double angle(double[] v1) {
        double[] k = new double[2];
        double teta;

        k[0] = 1;
        k[1] = 0;
        teta = angle(k, v1);
        if (v1[1] < 0)
            teta = 2 * Math.PI - teta;
        return teta;
    }

    static double angle(double[] v1, double[] v2) {
        double norm_v1 = Math.sqrt(Math.pow(v1[0], 2) + Math.pow(v1[1], 2));
        double norm_v2 = Math.sqrt(Math.pow(v2[0], 2) + Math.pow(v2[1], 2));
        double angleRad;
        double skalPro;

        if (norm_v1 == 0 || norm_v2 == 0) {
            angleRad = 0;
        } else {
            skalPro = (v1[0] * v2[0]) + (v1[1] * v2[1]);
            angleRad = skalPro / (norm_v1 * norm_v2);
            if (angleRad > 1)
                angleRad = 1;
            if (angleRad < -1)
                angleRad = -1;
            angleRad = Math.acos(angleRad);
        }
        return angleRad;
    }

}
