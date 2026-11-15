package nl.topicus.demo.bytecode;

public class BytecodeDemo {
    private final int factor;

    public BytecodeDemo(int factor) {
        this.factor = factor;
    }

    public int scale(int value) {
        // This field read and multiplication are useful operations to spot in javap output.
        return value * factor;
    }

    public String describe(int value) {
        // The conditional gives javac a branch to represent in the method's bytecode.
        if (value >= 0) {
            return "scaled value: " + scale(value);
        }
        return "negative input";
    }

    public static void main(String[] args) {
        int factor = args.length == 0 ? 4 : Integer.parseInt(args[0]);
        BytecodeDemo demo = new BytecodeDemo(factor);
        System.out.println(demo.describe(6));
    }
}
