package Algorithm;

import Problem.Problem;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GeneticAlgorithm implements Algorithm {

    private static final int POP_SIZE = 100;
    private static final int MAX_GENERATIONS = 100;

    private static final double P_CROSSOVER = 0.9;
    private static final double ETA_C = 20.0;
    private static final double ETA_M = 20.0;

    private static final int TOURNAMENT_SIZE = 3;

    private final int maxEvaluations;

    public GeneticAlgorithm(int maxEvaluations) {
        int maxBudget = POP_SIZE * MAX_GENERATIONS;

        if (maxEvaluations < POP_SIZE || maxEvaluations > maxBudget) {
            throw new IllegalArgumentException(
                    "评价次数应在初始种群规模与最大代数对应的预算范围内"
            );
        }

        this.maxEvaluations = maxEvaluations;
    }

    @Override
    public String getName() {
        return "GA";
    }

    private static class Individual {

        final double[] genes;
        final double fitness;

        Individual(double[] genes, double fitness) {
            this.genes = genes;
            this.fitness = fitness;
        }
    }

    @Override
    public double[] optimize(Problem problem, long seed) {

        int dimension = problem.getDimension();
        double lowerBound = problem.getLowerBound();
        double upperBound = problem.getUpperBound();

        Random random = new Random(seed);

        double pMutation = 1.0 / dimension;
        double[] record = new double[maxEvaluations];

        int evaluated = 0;
        double best = Double.POSITIVE_INFINITY;

        List<Individual> population = new ArrayList<>();

        // 初始化种群，初始种群计入评价预算
        for (int i = 0; i < POP_SIZE; i++) {

            double[] genes = new double[dimension];

            for (int j = 0; j < dimension; j++) {
                genes[j] = lowerBound
                        + (upperBound - lowerBound) * random.nextDouble();
            }

            double fitness = problem.evaluate(genes);
            population.add(new Individual(genes, fitness));

            if (fitness < best) {
                best = fitness;
            }

            record[evaluated] = best;
            evaluated++;
        }

        // 初始种群作为第1代
        int generation = 1;

        while (generation < MAX_GENERATIONS
                && evaluated < maxEvaluations) {

            List<Individual> offspring = new ArrayList<>();

            while (offspring.size() < POP_SIZE
                    && evaluated < maxEvaluations) {

                Individual parent1 = tournament(population, random);
                Individual parent2 = tournament(population, random);

                double[] child1;
                double[] child2;

                if (random.nextDouble() < P_CROSSOVER) {

                    double[][] children = simulatedBinaryCrossover(
                            parent1.genes,
                            parent2.genes,
                            lowerBound,
                            upperBound,
                            random
                    );

                    child1 = children[0];
                    child2 = children[1];

                } else {
                    child1 = parent1.genes.clone();
                    child2 = parent2.genes.clone();
                }

                polynomialMutation(
                        child1, lowerBound, upperBound,
                        pMutation, random
                );

                polynomialMutation(
                        child2, lowerBound, upperBound,
                        pMutation, random
                );

                if (evaluated < maxEvaluations
                        && offspring.size() < POP_SIZE) {

                    double fitness1 = problem.evaluate(child1);
                    offspring.add(new Individual(child1, fitness1));

                    if (fitness1 < best) {
                        best = fitness1;
                    }

                    record[evaluated] = best;
                    evaluated++;
                }

                if (evaluated < maxEvaluations
                        && offspring.size() < POP_SIZE) {

                    double fitness2 = problem.evaluate(child2);
                    offspring.add(new Individual(child2, fitness2));

                    if (fitness2 < best) {
                        best = fitness2;
                    }

                    record[evaluated] = best;
                    evaluated++;
                }
            }

            // 合并父代和子代，保留目标函数值较小的个体
            List<Individual> pool = new ArrayList<>();
            pool.addAll(population);
            pool.addAll(offspring);

            pool.sort((a, b) ->
                    Double.compare(a.fitness, b.fitness));

            population = new ArrayList<>(
                    pool.subList(0, Math.min(POP_SIZE, pool.size()))
            );

            generation++;
        }

        return record;
    }

    private Individual tournament(
            List<Individual> population,
            Random random) {

        Individual winner =
                population.get(random.nextInt(population.size()));

        for (int i = 1; i < TOURNAMENT_SIZE; i++) {

            Individual candidate =
                    population.get(random.nextInt(population.size()));

            if (candidate.fitness < winner.fitness) {
                winner = candidate;
            }
        }

        return winner;
    }

    /**
     * 模拟二进制交叉（SBX）。
     */
    private double[][] simulatedBinaryCrossover(
            double[] parent1,
            double[] parent2,
            double lowerBound,
            double upperBound,
            Random random) {

        int dimension = parent1.length;

        double[] child1 = new double[dimension];
        double[] child2 = new double[dimension];

        double exponent = 1.0 / (ETA_C + 1.0);

        for (int j = 0; j < dimension; j++) {

            double x1 = parent1[j];
            double x2 = parent2[j];

            if (Math.abs(x1 - x2) < 1.0e-14) {
                child1[j] = x1;
                child2[j] = x2;
                continue;
            }

            double y1 = Math.min(x1, x2);
            double y2 = Math.max(x1, x2);

            double difference = y2 - y1;

            double minDistance = Math.min(
                    y1 - lowerBound,
                    upperBound - y2
            );

            double beta = 1.0
                    + 2.0 * minDistance / difference;

            double alpha = 2.0
                    - Math.pow(beta, -(ETA_C + 1.0));

            double rand = random.nextDouble();
            double betaq;

            if (rand <= 1.0 / alpha) {
                betaq = Math.pow(rand * alpha, exponent);
            } else {
                betaq = Math.pow(
                        1.0 / (2.0 - rand * alpha),
                        exponent
                );
            }

            double c1 = 0.5 * (
                    y1 + y2 - betaq * difference
            );

            double c2 = 0.5 * (
                    y1 + y2 + betaq * difference
            );

            c1 = Math.max(lowerBound, Math.min(upperBound, c1));
            c2 = Math.max(lowerBound, Math.min(upperBound, c2));

            if (random.nextDouble() <= 0.5) {
                child1[j] = c2;
                child2[j] = c1;
            } else {
                child1[j] = c1;
                child2[j] = c2;
            }
        }

        return new double[][]{child1, child2};
    }

    /**
     * 多项式变异。
     */
    private void polynomialMutation(
            double[] genes,
            double lowerBound,
            double upperBound,
            double pMutation,
            Random random) {

        double range = upperBound - lowerBound;

        if (range <= 0.0) {
            return;
        }

        double exponent = 1.0 / (ETA_M + 1.0);

        for (int j = 0; j < genes.length; j++) {

            if (random.nextDouble() >= pMutation) {
                continue;
            }

            double y = genes[j];

            double minDistance = Math.min(
                    y - lowerBound,
                    upperBound - y
            );

            double delta = minDistance / range;

            double rand = random.nextDouble();
            double deltaq;

            if (rand <= 0.5) {

                double xy = 1.0 - delta;

                double value = 2.0 * rand
                        + (1.0 - 2.0 * rand)
                        * Math.pow(xy, ETA_M + 1.0);

                deltaq = Math.pow(value, exponent) - 1.0;

            } else {

                double xy = 1.0 - delta;

                double value = 2.0 * (1.0 - rand)
                        + 2.0 * (rand - 0.5)
                        * Math.pow(xy, ETA_M + 1.0);

                deltaq = 1.0 - Math.pow(value, exponent);
            }

            y += deltaq * range;

            y = Math.max(lowerBound, Math.min(upperBound, y));
            genes[j] = y;
        }
    }
}