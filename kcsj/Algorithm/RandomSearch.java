
package Algorithm;

import Problem.Problem;

import java.util.Random;

public class RandomSearch implements Algorithm {

    // 最大目标函数评价次数
    private final int maxEvaluations;

    public RandomSearch(int maxEvaluations) {
        if (maxEvaluations <= 0) {
            throw new IllegalArgumentException("最大评价次数必须大于0");
        }
        this.maxEvaluations = maxEvaluations;
    }

    @Override
    public String getName() {
        return "RS";
    }

    @Override
    public double[] optimize(Problem problem, long seed) {

        int dimension = problem.getDimension();
        double lowerb = problem.getLowerBound();
        double upb = problem.getUpperBound();

        Random random = new Random(seed);

        // 计算球形邻域半径
        double radius = 0.01 * Math.sqrt(dimension) * (upb - lowerb);

        // 保存每次评价后的历史最优值
        double[] record = new double[maxEvaluations];

        // 随机生成初始解
        double[] bestX = new double[dimension];

        for (int j = 0; j < dimension; j++) {
            bestX[j] = lowerb + (upb - lowerb) * random.nextDouble();
        }

        // 评价初始解
        double bestY = problem.evaluate(bestX);
        record[0] = bestY;

        // 后续在当前最优解的邻域内搜索
        for (int t = 1; t < maxEvaluations; t++) {

            double[] candidate = NeighborhoodSampler.sample(
                    bestX, radius, lowerb, upb, random
            );

            double candidateY = problem.evaluate(candidate);

            // 只接受更优的候选解
            if (candidateY < bestY) {
                bestY = candidateY;
                bestX = candidate;
            }

            // 记录当前历史最优值
            record[t] = bestY;
        }

        return record;
    }

  }
