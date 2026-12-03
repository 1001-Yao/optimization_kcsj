package Problem;

public class DixonPrice implements Problem {

    private final int d;

    public DixonPrice(int d) {
        this.d = d;
    }

    @Override
    public int getDimension() {
        return d;
    }

    @Override
    public double getLowerBound() {
        return -10.0;
    }

    @Override
    public double getUpperBound() {
        return 10.0;
    }

    @Override
    public String getName() {
        return "DixonPrice";
    }

    @Override
    public double evaluate(double[] x) {
        double first = x[0] - 1.0;
        double y= first * first;
        for (int i = 1; i < d; i++) {
            double t = 2.0 * x[i] * x[i] - x[i - 1];
            y += (i + 1) * t * t;
        }
        return y;
    }
}