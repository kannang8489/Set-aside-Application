package com.darts.metadata;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Placeholder smoke-test — ensures the metadata module compiles and
 * the test runtime resolves correctly.
 */
class MetadataModuleTest {

    @Test
    void moduleCompilesSuccessfully() {
        // This test exists solely to verify that the Gradle submodule
        // wiring is correct and the module can be built with 'gradle build'.
        assertTrue(true, "metadata module smoke-test passed");
    }
}
