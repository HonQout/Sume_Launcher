package com.qch.sumelauncher.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Util class of collections.
 */
public class CollectionUtils {
    /**
     * Checks if a collection is null or empty.
     */
    public static <T> boolean isNullOrEmpty(@Nullable Collection<T> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * Returns a list containing the results of applying the given {@code transform} function to
     * each element in the original collection.
     */
    public static <T, R> List<R> map(@NonNull Collection<T> collection,
                                     @NonNull Function<T, R> transform) {
        List<R> result = new ArrayList<>(collection.size());
        for (T item : collection) {
            result.add(transform.apply(item));
        }
        return result;
    }

    /**
     * Returns a list containing only the non-null results of applying the given {@code transform}
     * function to each element in the original collection.
     */
    public static <T, R> List<R> mapNotNull(@NonNull Collection<T> collection,
                                            @NonNull Function<T, R> transform) {
        List<R> result = new ArrayList<>();
        for (T item : collection) {
            R transformed = transform.apply(item);
            if (transformed != null) {
                result.add(transformed);
            }
        }
        return result;
    }

    /**
     * Returns a list containing only elements yielding distinct keys returned by the given
     * {@code keyExtractor}.
     */
    public static <T, K> List<T> distinctBy(@NonNull Collection<T> collection,
                                            @NonNull Function<T, K> keyExtractor) {
        Set<K> seen = new HashSet<>();
        List<T> result = new ArrayList<>();
        for (T item : collection) {
            K key = keyExtractor.apply(item);
            if (seen.add(key)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Returns a list containing all elements matching the given {@code predicate}.
     */
    public static <T> List<T> filter(@NonNull Collection<T> collection,
                                     @NonNull Predicate<T> predicate) {
        List<T> result = new ArrayList<>();
        for (T item : collection) {
            if (predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Returns a list containing all elements not matching the given {@code predicate}.
     */
    public static <T> List<T> filterNot(@NonNull Collection<T> collection,
                                        @NonNull Predicate<T> predicate) {
        List<T> result = new ArrayList<>();
        for (T item : collection) {
            if (!predicate.test(item)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Sorts the list according to the specified {@code comparator}.
     * <p>
     * The sort is stable. It means that equal elements preserve their order relative to each other
     * after sorting.
     */
    public static <T> void sortWith(@NonNull List<T> list,
                                    @NonNull Comparator<T> comparator) {
        if (list.size() <= 1) {
            return;
        }
        list.sort(comparator);
    }

    /**
     * Returns a list of all elements sorted according to the specified {@code comparator}.
     * <p>
     * The sort is stable. It means that equal elements preserve their order relative to each other
     * after sorting.
     */
    public static <T> List<T> sortedWith(@NonNull Collection<T> collection,
                                         @NonNull Comparator<T> comparator) {
        if (collection.size() <= 1) {
            return toList(collection);
        }
        List<T> result = new ArrayList<>(collection);
        result.sort(comparator);
        return result;
    }

    /**
     * Returns a list containing all elements of the first collection followed by all elements of
     * the second collection.
     */
    public static <T> List<T> plus(@NonNull Collection<T> collection1,
                                   @NonNull Collection<T> collection2) {
        List<T> result = new ArrayList<>(collection1.size() + collection2.size());
        result.addAll(collection1);
        result.addAll(collection2);
        return result;
    }

    /**
     * Returns a list containing all elements of the collection.
     * <p>
     * This list cannot be modified directly.
     */
    public static <T> List<T> toList(@Nullable Collection<T> collection) {
        if (collection == null || collection.isEmpty()) {
            return Collections.emptyList();
        }
        if (collection.size() == 1) {
            T element;
            if (collection instanceof List) {
                element = ((List<T>) collection).get(0);
            } else {
                element = collection.iterator().next();
            }
            return Collections.singletonList(element);
        }
        return new ArrayList<>(collection);
    }

    /**
     * Returns a list containing all elements of the collection.
     * <p>
     * This list can be modified directly.
     */
    public static <T> ArrayList<T> toMutableList(@Nullable Collection<T> collection) {
        if (collection == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(collection);
    }

    /**
     * Returns a set containing all non-repetitive elements of the collection.
     */
    public static <T> Set<T> toSet(@Nullable Collection<T> collection) {
        if (collection == null || collection.isEmpty()) {
            return Set.of();
        } else if (collection.size() == 1) {
            T element;
            if (collection instanceof List) {
                element = ((List<T>) collection).get(0);
            } else {
                element = collection.iterator().next();
            }
            return Set.of(element);
        }
        LinkedHashSet<T> set = new LinkedHashSet<>((int) (collection.size() / 0.75f) + 1);
        set.addAll(collection);
        return set;
    }

    /**
     * Returns a list of all elements yielded from results of {@code transform} function being
     * invoked on each element of original collection.
     */
    public static <T, R> List<R> flatMap(@NonNull Collection<T> source,
                                         @NonNull Function<T, Collection<R>> mapper) {
        List<R> result = new ArrayList<>();
        for (T item : source) {
            Collection<R> mappedCollection = mapper.apply(item);
            if (mappedCollection != null) {
                result.addAll(mappedCollection);
            }
        }
        return result;
    }
}