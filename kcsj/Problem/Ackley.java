package Problem;

public class Ackley implements Problem {

    private final int d;

    public Ackley(int d) {
        this.d = d;
    }

    @Override
    public int getDimension() {
        return d;
    }

    @Override
    public double getLowerBound() {
        return -32.768;
    }

    @Override
    public double getUpperBound() {
        return 32.768;
    }

    @Override
    public String getName() {
        return "Ackley";
    }

    @Override
    public double evaluate(double[] x) {
        double ySq = 0.0;
        double yCos = 0.0;
        for (int i = 0; i < d; i++) {
            ySq += x[i] * x[i];
            yCos += Math.cos(2.0 * Math.PI * x[i]);
        }
        double term1 = -20.0 * Math.exp(-0.2 * Math.sqrt(ySq / d));
        double term2 = -Math.exp(yCos / d);
        return term1 + term2 + 20.0 + Math.E;
    }
}