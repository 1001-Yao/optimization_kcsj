package Problem;

public class Griewank implements Problem {

    private final int d;

    public Griewank(int d) {
        this.d = d;
    }

    @Override
    public int getDimension() {
        return d;
    }

    @Override
    public double getLowerBound() {
        return -600.0;
    }

    @Override
    public double getUpperBound() {
        return 600.0;
    }

    @Override
    public String getName() {
        return "Griewank";
    }

    @Override
    public double evaluate(double[] x) {
        double y = 0.0;
        double product = 1.0;
        for (int i = 0; i < d; i++) {
            y += x[i] * x[i] / 4000.0;
            product *= Math.cos(x[i] / Math.sqrt(i + 1.0));
        }
        return y - product + 1.0;
    }
}