package model;

public class YearEstimate {

    private int lowYear;
    private int highYear;

    public YearEstimate(int lowYear, int highYear) {
        this.lowYear = lowYear;
        this.highYear = highYear;
    }

    public int getLowYear() {
        return lowYear;
    }

    public int getHighYear() {
        return highYear;
    }

    public int getMiddleEstimate() {
        return (lowYear + highYear) / 2;
    }

    public int getDifference() {
        return highYear - lowYear;
    }
    
    public int getMiddleYear() {
    return (lowYear + highYear) / 2;
    }
    
    @Override
    public String toString() {
        return "Low: " + lowYear + ", High: " + highYear +
               ", Middle: " + getMiddleEstimate();
    }
}
