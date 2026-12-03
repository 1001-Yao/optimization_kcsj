package Algorithm;

import Problem.Problem;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//基于种群
public class GeneticAlgorithm implements Algorithm {

    private static final int POP_SIZE = 50;
    private static final double P_CROSSOVER = 0.8;//交叉概率
    private static final double P_MUTATION = 0.1;//变异概率
    private static final int TOURNAMENT_SIZE = 3;//锦标赛选择规模

    private static final double MUTATION_SCALE = 0.1;

    private final int maxEvaluations;

    public GeneticAlgorithm(int maxEvaluations) {
        this.maxEvaluations = maxEvaluations;
    }

    @Override
    public String getName() {
        return "GA";
    }

    private static final class Individual {
        final double[] genes;
        final double fitness;

        Individual(double[] genes, double fitness) {
            this.genes = genes;
            this.fitness = fitness;
        }
    }

    @Override
    public double[] optimize(Problem problem, long seed) {
        int dimension=problem.getDimension();
        double upb=problem.getUpperBound();
        double lowerb=problem.getLowerBound();
        Random random=new Random(seed);

        double[] record = new double[maxEvaluations];
        int evaluated = 0;//评价次数
        double best = Double.POSITIVE_INFINITY;

        // 初始化种群：随机生成 POP_SIZE 个个体并评价
        List<Individual> population = new ArrayList<>(POP_SIZE);

        while (population.size() < POP_SIZE && evaluated < maxEvaluations) {
            double[] genes = new double[dimension];
            for (int i = 0; i < dimension; i++) {
                genes[i] = lowerb + (upb - lowerb) * random.nextDouble();
            }
            double genes_y = problem.evaluate(genes);
            population.add(new Individual(genes, genes_y));
            if (genes_y < best) {
                best = genes_y;
            }
            record[evaluated++] = best;
        }

        while (evaluated < maxEvaluations) {
            // 亲代选择(锦标赛) -> 交叉 -> 变异，然后产生一批子代
            List<Individual> offspring = new ArrayList<>(POP_SIZE);

            while (offspring.size() < POP_SIZE && evaluated < maxEvaluations) {
                Individual p1 = tournament(population, random);
                Individual p2 = tournament(population, random);

                double[] child;
                if (random.nextDouble() < P_CROSSOVER) {
                    child = new double[dimension];
                    for (int i = 0; i < dimension; i++) {
                        double w = random.nextDouble();
                        child[i] = w * p1.genes[i] + (1.0 - w) * p2.genes[i];
                    }
                } else {
                    child = p1.genes.clone();
                }

                for (int i = 0; i < dimension; i++) {
                    if (random.nextDouble() < P_MUTATION) {
                        child[i] += random.nextGaussian() * (upb - lowerb) * MUTATION_SCALE;
                    }
                    if (child[i] < lowerb) {
                        child[i] = lowerb;
                    } else if (child[i] > upb) {
                        child[i] = upb;
                    }
                }

                double f = problem.evaluate(child);
                offspring.add(new Individual(child, f));
                if (f < best) {
                    best = f;
                }
                record[evaluated++] = best;
            }

            // 环境选择(贪心算法选)
            List<Individual> pool = new ArrayList<>(population.size() + offspring.size());
            pool.addAll(population);
            pool.addAll(offspring);
            pool.sort((a, b) -> Double.compare(a.fitness, b.fitness));
            population = new ArrayList<>
                    (pool.subList(0, Math.min(POP_SIZE, pool.size())));
        }
        return record;
    }

    // 抽离出来 ：锦标赛选择：随机抽 TOURNAMENT_SIZE 个并返回其中最优者作为父代
    private Individual tournament(List<Individual> population, Random random) {

        Individual winner = population.get(random.nextInt(population.size()));
        for (int i = 1; i < TOURNAMENT_SIZE; i++) {
            Individual candidate = population.get(random.nextInt(population.size()));
            if (candidate.fitness < winner.fitness) {
                winner = candidate;
            }
        }
        return winner;
    }
}
