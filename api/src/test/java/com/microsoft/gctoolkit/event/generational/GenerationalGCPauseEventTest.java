// Copyright (c) Microsoft Corporation.
// Licensed under the MIT License.
package com.microsoft.gctoolkit.event.generational;

import com.microsoft.gctoolkit.event.MemoryPoolSummary;
import com.microsoft.gctoolkit.time.DateTimeStamp;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GenerationalGCPauseEventTest {

    @Test
    void derivesTenuredWhenBothPoolsAreAvailable() {
        DefNew event = new DefNew(new DateTimeStamp(1.0), null, 0.1);
        MemoryPoolSummary young = new MemoryPoolSummary(10, 30, 5, 20);
        MemoryPoolSummary heap = new MemoryPoolSummary(40, 100, 25, 80);

        event.add(young, heap);

        assertSame(young, event.getYoung());
        assertSame(heap, event.getHeap());
        assertEquals(30, event.getTenured().getOccupancyBeforeCollection());
        assertEquals(70, event.getTenured().getSizeBeforeCollection());
        assertEquals(20, event.getTenured().getOccupancyAfterCollection());
        assertEquals(60, event.getTenured().getSizeAfterCollection());
    }

    @Test
    void recordsAvailablePoolsWhenEitherIsMissing() {
        DefNew event = new DefNew(new DateTimeStamp(1.0), null, 0.1);
        MemoryPoolSummary young = new MemoryPoolSummary(10, 30, 5, 20);
        MemoryPoolSummary heap = new MemoryPoolSummary(40, 100, 25, 80);

        event.add(young, heap);
        event.add(young, null);
        assertSame(young, event.getYoung());
        assertNull(event.getHeap());
        assertNull(event.getTenured());

        event.add(null, heap);
        assertNull(event.getYoung());
        assertSame(heap, event.getHeap());
        assertNull(event.getTenured());

        event.add(null, null);
        assertNull(event.getYoung());
        assertNull(event.getHeap());
        assertNull(event.getTenured());
    }
}
