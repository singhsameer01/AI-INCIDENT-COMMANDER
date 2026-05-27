package com.incidentcommander.common.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncidentSeverityTest {

    @Test
    void p0OrdinalIsLessThanP1() {
        assertTrue(
                IncidentSeverity.P0.ordinal() < IncidentSeverity.P1.ordinal(),
                "P0 should have a lower ordinal than P1 (higher priority)"
        );
    }

    @Test
    void allFourValuesExist() {
        IncidentSeverity[] values = IncidentSeverity.values();
        assertEquals(4, values.length, "IncidentSeverity must have exactly 4 values");

        assertEquals(IncidentSeverity.P0, values[0]);
        assertEquals(IncidentSeverity.P1, values[1]);
        assertEquals(IncidentSeverity.P2, values[2]);
        assertEquals(IncidentSeverity.P3, values[3]);
    }
}
