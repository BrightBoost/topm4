package nl.topicus.day4.exercise1;

public interface PriceCache {

    int lookup(String item);

    @ApplicationScoped
    class Impl extends TracedBean implements PriceCache {

        @Inject
        AuditTrail audit;

        @PostConstruct
        void init() {
            log("@PostConstruct");
        }

        @PreDestroy
        void cleanup() {
            log("@PreDestroy");
        }

        @Override
        public int lookup(String item) {
            log("lookup " + item);
            audit.record("price lookup " + item);
            return item.length() * 100;
        }
    }
}
