package Algorithm;

import Problem.Problem;

public interface Algorithm {

    String getName();

    /**
     *
     * @param problem 问题类
     * @param seed 随机种子
     * @return 返回最优结果
     */
    double[] optimize(Problem problem, long seed);
}
