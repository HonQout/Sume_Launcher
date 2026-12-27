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

    public List<T> toList() {
        return new ArrayList<>(mList);
    }

    public boolean isEmpty() {
        return mList.isEmpty();
    }

    public <R> ListWrapper<R> map(@NonNull Function<T, R> transform) {
        return new ListWrapper<>(CollectionUtils.map(mList, transform));
    }

    /**
     * Returns a list containing only the non-null results of applying the given {@code transform}
     * function to each element in the original collection.
     */
    public <R> ListWrapper<R> mapNotNull(@NonNull Function<T, R> transform) {
        return new ListWrapper<>(CollectionUtils.mapNotNull(mList, transform));
    }

    public <K> ListWrapper<T> distinctBy(@NonNull Function<T, K> keyExtractor) {
        return new ListWrapper<>(CollectionUtils.distinctBy(mList, keyExtractor));
    }

    public ListWrapper<T> filter(@NonNull Predicate<T> predicate) {
        return new ListWrapper<>(CollectionUtils.filter(mList, predicate));
    }

    public ListWrapper<T> filterNot(@NonNull Predicate<T> predicate) {
        return new ListWrapper<>(CollectionUtils.filterNot(mList, predicate));
    }

    public ListWrapper<T> filterNotNull() {
        return new ListWrapper<>(CollectionUtils.filterNot(mList, Objects::isNull));
    }

    public ListWrapper<T> sortedWith(@NonNull Comparator<T> comparator) {
        return new ListWrapper<>(CollectionUtils.sortedWith(mList, comparator));
    }

    public ListWrapper<T> plus(@NonNull List<T> another) {
        return new ListWrapper<>(CollectionUtils.plus(mList, another));
    }

    public Set<T> toSet() {
        return CollectionUtils.toSet(mList);
    }

    public <R> List<R> flatMap(@NonNull Function<T, Collection<R>> mapper) {
        return CollectionUtils.flatMap(mList, mapper);
    }
}