package com.fasterxml.uuid;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class SimpleGenerationTest {
    @Test
    public void testIssue5() throws Exception
    {
        UUID uuid = Generators.randomBasedGenerator().generate();
        assertNotNull(uuid);

        // but second time's the charm...
        uuid = Generators.randomBasedGenerator().generate();
        assertNotNull(uuid);
    }
}
