package Problem;

public class Levy implements Problem {

    private final int d;

    public Levy(int d) {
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
        return "Levy";
    }

    @Override
    public double evaluate(double[] x) {
        double[] w = new double[d];
        for (int i = 0; i < d; i++) {
            w[i] = 1.0 + (x[i] - 1.0) / 4.0;
        }

        double head = Math.sin(Math.PI * w[0]);
        double y = head * head;

        for (int i = 0; i < d - 1; i++) {
            double t = w[i] - 1.0;
            double s = Math.sin(Math.PI * w[i] + 1.0);
            y += t * t * (1.0 + 10.0 * s * s);
        }

        double last = w[d - 1] - 1.0;
        double s = Math.sin(2.0 * Math.PI * w[d - 1]);
        y+= last * last * (1.0 + s * s);
        return y;
    }
}