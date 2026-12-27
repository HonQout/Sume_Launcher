package com.qch.sumelauncher.utils;

import androidx.annotation.NonNull;

import java.util.Arrays;

public class ArrayWrapper<T> {
    private T[] mArray;

    ArrayWrapper(@NonNull T[] array) {
        mArray = array;
    }

    @SuppressWarnings("unchecked")
    public static <T> ArrayWrapper<T> fromArray(T[] array) {
        if (array == null) {
            return new ArrayWrapper<>((T[]) new Object[0]);
        } else {
            return new ArrayWrapper<>(Arrays.copyOf(array, array.length));
        }
    }

    public T[] toArray() {
        return Arrays.copyOf(mArray, mArray.length);
    }

    public boolean isEmpty() {
        return mArray.length == 0;
    }

    public T[] orEmpty() {
        return ArrayUtils.orEmpty(mArray);
    }
}