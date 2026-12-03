package Problem;

public class Rosenbrock implements Problem{
    private final int d;

    public Rosenbrock(int d) {
        this.d = d;
    }

    @Override
    public int getDimension() {
        return d;
    }

    @Override
    public double getLowerBound() {
        return -2.048;
    }

    @Override
    public double getUpperBound() {
        return 2.048;
    }

    @Override
    public String getName() {
        return "Rosenbrock";
    }

    @Override
    public double evaluate(double[] x) {
        double y=0.0;
        for(int i=0;i<d-1;i++){
            double diff = x[i + 1] - x[i] * x[i];
            double gap = 1.0 - x[i];
            y += 100.0 * diff * diff + gap * gap;
        }
        return y;
    }
}
