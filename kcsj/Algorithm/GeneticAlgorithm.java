
package Algorithm;

import Problem.Problem;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//基于种群的遗传算法
public class GeneticAlgorithm implements Algorithm {

    private static final int POP_SIZE = 50;
    private static final double P_CROSSOVER = 0.8; //交叉概率
    private static final double P_MUTATION = 0.1; //变异概率
    private static final int TOURNAMENT_SIZE = 3; //锦标赛选择规模
    private static final double MUTATION_SCALE = 0.1;

    private final int maxEvaluations;

    public GeneticAlgorithm(int maxEvaluations) {
        this.maxEvaluations = maxEvaluations;
    }

    @Override
    public String getName() {
        return "GA";
    }

    //保存个体及其适应度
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

        //获取问题的维度和搜索范围
        int dimension = problem.getDimension();
        double upb = problem.getUpperBound();
        double lowerb = problem.getLowerBound();

        Random random = new Random(seed);

        double[] record = new double[maxEvaluations];
        int evaluated = 0;
        double best = Double.POSITIVE_INFINITY;

        //初始化种群
        List<Individual> population = new ArrayList<>();

        while (population.size() < POP_SIZE && evaluated < maxEvaluations) {

            double[] genes = new double[dimension];

            for (int i = 0; i < dimension; i++) {
                genes[i] = lowerb + (upb - lowerb) * random.nextDouble();
            }

            double y = problem.evaluate(genes);
            population.add(new Individual(genes, y));

            if (y < best) {
                best = y;
            }

            record[evaluated] = best;
            evaluated++;
        }

        //不断产生新一代种群
        while (evaluated < maxEvaluations) {

            List<Individual> offspring = new ArrayList<>();

            while (offspring.size() < POP_SIZE && evaluated < maxEvaluations) {

                //锦标赛选择两个父代
                Individual p1 = tournament(population, random);
                Individual p2 = tournament(population, random);

                double[] child = new double[dimension];

                //交叉操作
                if (random.nextDouble() < P_CROSSOVER) {

                    for (int i = 0; i < dimension; i++) {
                        double w = random.nextDouble();
                        child[i] = w * p1.genes[i] + (1.0 - w) * p2.genes[i];
                    }

                } else {
                    child = p1.genes.clone();
                }

                //变异操作
                for (int i = 0; i < dimension; i++) {

                    if (random.nextDouble() < P_MUTATION) {
                        child[i] += random.nextGaussian()
                                * (upb - lowerb) * MUTATION_SCALE;
                    }

                    //限制变量在搜索范围内
                    if (child[i] < lowerb) {
                        child[i] = lowerb;
                    } else if (child[i] > upb) {
                        child[i] = upb;
                    }
                }

                //计算子代的适应度
                double y = problem.evaluate(child);
                offspring.add(new Individual(child, y));

                if (y < best) {
                    best = y;
                }

                record[evaluated] = best;
                evaluated++;
            }

            //将父代和子代放在一起，选择较好的个体进入下一代
            List<Individual> pool = new ArrayList<>();

            pool.addAll(population);
            pool.addAll(offspring);

            pool.sort((a, b) -> Double.compare(a.fitness, b.fitness));

            population = new ArrayList<>(
                    pool.subList(0, Math.min(POP_SIZE, pool.size()))
            );
        }

        return record;
    }

    //锦标赛选择，返回随机选出的几个个体中最好的一个
    private Individual tournament(List<Individual> population, Random random) {

        Individual winner = population.get(random.nextInt(population.size()));

        for (int i = 1; i < TOURNAMENT_SIZE; i++) {

            Individual candidate =
                    population.get(random.nextInt(population.size()));

            if (candidate.fitness < winner.fitness) {
                winner = candidate;
            }
        }

        return winner;
    }
}
