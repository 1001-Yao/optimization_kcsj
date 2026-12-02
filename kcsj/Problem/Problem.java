package Problem;

/**
 * 根据要求将各个问题的所需参数封装为接口，以便直接“问题类”直接实现
 */
public interface Problem {

    //维度
    int getDimension();
    //上下界
    double getLowerBound();

    double getUpperBound();

    String getName();

    //每个问题的公式/计算/前向传播
    double evaluate(double[] x);
}