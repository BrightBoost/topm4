package nl.topicus.plugin;

import nl.topicus.cdi.ApplicationScoped;
import nl.topicus.cdi.Plugin;

@ApplicationScoped
public class CsvExportPlugin implements Plugin {
    private final PluginSupport support;

    public CsvExportPlugin(PluginSupport support) {
        this.support = support;
    }

    @Override
    public String name() {
        return "csv-export";
    }

    @Override
    public String execute() {
        return support.format("CSV report exported");
    }
}
