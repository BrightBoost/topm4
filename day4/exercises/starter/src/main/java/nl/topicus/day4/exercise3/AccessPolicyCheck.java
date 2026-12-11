package nl.topicus.day4.exercise3;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks whether AccessPolicy keeps its internal state private.
 * Run it before you change anything to see which checks fail.
 */
public class AccessPolicyCheck {

    private static int failures = 0;

    public static void main(String[] args) {
        outboundLeak();
        inboundLeak();
        normalBehaviorStillWorks();

        System.out.println(failures == 0 ? "All checks passed" : failures + " check(s) failed");
    }

    private static void outboundLeak() {
        AccessPolicy policy = new AccessPolicy();

        // A caller tries to grant itself ADMIN through the getter.
        try {
            policy.getPermissions().add("ADMIN");
        } catch (UnsupportedOperationException expected) {
            // Rejecting the change is a fine way to protect the bean.
        }

        // Every other user now asks the same bean for the permissions.
        check("Getter does not leak the internal list",
                policy.getPermissions().equals(List.of("READ")));
    }

    private static void inboundLeak() {
        AccessPolicy policy = new AccessPolicy();
        List<String> callerList = new ArrayList<>(List.of("READ", "WRITE"));

        policy.setPermissions(callerList);
        callerList.add("ADMIN");

        check("Setter does not keep the caller's list",
                policy.getPermissions().equals(List.of("READ", "WRITE")));
    }

    private static void normalBehaviorStillWorks() {
        AccessPolicy policy = new AccessPolicy();

        check("Default permissions are READ",
                policy.getPermissions().equals(List.of("READ")));

        policy.setPermissions(List.of("READ", "WRITE"));

        check("Setting new permissions still works",
                policy.getPermissions().equals(List.of("READ", "WRITE")));
    }

    private static void check(String description, boolean passed) {
        System.out.println((passed ? "PASS  " : "FAIL  ") + description);
        if (!passed) {
            failures++;
        }
    }
}
