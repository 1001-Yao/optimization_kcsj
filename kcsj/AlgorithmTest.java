import Algorithm.Algorithm;
import Algorithm.GeneticAlgorithm;
import Algorithm.RandomSearch;
import Algorithm.SimulatedAnnealing;
import Problem.Problem;

/**
 * 三种优化算法的快速冒烟测试。
 * 将本文件放在项目根目录（与 Main.java 同级），确保 Algorithm、Problem 包可见，
 * 然后编译运行：javac -encoding UTF-8 -cp . AlgorithmTest.java
 *             java -cp . AlgorithmTest
 *
 * 本测试使用 Sphere 函数，不执行正式的 10 个问题 × 100 次重复实验。
 */
public class AlgorithmTest {

    private static final int DIMENSION = 10;
    private static final int EVALUATIONS = 500;
    private static final long SEED = 20261220L;
    private static final double LOWER = -5.12;
    private static final double UPPER = 5.12;

    public static void main(String[] args) {
        Problem problem = new SphereProblem(DIMENSION, LOWER, UPPER);

        Algorithm[] algorithms = {
                new RandomSearch(EVALUATIONS),
                new SimulatedAnnealing(EVALUATIONS),
                new GeneticAlgorithm(EVALUATIONS)
        };

        System.out.println("========== 算法快速测试 ==========");
        System.out.println("函数：Sphere，维度：" + DIMENSION
                + "，评价次数：" + EVALUATIONS);

        for (Algorithm algorithm : algorithms) {
            testAlgorithm(algorithm, problem);
        }

        System.out.println("========== 测试结束 ==========");
    }

    private static void testAlgorithm(Algorithm algorithm, Problem problem) {
        double[] curve = algorithm.optimize(problem, SEED);

        // 1. 检查返回数组长度
        if (curve == null || curve.length != EVALUATIONS) {
            throw new AssertionError(algorithm.getName()
                    + "：收敛曲线长度错误，应为 " + EVALUATIONS);
        }

        // 2. 检查每个记录值是否有限，且 best-so-far 曲线不能上升
        for (int i = 0; i < curve.length; i++) {
            if (Double.isNaN(curve[i]) || Double.isInfinite(curve[i])) {
                throw new AssertionError(algorithm.getName()
                        + "：第 " + (i + 1) + " 次评价出现非有限值");
            }
            if (i > 0 && curve[i] > curve[i - 1] + 1.0e-12) {
                throw new AssertionError(algorithm.getName()
                        + "：best-so-far 曲线在第 " + (i + 1) + " 次评价发生上升");
            }
        }

        // 3. 相同随机种子应得到相同结果，检查随机数种子是否生效
        double[] repeated = algorithm.optimize(problem, SEED);
        for (int i = 0; i < curve.length; i++) {
            if (Math.abs(curve[i] - repeated[i]) > 1.0e-12) {
                throw new AssertionError(algorithm.getName()
                        + "：相同随机种子下结果不一致");
            }
        }

        System.out.printf("[通过] %-3s | 初始记录: %.6e | 最终最优值: %.6e | 记录数: %d%n",
                algorithm.getName(), curve[0], curve[curve.length - 1], curve.length);
    }

    /** Sphere：f(x) = sum(x_i^2)，理论最优值为 0。 */
    private static class SphereProblem implements Problem {
        private final int dimension;
        private final double lowerBound;
        private final double upperBound;

        SphereProblem(int dimension, double lowerBound, double upperBound) {
            this.dimension = dimension;
            this.lowerBound = lowerBound;
            this.upperBound = upperBound;
        }

        @Override
        public int getDimension() {
            return dimension;
        }

        @Override
        public double getLowerBound() {
            return lowerBound;
        }

        @Override
        public double getUpperBound() {
            return upperBound;
        }

        @Override
        public String getName() {
            return "Sphere";
        }

        @Override
        public double evaluate(double[] x) {
            double sum = 0.0;
            for (double value : x) {
                sum += value * value;
            }
            return sum;
        }
    }
}
