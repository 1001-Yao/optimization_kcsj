package Problem;

/**
 * 根据要求将各个问题的所需参数封装为接口，以便直接“问题类”直接实现
 */
public interface Problem {

    int getDimension();

    double getLowerBound();

    double getUpperBound();

    String getName();

    double evaluate(double[] x);
}