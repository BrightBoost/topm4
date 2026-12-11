package nl.topicus.day4.exercise1;

public interface CurrentUser {

    String accountId();

    @RequestScoped
    class Impl extends TracedBean implements CurrentUser {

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
        public String accountId() {
            log("accountId");
            audit.record("account read");
            return "acc-42";
        }
    }
}
