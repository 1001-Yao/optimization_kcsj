package Algorithm;

import Problem.Problem;

public interface Algorithm {

    String getName();

    double[] optimize(Problem problem, long seed);
}
