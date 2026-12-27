package com.qch.sumelauncher.utils;

import androidx.annotation.NonNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

public class SetWrapper<T> {
    private Set<T> mSet;

    private SetWrapper(@NonNull Set<T> set) {
        mSet = set;
    }

    public static <T> SetWrapper<T> fromSet(Set<T> set) {
        if (set == null) {
            return new SetWrapper<>(new HashSet<>());
        } else {
            return new SetWrapper<>(new HashSet<>(set));
        }
    }

    public Set<T> toSet() {
        return new HashSet<>(mSet);
    }

    public boolean isEmpty() {
        return mSet.isEmpty();
    }

    public <R> ListWrapper<R> map(Function<T, R> transform) {
        return new ListWrapper<>(CollectionUtils.map(mSet, transform));
    }

    public <R> ListWrapper<R> mapNotNull(Function<T, R> transform) {
        return new ListWrapper<>(CollectionUtils.mapNotNull(mSet, transform));
    }

    public <K> ListWrapper<T> distinctBy(Function<T, K> keyExtractor) {
        return new ListWrapper<>(CollectionUtils.distinctBy(mSet, keyExtractor));
    }

    public ListWrapper<T> filter(Predicate<T> predicate) {
        return new ListWrapper<>(CollectionUtils.filter(mSet, predicate));
    }

    public ListWrapper<T> filterNot(Predicate<T> predicate) {
        return new ListWrapper<>(CollectionUtils.filterNot(mSet, predicate));
    }

    public ListWrapper<T> filterNotNull() {
        return new ListWrapper<>(CollectionUtils.filterNot(mSet, Objects::isNull));
    }

    public ListWrapper<T> plus(List<T> another) {
        return new ListWrapper<>(CollectionUtils.plus(mSet, another));
    }

    public <R> ListWrapper<R> flatMap(Function<T, Collection<R>> mapper) {
        return new ListWrapper<>(CollectionUtils.flatMap(mSet, mapper));
    }
}