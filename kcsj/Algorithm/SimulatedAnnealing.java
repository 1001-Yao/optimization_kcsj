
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

        // 球形邻域半径
        double radius = 0.01 * Math.sqrt(dimension) * (upb - lowerb);

        double[] record = new double[maxEvaluations];

        // 随机生成初始搜索点
        double[] currentX = new double[dimension];

        for (int j = 0; j < dimension; j++) {
            currentX[j] = lowerb + (upb - lowerb) * random.nextDouble();
        }

        // 当前搜索状态的目标函数值
        double currentY = problem.evaluate(currentX);

        // 单独保存历史最优解
        double[] bestX = currentX.clone();
        double bestY = currentY;

        record[0] = bestY;

        // 从第1次邻域搜索开始
        for (int t = 1; t < maxEvaluations; t++) {

            // 以当前搜索点为中心产生候选点
            double[] candidate = generatePointInBall(
                    currentX, radius, lowerb, upb, random
            );

            double candidateY = problem.evaluate(candidate);

            // 当前迭代对应的温度
            double temperature = T0 *
                    Math.pow(COOLING_FACTOR, t);

            // 使用当前搜索状态计算目标函数差值
            double delta = candidateY - currentY;

            boolean accept;

            // 更优解直接接受
            if (delta < 0.0) {
                accept = true;
            } else {
                // Logistic接受概率，采用数值稳定的计算方式
                double z = delta / temperature;
                double probability;

                if (z >= 0.0) {
                    double expValue = Math.exp(-z);
                    probability = expValue / (1.0 + expValue);
                } else {
                    probability = 1.0 / (1.0 + Math.exp(z));
                }

                accept = random.nextDouble() < probability;
            }

            // 更新当前搜索状态
            if (accept) {
                currentX = candidate;
                currentY = candidateY;
            }

            // 无论候选解是否被接受，都检查历史最优值
            if (candidateY < bestY) {
                bestY = candidateY;
                bestX = candidate.clone();
            }

            // 记录历史最优值
            record[t] = bestY;
        }

        return record;
    }

    /**
     * 在以center为球心、radius为半径的球内均匀生成随机点。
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

            if (norm == 0.0) {
                continue;
            }

            // 归一化方向向量
            for (int j = 0; j < dimension; j++) {
                direction[j] /= norm;
            }

            // 在球体内部均匀生成距离
            double distance = radius *
                    Math.pow(random.nextDouble(), 1.0 / dimension);

            double[] candidate = new double[dimension];
            boolean feasible = true;

            for (int j = 0; j < dimension; j++) {

                candidate[j] = center[j] + distance * direction[j];

                if (candidate[j] < lowerb || candidate[j] > upb) {
                    feasible = false;
                    break;
                }
            }

            if (feasible) {
                return candidate;
            }
        }
    }
}
