/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package top.leafage.auth.identity.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Authority synchronization tests.
 *
 * @author wq li
 */
class AuthoritySyncTest {

    private Role role(Privilege privilege, Set<String> actions) {
        Role role = new Role("Admin", "ADMIN");
        role.setBuiltIn(true);
        role.getRolePrivileges().add(new RolePrivilege(role, privilege, actions));
        return role;
    }

    private Privilege privilege(String name) {
        return new Privilege(name, null, "/" + name, null, null, Set.of("read", "create"));
    }

    @Test
    void userIgnoresDisabledRole() {
        Role role = role(privilege("users"), Set.of("read"));
        role.setEnabled(false);

        User user = new User("test", "pwd", "Test", "test@example.com");
        user.addRole(role);

        assertTrue(user.getAuthorities().isEmpty());
    }

    @Test
    void userSkipsDisabledPrivilege() {
        Privilege privilege = privilege("users");
        privilege.setEnabled(false);
        Role role = role(privilege, Set.of("read"));

        User user = new User("test", "pwd", "Test", "test@example.com");
        user.addRole(role);

        assertEquals(Set.of("ROLE_ADMIN"), user.getAuthorities());
    }

    @Test
    void userAddsEnabledRoleAndPrivilege() {
        Role role = role(privilege("users"), Set.of("read"));

        User user = new User("test", "pwd", "Test", "test@example.com");
        user.addRole(role);

        assertEquals(Set.of("ROLE_ADMIN", "users", "users:read"), user.getAuthorities());
    }

    @Test
    void groupIgnoresDisabledRoleAndPrivilege() {
        Privilege privilege = privilege("users");
        privilege.setEnabled(false);
        Role role = role(privilege, Set.of("read"));
        role.setEnabled(false);

        Group group = new Group("test", null);
        group.addRole(role);

        assertTrue(group.getAuthorities().isEmpty());

        role.setEnabled(true);
        group.syncAuthorities();
        assertEquals(Set.of("ROLE_ADMIN"), group.getAuthorities());
    }

    @Test
    void groupSkipsDisabledDirectPrivilege() {
        Group group = new Group("test", null);
        Privilege privilege = privilege("users");
        privilege.setEnabled(false);
        group.getGroupPrivileges().add(new GroupPrivilege(group, privilege, Set.of("read")));

        group.syncAuthorities();

        assertFalse(group.getAuthorities().contains("users"));
        assertTrue(group.getAuthorities().isEmpty());
    }

}
