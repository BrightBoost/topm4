package nl.topicus.lab.catalog;

public class Catalog {

    public String format(String value, String locale) {
        return "catalog-v2[" + locale + "]:" + value;
    }
}
