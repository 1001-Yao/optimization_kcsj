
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

            double[] candidate = generatePointInBall(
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

    /**
     * 以center为球心，在指定半径的球内生成均匀随机点。
     * 超出搜索边界时重新生成。
     */
    private double[] generatePointInBall(
            double[] center,
            double radius,
            double lowerb,
            double upb,
            Random random) {

        int dimension = center.length;

        while (true) {

            double[] direction = new double[dimension];
            double normSquared = 0.0;

            // 生成随机方向
            for (int j = 0; j < dimension; j++) {
                direction[j] = random.nextGaussian();
                normSquared += direction[j] * direction[j];
            }

            double norm = Math.sqrt(normSquared);

            // 避免出现零向量
            if (norm == 0.0) {
                continue;
            }

            // 归一化方向向量
            for (int j = 0; j < dimension; j++) {
                direction[j] /= norm;
            }

            // 在球内均匀生成半径长度
            double distance = radius *
                    Math.pow(random.nextDouble(), 1.0 / dimension);

            double[] candidate = new double[dimension];
            boolean feasible = true;

            // 生成候选点并检查边界
            for (int j = 0; j < dimension; j++) {

                candidate[j] = center[j] + distance * direction[j];

                if (candidate[j] < lowerb || candidate[j] > upb) {
                    feasible = false;
                    break;
                }
            }

            // 只返回同时满足球形邻域和搜索边界的点
            if (feasible) {
                return candidate;
            }
        }
    }
}
