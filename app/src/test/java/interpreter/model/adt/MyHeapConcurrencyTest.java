
package interpreter.model.adt;

import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapConcurrencyTest {

    @Test
    void concurrentAllocationsReturnDistinctAddresses() {
        MyHeap heap = new MyHeap();
        int numberOfAllocations = 1000;

        Set<Integer> addresses = IntStream.range(0, numberOfAllocations)
                .parallel()
                .mapToObj(i -> heap.allocate(new IntValue(i)))
                .collect(Collectors.toSet());

        assertEquals(numberOfAllocations, addresses.size());
        assertEquals(numberOfAllocations, heap.getContent().size());

        for (int address = 1; address <= numberOfAllocations; address++) {
            assertTrue(addresses.contains(address));
        }
    }
}
