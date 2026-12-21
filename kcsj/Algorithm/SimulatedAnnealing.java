package Algorithm;

import Problem.Problem;

import java.util.Random;

public class SimulatedAnnealing implements Algorithm {

    private static final double T0 = 100.0;
    private static final double COOLING_FACTOR = 0.999;

    private final int maxEvaluations;

    public SimulatedAnnealing(int maxEvaluations) {
        if (maxEvaluations <= 0) {
            throw new IllegalArgumentException("最大评价次数必须大于0");
        }
        this.maxEvaluations = maxEvaluations;
    }

    @Override
    public String getName() {
        return "SA";
    }

    @Override
    public double[] optimize(Problem problem, long seed) {
        int dimension = problem.getDimension();
        double lowerBound = problem.getLowerBound();
        double upperBound = problem.getUpperBound();
        Random random = new Random(seed);

        double radius = 0.01 * Math.sqrt(dimension) * (upperBound - lowerBound);
        double[] record = new double[maxEvaluations];
        double[] currentX = new double[dimension];

        for (int i = 0; i < dimension; i++) {
            currentX[i] = lowerBound + (upperBound - lowerBound) * random.nextDouble();
        }

        double currentY = problem.evaluate(currentX);
        double bestY = currentY;
        record[0] = bestY;

        for (int t = 1; t < maxEvaluations; t++) {
            double[] candidate = NeighborhoodSampler.sample(
                    currentX, radius, lowerBound, upperBound, random
            );
            double candidateY = problem.evaluate(candidate);
            double temperature = T0 * Math.pow(COOLING_FACTOR, t);
            double delta = candidateY - currentY;

            boolean accept;
            if (delta < 0.0) {
                accept = true;
            } else {
                double z = delta / temperature;
                double expValue = Math.exp(-z);
                double probability = expValue / (1.0 + expValue);
                accept = random.nextDouble() < probability;
            }

            if (accept) {
                currentX = candidate;
                currentY = candidateY;
            }

            if (candidateY < bestY) {
                bestY = candidateY;
            }

            record[t] = bestY;
        }

        return record;
    }
}
