package nl.topicus.lab.application;

import nl.topicus.lab.client.LegacyClient;
import nl.topicus.lab.client.ModernClient;

public class Main {

    public static void main(String[] args) {
        System.out.println(new LegacyClient().createReportLabel());
        System.out.println(new ModernClient().createLocalizedLabel());
    }
}
