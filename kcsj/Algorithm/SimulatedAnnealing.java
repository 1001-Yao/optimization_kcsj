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
        double lowerb = problem.getLowerBound();
        double upb = problem.getUpperBound();

        Random random = new Random(seed);

        double radius = 0.01 * Math.sqrt(dimension) * (upb - lowerb);
        double[] record = new double[maxEvaluations];

        // 随机生成初始解，并计入评价次数
        double[] currentX = new double[dimension];

        for (int i = 0; i < dimension; i++) {
            currentX[i] = lowerb + (upb - lowerb) * random.nextDouble();
        }

        double currentY = problem.evaluate(currentX);
        double bestY = currentY;

        record[0] = bestY;

        for (int t = 1; t < maxEvaluations; t++) {

            double[] candidate = NeighborhoodSampler.sample(
                    currentX, radius, lowerb, upb, random
            );

            double candidateY = problem.evaluate(candidate);

            double temperature = T0 * Math.pow(COOLING_FACTOR, t);
            double delta = candidateY - currentY;

            boolean accept;

            if (delta < 0.0) {
                accept = true;
            } else {
                double z = delta / temperature;
                double probability;

                // 避免直接计算 exp(z) 时出现数值溢出
                if (z >= 0.0) {
                    double expValue = Math.exp(-z);
                    probability = expValue / (1.0 + expValue);
                } else {
                    probability = 1.0 / (1.0 + Math.exp(z));
                }

                accept = random.nextDouble() < probability;
            }

            if (accept) {
                currentX = candidate;
                currentY = candidateY;
            }

            // 历史最优值不受当前解是否接受的影响
            if (candidateY < bestY) {
                bestY = candidateY;
            }

            record[t] = bestY;
        }

        return record;
    }
}