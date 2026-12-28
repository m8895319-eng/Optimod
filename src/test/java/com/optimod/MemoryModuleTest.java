package com.optimod;

import com.optimod.memory.MemoryModule;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class MemoryModuleTest {

    @Test
    void boundedPoolNeverExceedsCapacity() {
        MemoryModule.BoundedObjectPool<StringBuilder> pool =
                new MemoryModule.BoundedObjectPool<>(StringBuilder::new, sb -> sb.setLength(0), 2);

        StringBuilder a = pool.acquire();
        StringBuilder b = pool.acquire();
        StringBuilder c = pool.acquire();
        a.append("hello");

        pool.release(a);
        pool.release(b);
        pool.release(c);

        assertEquals(2, pool.currentSize());
        StringBuilder reused = pool.acquire();
        assertNotNull(reused);
        assertEquals(0, reused.length());
    }
}
