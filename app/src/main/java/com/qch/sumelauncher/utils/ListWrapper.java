package com.qch.sumelauncher.utils;

import androidx.annotation.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * This class wraps a list and provides Kotlin-like method chaining experience of operating it.
 * @param <T> Type of elements in the list.
 */
public class ListWrapper<T> {
    private List<T> mList;

    ListWrapper(@NonNull List<T> list) {
        mList = list;
    }

    public static <T> ListWrapper<T> fromList(List<T> list) {
        if (list == null) {
            return new ListWrapper<>(new ArrayList<>());
        } else {
            return new ListWrapper<>(new ArrayList<>(list));
        }
    }

    /**
     * Call this method to end method chaining and get the result list.
     */
    public List<T> toList() {
        return new ArrayList<>(mList);
    }

    /**
     * Checks if the list is empty.
     */
    public boolean isEmpty() {
        return mList.isEmpty();
    }

    /**
     * Returns a {@link ListWrapper} with a list containing the results of applying the given
     * {@code transform} function to each element in the original collection.
     */
    public <R> ListWrapper<R> map(@NonNull Function<T, R> transform) {
        return new ListWrapper<>(CollectionUtils.map(mList, transform));
    }

    /**
     * Returns a {@link ListWrapper} with a list containing only the non-null results of applying
     * the given {@code transform} function to each element in the original collection.
     */
    public <R> ListWrapper<R> mapNotNull(@NonNull Function<T, R> transform) {
        return new ListWrapper<>(CollectionUtils.mapNotNull(mList, transform));
    }

    /**
     * Returns a {@link ListWrapper} with a list containing only elements yielding distinct keys
     * returned by the given {@code keyExtractor}.
     */
    public <K> ListWrapper<T> distinctBy(@NonNull Function<T, K> keyExtractor) {
        return new ListWrapper<>(CollectionUtils.distinctBy(mList, keyExtractor));
    }

    /**
     * Returns a {@link ListWrapper} with a list containing all elements matching the given
     * {@code predicate}.
     */
    public ListWrapper<T> filter(@NonNull Predicate<T> predicate) {
        return new ListWrapper<>(CollectionUtils.filter(mList, predicate));
    }

    /**
     * Returns a {@link ListWrapper} with a list containing all elements not matching the given
     * {@code predicate}.
     */
    public ListWrapper<T> filterNot(@NonNull Predicate<T> predicate) {
        return new ListWrapper<>(CollectionUtils.filterNot(mList, predicate));
    }

    /**
     * Returns a {@link ListWrapper} with a list containing all non-null elements.
     */
    public ListWrapper<T> filterNotNull() {
        return new ListWrapper<>(CollectionUtils.filterNot(mList, Objects::isNull));
    }

    /**
     * Returns a {@link ListWrapper} with a list containing all elements sorted according to the
     * specified {@code comparator}.
     * <p>
     * The sort is stable. It means that equal elements preserve their order relative to each other
     * after sorting.
     */
    public ListWrapper<T> sortedWith(@NonNull Comparator<T> comparator) {
        return new ListWrapper<>(CollectionUtils.sortedWith(mList, comparator));
    }

    /**
     * Returns a {@link ListWrapper} with a list containing all elements of the first collection
     * followed by all elements of the second collection.
     */
    public ListWrapper<T> plus(@NonNull List<T> another) {
        return new ListWrapper<>(CollectionUtils.plus(mList, another));
    }

    /**
     * Returns a set containing all non-repetitive elements of the list.
     */
    public Set<T> toSet() {
        return CollectionUtils.toSet(mList);
    }

    /**
     * Returns a list of all elements yielded from results of {@code transform} function being
     * invoked on each element of original collection.
     */
    public <R> List<R> flatMap(@NonNull Function<T, Collection<R>> mapper) {
        return CollectionUtils.flatMap(mList, mapper);
    }
}