
import Algorithm.Algorithm;
import Algorithm.GeneticAlgorithm;
import Algorithm.RandomSearch;
import Algorithm.SimulatedAnnealing;
import Problem.*;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class Main {

    private static final int DIMENSION = 100;
    private static final int MAX_EVALUATIONS = 10000;
    private static final int REPEATS = 100;

    public static void main(String[] args) {

        // 设置随机种子，方便重复实验
        long baseSeed = Long.getLong("seed", 20240101L);

        // 测试函数
        Problem[] problems = {
                new SumSquares(DIMENSION),
                new Rosenbrock(DIMENSION),
                new DixonPrice(DIMENSION),
                new Ackley(DIMENSION),
                new Rastrigin(DIMENSION),
                new Griewank(DIMENSION),
                new Levy(DIMENSION),
                new Michalewicz(DIMENSION),
                new Schwefel(DIMENSION),
                new StyblinskiTang(DIMENSION)
        };

        // 对比的三种算法
        Algorithm[] algorithms = {
                new RandomSearch(MAX_EVALUATIONS),
                new SimulatedAnnealing(MAX_EVALUATIONS),
                new GeneticAlgorithm(MAX_EVALUATIONS)
        };

        try (BufferedWriter summary =
                     new BufferedWriter(new FileWriter("summary.csv"))) {

            summary.write("problem,algorithm,best,mean,worst,variance,std,seconds");
            summary.newLine();

            // 依次运行每个测试函数和算法
            for (Problem problem : problems) {
                for (Algorithm algorithm : algorithms) {
                    runOne(problem, algorithm, baseSeed, summary);
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println("实验结束，结果已保存到 CSV 文件中。");
    }

    // 运行一个测试函数和一种算法
    private static void runOne(Problem problem, Algorithm algorithm,
                               long baseSeed, BufferedWriter summary)
            throws IOException {

        String name = problem.getName() + "_" + algorithm.getName();

        // 保存每次实验的最终结果
        double[] finalResults = new double[REPEATS];

        // 用来统计每个评价次数对应的平均值、最小值和最大值
        double[] sum = new double[MAX_EVALUATIONS];
        double[] min = new double[MAX_EVALUATIONS];
        double[] max = new double[MAX_EVALUATIONS];

        Arrays.fill(min, Double.POSITIVE_INFINITY);
        Arrays.fill(max, Double.NEGATIVE_INFINITY);

        long startTime = System.currentTimeMillis();

        // 保存100次实验的原始收敛曲线
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(name + ".csv"))) {

            for (int r = 0; r < REPEATS; r++) {

                // 每次实验使用不同的随机种子
                double seed = baseSeed * 1000003L + r;
                double[] curve = algorithm.optimize(problem, (long) seed);

                finalResults[r] = curve[MAX_EVALUATIONS - 1];

                StringBuilder line = new StringBuilder();

                for (int i = 0; i < MAX_EVALUATIONS; i++) {

                    if (i > 0) {
                        line.append(",");
                    }

                    line.append(curve[i]);

                    sum[i] += curve[i];

                    if (curve[i] < min[i]) {
                        min[i] = curve[i];
                    }

                    if (curve[i] > max[i]) {
                        max[i] = curve[i];
                    }
                }

                writer.write(line.toString());
                writer.newLine();
            }
        }

        // 保存平均收敛曲线以及每个位置的最小值和最大值
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(name + "_curves.csv"))) {

            writer.write("evaluation,mean,min,max");
            writer.newLine();

            for (int i = 0; i < MAX_EVALUATIONS; i++) {

                double mean = sum[i] / REPEATS;

                writer.write(String.format(Locale.US,
                        "%d,%.6e,%.6e,%.6e",
                        i + 1, mean, min[i], max[i]));

                writer.newLine();
            }
        }

        double seconds =
                (System.currentTimeMillis() - startTime) / 1000.0;

        // 统计最终结果
        double best = Double.POSITIVE_INFINITY;
        double worst = Double.NEGATIVE_INFINITY;
        double total = 0.0;

        for (double value : finalResults) {

            total += value;

            if (value < best) {
                best = value;
            }

            if (value > worst) {
                worst = value;
            }
        }

        double mean = total / REPEATS;

        // 计算方差和标准差
        double varianceSum = 0.0;

        for (double value : finalResults) {
            varianceSum += (value - mean) * (value - mean);
        }

        double variance = varianceSum / REPEATS;
        double std = Math.sqrt(variance);

        // 将统计结果写入汇总文件
        summary.write(String.format(Locale.US,
                "%s,%s,%.6e,%.6e,%.6e,%.6e,%.6e,%.2f",
                problem.getName(), algorithm.getName(),
                best, mean, worst, variance, std, seconds));

        summary.newLine();
        summary.flush();

        System.out.printf(Locale.US,
                "%-16s %-3s best=%.6e mean=%.6e var=%.6e %8.1fs%n",
                problem.getName(), algorithm.getName(),
                best, mean, variance, seconds);
    }
}
