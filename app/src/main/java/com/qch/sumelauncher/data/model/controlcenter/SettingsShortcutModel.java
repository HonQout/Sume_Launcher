package com.qch.sumelauncher.data.model.controlcenter;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

public class SettingsShortcutModel extends ControlCenterItemModel {
    private String settingsAction;

    public SettingsShortcutModel(@NonNull String tag,
                                 @StringRes int titleRes,
                                 @DrawableRes int iconRes,
                                 String settingsAction) {
        super(tag, titleRes, iconRes);
        this.settingsAction = settingsAction;
    }

    public void setSettingsAction(String settingsAction) {
        this.settingsAction = settingsAction;
    }

    public String getSettingsAction() {
        return settingsAction;
    }
}