package Algorithm;

import Problem.Problem;

import java.util.Random;

public class RandomSearch implements Algorithm{

    //最大目标函数迭代次数:10000
    private final int maxEvaluations;

    public RandomSearch(int maxEvaluations) {
        this.maxEvaluations = maxEvaluations;
    }

    @Override
    public String getName() {
        return "RandomSearch";
    }

    @Override
    public double[] optimize(Problem problem, long seed) {
        //先获取优化问题的参数并构建
        int dimension=problem.getDimension();
        double upb=problem.getUpperBound();
        double lowerb=problem.getLowerBound();
        Random random=new Random(seed);
        double bestY=Double.POSITIVE_INFINITY;

        //用数组来模拟一个向量
        double[] x=new double[dimension];
        //记录每一次的计算
        double[] record =new double[maxEvaluations];

        for(int t=0;t<maxEvaluations;t++){
            //反向归一化
            for(int i=0;i<dimension;i++){
                x[i]=lowerb+(upb-lowerb)*random.nextDouble();
            }
            double y=problem.evaluate(x);
            if(y<bestY){
                bestY=y;
            }
            record[t]=bestY;
        }
        return record;
    }
}
