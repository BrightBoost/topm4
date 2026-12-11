package nl.topicus.day4.exercise1;

public class Main {

    public static void main(String[] args) {
        ScopeSimulator container = new ScopeSimulator();
        container.register(AuditTrail.class, AuditTrail.Impl.class);
        container.register(PriceCache.class, PriceCache.Impl.class);
        container.register(CurrentUser.class, CurrentUser.Impl.class);

        PriceCache cache = container.reference(PriceCache.class);
        CurrentUser user = container.reference(CurrentUser.class);

        // TODO Part 1: Write down the full trace you expect before running this.
        container.startup();

        container.beginRequest("request 1");
        cache.lookup("apple");
        cache.lookup("pear");
        user.accountId();
        container.endRequest();

        container.beginRequest("request 2");
        cache.lookup("apple");
        user.accountId();
        user.accountId();
        container.endRequest();

        container.shutdown();

        // TODO Part 2: Uncomment, predict the outcome, then run it.
        // user.accountId();
    }
}
