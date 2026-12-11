package nl.topicus.day4.exercise3;

import java.util.List;

public class MutableElements {

    static class Permission {
        private String name;

        Permission(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        void setName(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    static class RoleService {
        private final List<Permission> permissions;

        RoleService(List<Permission> permissions) {
            this.permissions = List.copyOf(permissions);
        }

        List<Permission> getPermissions() {
            return permissions;
        }
    }

    public static void main(String[] args) {
        RoleService service = new RoleService(List.of(new Permission("READ")));

        // TODO Bonus: The list is an immutable copy, yet this still changes the bean.
        service.getPermissions().get(0).setName("ADMIN");

        System.out.println(service.getPermissions());

        // TODO Bonus: Change Permission so this attack no longer works.
    }
}
