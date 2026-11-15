package nl.topicus.report.app;

import nl.topicus.report.api.ReportFormatter;

public class Main {

    public static void main(String[] args) {
        String title = args.length == 0 ? "Daily summary" : args[0];
        System.out.println(new ReportFormatter().format(title));
    }
}
