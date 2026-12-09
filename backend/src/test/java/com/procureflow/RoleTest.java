package com.procureflow;

import com.procureflow.model.Role;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RoleTest {
    @Test void allExpectedRolesAreDefined() {
        assertEquals(5, Role.values().length);
        assertNotNull(Role.valueOf("ADMIN"));
        assertNotNull(Role.valueOf("EMPLOYEE"));
    }
}
