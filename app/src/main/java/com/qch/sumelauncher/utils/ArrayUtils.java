package com.qch.sumelauncher.utils;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Util class of arrays.
 */
public class ArrayUtils {
    public static <T> boolean isNullOrEmpty(T[] array) {
        return array == null || array.length == 0;
    }

    @SuppressWarnings("unchecked")
    public static <T> T[] orEmpty(T[] array) {
        return (array != null) ? array : (T[]) new Object[0];
    }

    public static <T> void sortWith(T[] array, Comparator<T> comparator) {
        if (array.length == 1) {
            return;
        }
        Arrays.sort(array, comparator);
    }
}