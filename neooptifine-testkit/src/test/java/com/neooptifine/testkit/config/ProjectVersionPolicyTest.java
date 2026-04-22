package com.neooptifine.testkit.config;

import com.neooptifine.config.ProjectVersionPolicy;
import com.neooptifine.config.VersionLine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectVersionPolicyTest {
    @Test
    void firstImplementationTargetRemains1204() {
        ProjectVersionPolicy policy = new ProjectVersionPolicy();

        assertEquals(VersionLine.MC_1_20_4, policy.firstImplementationTarget());
        assertTrue(policy.supportedVersionLines().contains(VersionLine.MC_1_22_X));
    }
}
