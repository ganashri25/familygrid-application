package com.familygrid.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.data.local.FamilyTaskEntity;

import org.junit.Test;

public class FamilyGridModelTest {

    @Test
    public void familyMemberEntity_storesFieldsProperly() {
        FamilyMemberEntity member = new FamilyMemberEntity(
                "Aarav Sharma",
                "Parent",
                "+91 98765 11001",
                "aarav@familygrid.local",
                true,
                false
        );

        assertEquals("Aarav Sharma", member.getFullName());
        assertEquals("Parent", member.getRole());
        assertTrue(member.isOnline());
        assertFalse(member.isSynced());
    }

    @Test
    public void familyTaskEntity_togglesCompletedState() {
        FamilyTaskEntity task = new FamilyTaskEntity("Buy groceries", "Meera", "Today", false, false);
        assertFalse(task.isCompleted());
        task.setCompleted(true);
        assertTrue(task.isCompleted());
    }
}
