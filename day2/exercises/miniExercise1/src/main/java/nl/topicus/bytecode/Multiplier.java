package nl.topicus.bytecode;

public class Multiplier {
    private final int factor;

    public Multiplier(int factor) {
        this.factor = factor;
    }

    public int multiply(int value) {
        return value * factor;
    }
}
