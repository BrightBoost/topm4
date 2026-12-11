package nl.topicus.day4.exercise1;

public interface AuditTrail {

    void record(String message);

    @Dependent
    class Impl extends TracedBean implements AuditTrail {

        @PostConstruct
        void init() {
            log("@PostConstruct");
        }

        @PreDestroy
        void cleanup() {
            log("@PreDestroy");
        }

        @Override
        public void record(String message) {
            log("record: " + message);
        }
    }
}
