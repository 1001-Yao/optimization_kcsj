package Algorithm;

import java.util.Random;

final class NeighborhoodSampler {

    private NeighborhoodSampler() {
    }

    static double[] sample(double[] center, double radius,
                           double lowerBound, double upperBound,
                           Random random) {

        int dimension = center.length;

        while (true) {
            double[] direction = new double[dimension];
            double normSquared = 0.0;

            for (int i = 0; i < dimension; i++) {
                direction[i] = random.nextGaussian();
                normSquared += direction[i] * direction[i];
            }

            double norm = Math.sqrt(normSquared);
            if (norm == 0.0) {
                continue;
            }

            for (int i = 0; i < dimension; i++) {
                direction[i] /= norm;
            }

            // 球内均匀采样：rho = r * U^(1/d)
            double distance = radius
                    * Math.pow(random.nextDouble(), 1.0 / dimension);

            double[] candidate = new double[dimension];
            boolean inside = true;

            for (int i = 0; i < dimension; i++) {
                candidate[i] = center[i] + distance * direction[i];

                if (candidate[i] < lowerBound
                        || candidate[i] > upperBound) {
                    inside = false;
                    break;
                }
            }

            if (inside) {
                return candidate;
            }
        }
    }
}