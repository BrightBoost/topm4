package nl.topicus.bytecode;

public class Main {

    public static void main(String[] args) {
        int factor = args.length == 0 ? 3 : Integer.parseInt(args[0]);
        Multiplier multiplier = new Multiplier(factor);

        System.out.println("Source-to-bytecode check");
        System.out.println("6 x " + factor + " = " + multiplier.multiply(6));
    }
}
