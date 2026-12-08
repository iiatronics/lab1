package ua.edu.taxes.service;

import java.util.Comparator;

public enum SortOrder {
    ASCENDING {
        @Override
        public <T> Comparator<T> apply(Comparator<T> comparator) {
            return comparator;
        }
    },
    DESCENDING {
        @Override
        public <T> Comparator<T> apply(Comparator<T> comparator) {
            return comparator.reversed();
        }
    };

    public abstract <T> Comparator<T> apply(Comparator<T> comparator);
}
