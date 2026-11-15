package nl.topicus.lab.client;

import nl.topicus.lab.catalog.Catalog;

public class ModernClient {

    public String createLocalizedLabel() {
        return new Catalog().format("daily-report", "en");
    }
}
