package nl.topicus.plugin;

import nl.topicus.cdi.ApplicationScoped;

@ApplicationScoped
public class PluginSupport {

    public String format(String value) {
        return "[" + value + "]";
    }
}
