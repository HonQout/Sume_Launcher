package com.qch.sumelauncher.utils;

import java.util.Map;

public class MapUtils {
    public static <K, V> boolean isNullOrEmpty(Map<K, V> map) {
        return map == null || map.isEmpty();
    }
}