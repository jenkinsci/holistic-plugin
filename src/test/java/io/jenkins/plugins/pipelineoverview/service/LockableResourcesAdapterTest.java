package io.jenkins.plugins.pipelineoverview.service;

import net.sf.json.JSONObject;
import org.jenkins.plugins.lockableresources.LockableResource;
import org.jenkins.plugins.lockableresources.LockableResourcesManager;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@WithJenkins
class LockableResourcesAdapterTest {

    private static final long H = 60 * 60 * 1000L;

    @Test
    void reservedResourceReportsTimeSinceReservation(JenkinsRule j) {
        LockableResourcesManager mgr = LockableResourcesManager.get();
        mgr.createResource("aws-test");
        LockableResource r = mgr.fromName("aws-test");
        r.setReservedBy("alice");
        long now = System.currentTimeMillis();
        r.setReservedTimestamp(new Date(now - 2 * H));

        JSONObject lock = LockableResourcesAdapter.listLocks(now, H).getJSONObject(0);

        assertEquals("reserved", lock.getString("status"));
        assertEquals("alice", lock.getString("reservedBy"));
        assertEquals(2 * H, lock.getLong("holdMs"));
        assertTrue(lock.getBoolean("stale"));
    }
}
