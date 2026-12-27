package com.qch.sumelauncher.persistence;

import androidx.annotation.Nullable;
import androidx.preference.PreferenceDataStore;

import java.util.Set;

public class PreferenceDataStoreBridge extends PreferenceDataStore {
    private final PreferenceRepository preferenceRepository;

    public PreferenceDataStoreBridge(PreferenceRepository preferenceRepository) {
        this.preferenceRepository = preferenceRepository;
    }

    @Override
    public void putBoolean(String key, boolean value) {
        preferenceRepository.putBoolean(key, value);
    }

    @Override
    public void putInt(String key, int value) {
        preferenceRepository.putInteger(key, value);
    }

    @Override
    public void putLong(String key, long value) {
        preferenceRepository.putLong(key, value);
    }

    @Override
    public void putFloat(String key, float value) {
        preferenceRepository.putFloat(key, value);
    }

    @Override
    public void putString(String key, @Nullable String value) {
        preferenceRepository.putString(key, value);
    }

    @Override
    public void putStringSet(String key, @Nullable Set<String> values) {
        preferenceRepository.putStringSet(key, values);
    }

    @Override
    public boolean getBoolean(String key, boolean defValue) {
        return preferenceRepository.getBoolean(key, defValue);
    }

    @Override
    public int getInt(String key, int defValue) {
        return preferenceRepository.getInteger(key, defValue);
    }

    @Override
    public long getLong(String key, long defValue) {
        return preferenceRepository.getLong(key, defValue);
    }

    @Override
    public float getFloat(String key, float defValue) {
        return preferenceRepository.getFloat(key, defValue);
    }

    @Nullable
    @Override
    public String getString(String key, @Nullable String defValue) {
        return preferenceRepository.getString(key, defValue);
    }

    @Nullable
    @Override
    public Set<String> getStringSet(String key, @Nullable Set<String> defValues) {
        return preferenceRepository.getStringSet(key, defValues);
    }
}