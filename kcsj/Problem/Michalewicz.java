package Problem;

public class Michalewicz implements Problem {

    private final int d;

    public Michalewicz(int d) {
        this.d = d;
    }

    @Override
    public int getDimension() {
        return d;
    }

    @Override
    public double getLowerBound() {
        return 0.0;
    }

    @Override
    public double getUpperBound() {
        return Math.PI;
    }

    @Override
    public String getName() {
        return "Michalewicz";
    }

    @Override
    public double evaluate(double[] x) {
        double y = 0.0;
        for (int i = 0; i < d; i++) {
            double s = Math.sin((i + 1.0) * x[i] * x[i] / Math.PI);
            y += Math.sin(x[i]) * Math.pow(s, 20);
        }
        return -y;
    }
}