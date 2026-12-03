package Algorithm;

import Problem.Problem;

import java.util.Random;

public class SimulatedAnnealing implements Algorithm{

    private static final double T0=1000.0;
    private static final double T_MIN=1.0e-5;

    private  static final double STEP_SCALE=0.1;

    private final int maxEvaluations;

    public SimulatedAnnealing(int maxEvaluations) {
        this.maxEvaluations = maxEvaluations;
    }

    @Override
    public String getName() {
        return "SimulatedAnnealing";
    }

    @Override
    public double[] optimize(Problem problem, long seed) {
        //先获取优化问题的参数并构建
        int dimension=problem.getDimension();
        double upb=problem.getUpperBound();
        double lowerb=problem.getLowerBound();
        Random random=new Random(seed);


        //用数组来模拟一个向量
        double[] current_x =new double[dimension];
        //记录每一次的计算
        double[] record =new double[maxEvaluations];

        //初始化第一步
        for(int i=0;i<dimension;i++){
            current_x[i]=lowerb+(upb-lowerb)*random.nextDouble();
        }

        double current_y=problem.evaluate(current_x);
        double best_y=current_y;
        record[0]=best_y;

        double alpha=Math.pow(T_MIN/T0,1.0/maxEvaluations);// maxEvaluations 步内，正好从 T0 平滑降到 T_MIN
        double tempter=T0;

        for(int t=1;t<maxEvaluations;t++) {
            double[] next = new double[dimension];
            for (int i = 0; i < dimension; i++) {
                next[i] = current_x[i] + random.nextGaussian() * tempter * STEP_SCALE;//前期温度越高，步子越大自适应步长
                if (next[i] < lowerb) {
                    next[i] = lowerb;
                } else if (next[i] > upb) {
                    next[i] = upb;
                }
            }

            double next_y = problem.evaluate(next);

            double delta = next_y - current_y;


            // 老师的 logistic 接受概率：p = 1 / (1 + exp(delta / temp))
            // delta<0（新解更好）时 p>0.5，delta>0（新解更差）时 p<0.5
            double p = 1.0 / (1.0 + Math.exp(delta / tempter));
            if (random.nextDouble() < p) {
                current_x = next;
                current_y = next_y;

                if (current_y < best_y) {
                    best_y = current_y;
                }
            }

            record[t] = best_y;
            tempter *= alpha;//降温
        }


        return record;
    }
}


