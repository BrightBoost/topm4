package nl.topicus.lab.client;

import nl.topicus.lab.catalog.Catalog;

public class LegacyClient {

    public String createReportLabel() {
        return new Catalog().format("daily-report");
    }
}
