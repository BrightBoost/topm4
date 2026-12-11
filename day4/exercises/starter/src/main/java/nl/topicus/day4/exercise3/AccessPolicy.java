package nl.topicus.day4.exercise3;

import java.util.ArrayList;
import java.util.List;

/**
 * Stands in for an application-scoped bean: one instance, shared by every
 * request and every user.
 */
public class AccessPolicy {

    private List<String> permissions = new ArrayList<>(List.of("READ"));

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }
}
