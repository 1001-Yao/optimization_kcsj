import Algorithm.Algorithm;
import Algorithm.GeneticAlgorithm;
import Algorithm.RandomSearch;
import Algorithm.SimulatedAnnealing;
import Problem.*;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class Main {

    private static final int DIMENSION = 100;
    private static final int MAX_EVALUATIONS = 10000;
    private static final int REPEATS = 100;
    private static final String OUTPUT_DIR = "results";

    public static void main(String[] args) {
        long baseSeed = Long.getLong("seed", 20240101L);
        File folder = new File(OUTPUT_DIR);

        if (!folder.exists()) {
            folder.mkdirs();
        }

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

        Algorithm[] algorithms = {
                new RandomSearch(MAX_EVALUATIONS),
                new SimulatedAnnealing(MAX_EVALUATIONS),
                new GeneticAlgorithm(MAX_EVALUATIONS)
        };

        try (BufferedWriter summary = new BufferedWriter(
                new FileWriter(OUTPUT_DIR + File.separator + "summary.csv"))) {
            summary.write("problem,algorithm,best,mean,worst,variance,std,seconds");
            summary.newLine();

            for (Problem problem : problems) {
                for (Algorithm algorithm : algorithms) {
                    runOne(problem, algorithm, baseSeed, summary);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println("实验结束，结果保存在 " + OUTPUT_DIR + " 文件夹中。");
    }

    private static void runOne(Problem problem, Algorithm algorithm, long baseSeed,
                               BufferedWriter summary) throws IOException {
        String name = problem.getName() + "_" + algorithm.getName();
        double[] finalResults = new double[REPEATS];
        double[] curveSum = new double[MAX_EVALUATIONS];
        double[] curveMin = new double[MAX_EVALUATIONS];
        double[] curveMax = new double[MAX_EVALUATIONS];

        Arrays.fill(curveMin, Double.POSITIVE_INFINITY);
        Arrays.fill(curveMax, Double.NEGATIVE_INFINITY);

        long startTime = System.currentTimeMillis();

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(OUTPUT_DIR + File.separator + name + ".csv"))) {
            for (int r = 0; r < REPEATS; r++) {
                long seed = baseSeed * 1000003L + r;
                double[] curve = algorithm.optimize(problem, seed);

                if (curve.length != MAX_EVALUATIONS) {
                    throw new IllegalStateException(
                            algorithm.getName() + " 返回的收敛曲线长度不正确"
                    );
                }

                for (int i = 0; i < curve.length; i++) {
                    if (!Double.isFinite(curve[i])) {
                        throw new IllegalStateException(
                                algorithm.getName() + " 在第 " + (i + 1)
                                        + " 次评价后出现非有限值"
                        );
                    }
                }

                finalResults[r] = curve[MAX_EVALUATIONS - 1];
                StringBuilder line = new StringBuilder();

                for (int i = 0; i < MAX_EVALUATIONS; i++) {
                    if (i > 0) {
                        line.append(",");
                    }

                    line.append(curve[i]);
                    curveSum[i] += curve[i];

                    if (curve[i] < curveMin[i]) {
                        curveMin[i] = curve[i];
                    }

                    if (curve[i] > curveMax[i]) {
                        curveMax[i] = curve[i];
                    }
                }

                writer.write(line.toString());
                writer.newLine();
            }
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(OUTPUT_DIR + File.separator + name + "_curves.csv"))) {
            writer.write("evaluation,mean,min,max");
            writer.newLine();

            for (int i = 0; i < MAX_EVALUATIONS; i++) {
                double mean = curveSum[i] / REPEATS;
                writer.write(String.format(Locale.US, "%d,%.6e,%.6e,%.6e",
                        i + 1, mean, curveMin[i], curveMax[i]));
                writer.newLine();
            }
        }

        double seconds = (System.currentTimeMillis() - startTime) / 1000.0;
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
        double varianceSum = 0.0;

        for (double value : finalResults) {
            varianceSum += (value - mean) * (value - mean);
        }

        double variance = varianceSum / REPEATS;
        double std = Math.sqrt(variance);

        summary.write(String.format(Locale.US, "%s,%s,%.6e,%.6e,%.6e,%.6e,%.6e,%.2f",
                problem.getName(), algorithm.getName(), best, mean, worst,
                variance, std, seconds));
        summary.newLine();
        summary.flush();

        System.out.printf(Locale.US, "%-16s %-3s best=%.6e mean=%.6e var=%.6e %8.1fs%n",
                problem.getName(), algorithm.getName(), best, mean, variance, seconds);
    }
}
