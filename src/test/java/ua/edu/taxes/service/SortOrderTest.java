package ua.edu.taxes.service;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.junit.Test;

public class SortOrderTest {
    private final List<Integer> numbers = Arrays.asList(3, 1, 2);

    @Test
    public void ascendingKeepsComparator() {
        numbers.sort(SortOrder.ASCENDING.apply(Comparator.<Integer>naturalOrder()));

        assertEquals(Arrays.asList(1, 2, 3), numbers);
    }

    @Test
    public void descendingReversesComparator() {
        numbers.sort(SortOrder.DESCENDING.apply(Comparator.<Integer>naturalOrder()));

        assertEquals(Arrays.asList(3, 2, 1), numbers);
    }
}
