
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
        if (maxEvaluations < POP_SIZE) {
            throw new IllegalArgumentException(
                    "最大评价次数不能小于初始种群规模"
            );
        }
        this.maxEvaluations = maxEvaluations;
    }

    @Override
    public String getName() {
        return "GA";
    }

    // 个体及其目标函数值
    private static class Individual {

        double[] genes;
        double fitness;

        Individual(double[] genes, double fitness) {
            this.genes = genes;
            this.fitness = fitness;
        }
    }

    @Override
    public double[] optimize(Problem problem, long seed) {

        int dimension = problem.getDimension();
        double lowerb = problem.getLowerBound();
        double upb = problem.getUpperBound();

        Random random = new Random(seed);

        // 单个变量的变异概率
        double pMutation = 1.0 / dimension;

        double[] record = new double[maxEvaluations];

        int evaluated = 0;
        double best = Double.POSITIVE_INFINITY;

        // 初始化种群
        List<Individual> population = new ArrayList<>();

        for (int i = 0; i < POP_SIZE; i++) {

            double[] genes = new double[dimension];

            for (int j = 0; j < dimension; j++) {
                genes[j] = lowerb +
                        (upb - lowerb) * random.nextDouble();
            }

            double fitness = problem.evaluate(genes);

            population.add(new Individual(genes, fitness));

            if (fitness < best) {
                best = fitness;
            }

            record[evaluated] = best;
            evaluated++;
        }

        // 初始种群计为第1代
        int generation = 1;

        while (generation < MAX_GENERATIONS
                && evaluated < maxEvaluations) {

            List<Individual> offspring = new ArrayList<>();

            // 每代产生POP_SIZE个子代
            while (offspring.size() < POP_SIZE
                    && evaluated < maxEvaluations) {

                // 锦标赛选择两个父代
                Individual parent1 = tournament(population, random);
                Individual parent2 = tournament(population, random);

                double[] child1;
                double[] child2;

                // SBX交叉
                if (random.nextDouble() < P_CROSSOVER) {

                    double[][] children = simulatedBinaryCrossover(
                            parent1.genes,
                            parent2.genes,
                            lowerb,
                            upb,
                            random
                    );

                    child1 = children[0];
                    child2 = children[1];

                } else {
                    child1 = parent1.genes.clone();
                    child2 = parent2.genes.clone();
                }

                // 多项式变异
                polynomialMutation(
                        child1, lowerb, upb,
                        pMutation, random
                );

                polynomialMutation(
                        child2, lowerb, upb,
                        pMutation, random
                );

                // 评价第一个子代
                if (offspring.size() < POP_SIZE
                        && evaluated < maxEvaluations) {

                    double fitness1 = problem.evaluate(child1);

                    offspring.add(new Individual(child1, fitness1));

                    if (fitness1 < best) {
                        best = fitness1;
                    }

                    record[evaluated] = best;
                    evaluated++;
                }

                // 评价第二个子代
                if (offspring.size() < POP_SIZE
                        && evaluated < maxEvaluations) {

                    double fitness2 = problem.evaluate(child2);

                    offspring.add(new Individual(child2, fitness2));

                    if (fitness2 < best) {
                        best = fitness2;
                    }

                    record[evaluated] = best;
                    evaluated++;
                }
            }

            // 父代与子代合并
            List<Individual> pool = new ArrayList<>();

            pool.addAll(population);
            pool.addAll(offspring);

            // 按目标函数值从小到大排序
            pool.sort((a, b) ->
                    Double.compare(a.fitness, b.fitness));

            // 保留最优的POP_SIZE个个体
            population = new ArrayList<>(
                    pool.subList(0, Math.min(POP_SIZE, pool.size()))
            );

            generation++;
        }

        return record;
    }

    /**
     * 锦标赛选择
     */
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
     * 模拟二进制交叉（SBX）
     * 对两个父代的每个维度分别执行交叉操作。
     */
    private double[][] simulatedBinaryCrossover(
            double[] parent1,
            double[] parent2,
            double lowerb,
            double upb,
            Random random) {

        int dimension = parent1.length;

        double[] child1 = new double[dimension];
        double[] child2 = new double[dimension];

        double exponent = 1.0 / (ETA_C + 1.0);

        for (int j = 0; j < dimension; j++) {

            double x1 = parent1[j];
            double x2 = parent2[j];

            // 父代该维度相同，不进行交叉
            if (Math.abs(x1 - x2) < 1.0e-14) {
                child1[j] = x1;
                child2[j] = x2;
                continue;
            }

            // 将两个父代按从小到大排列
            double y1 = Math.min(x1, x2);
            double y2 = Math.max(x1, x2);

            double difference = Math.abs(x2 - x1);
            double rand = random.nextDouble();

            // 计算靠近下界一侧的beta
            double beta = 1.0 +
                    2.0 * (y1 - lowerb) / difference;

            double alpha = 2.0 -
                    Math.pow(beta, -(ETA_C + 1.0));

            double betaq;

            if (rand <= 1.0 / alpha) {
                betaq = Math.pow(rand * alpha, exponent);
            } else {
                betaq = Math.pow(
                        1.0 / (2.0 - rand * alpha),
                        exponent
                );
            }

            double c1 = 0.5 *
                    ((y1 + y2) - betaq * difference);

            // 计算靠近上界一侧的beta
            beta = 1.0 +
                    2.0 * (upb - y2) / difference;

            alpha = 2.0 -
                    Math.pow(beta, -(ETA_C + 1.0));

            if (rand <= 1.0 / alpha) {
                betaq = Math.pow(rand * alpha, exponent);
            } else {
                betaq = Math.pow(
                        1.0 / (2.0 - rand * alpha),
                        exponent
                );
            }

            double c2 = 0.5 *
                    ((y1 + y2) + betaq * difference);

            // 保证交叉结果在变量边界内
            c1 = Math.max(lowerb, Math.min(upb, c1));
            c2 = Math.max(lowerb, Math.min(upb, c2));

            // 随机交换两个子代对应维度的值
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
     * 多项式变异
     * 每个变量以pMutation的概率独立执行变异。
     */
    private void polynomialMutation(
            double[] genes,
            double lowerb,
            double upb,
            double pMutation,
            Random random) {

        double range = upb - lowerb;

        if (range <= 0.0) {
            return;
        }

        double exponent = 1.0 / (ETA_M + 1.0);

        for (int j = 0; j < genes.length; j++) {

            if (random.nextDouble() >= pMutation) {
                continue;
            }

            double y = genes[j];

            double delta1 = (y - lowerb) / range;
            double delta2 = (upb - y) / range;

            double rand = random.nextDouble();
            double deltaq;

            if (rand <= 0.5) {

                double xy = 1.0 - delta1;

                double value = 2.0 * rand
                        + (1.0 - 2.0 * rand)
                        * Math.pow(xy, ETA_M + 1.0);

                deltaq = Math.pow(value, exponent) - 1.0;

            } else {

                double xy = 1.0 - delta2;

                double value = 2.0 * (1.0 - rand)
                        + 2.0 * (rand - 0.5)
                        * Math.pow(xy, ETA_M + 1.0);

                deltaq = 1.0 - Math.pow(value, exponent);
            }

            y = y + deltaq * range;

            // 边界处理
            y = Math.max(lowerb, Math.min(upb, y));

            genes[j] = y;
        }
    }
}
