void main() {
    Calc calc1a = new Calc() {
        @Override
        public double calcThing(double a, double b) {
            return a + b;
        }
    };
    Calc calc1b = (a, b) -> a + b;
    double result = calc1b.calcThing(3, 4);

    Calc calc2 = (a, b) -> {
        if(a > 10) {
            return a - b;
        } else {
            return 56;
        }
    };

    Printer<String> printer1 = a -> System.out.println("low ink: " + a);
    printer1.print("blablablabla");

    Creator<Integer> creator1 = () -> 5;
    System.out.println(creator1.create());
}

