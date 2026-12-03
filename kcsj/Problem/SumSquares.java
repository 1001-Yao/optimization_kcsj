package Problem;

public class SumSquares implements Problem{

    private final int d;

    public SumSquares(int d) {
        this.d = d;
    }

    @Override
    public int getDimension() {
        return d;
    }

    @Override
    public double getLowerBound() {
        return -5.12;
    }

    @Override
    public double getUpperBound() {
        return 5.12;
    }

    @Override
    public String getName() {
        return "SumSquares";
    }

    @Override
    public double evaluate(double[] x) {
        double y=0.0;
        for(int i=0;i< d;i++){
            y+=(i+1)*x[i]*x[i];
        }
        return y;
    }
}
