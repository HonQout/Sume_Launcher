package com.qch.sumelauncher.ui.general;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.qch.sumelauncher.R;

public class InkDialog {
    private final Context context;
    private final Config config;
    private AlertDialog alertDialog;

    private static class Config {
        CharSequence title;
        CharSequence message;
        CharSequence positiveText;
        CharSequence neutralText;
        CharSequence negativeText;
        DialogInterface.OnClickListener onPositive;
        DialogInterface.OnClickListener onNeutral;
        DialogInterface.OnClickListener onNegative;
        boolean cancelable = true;
    }

    private InkDialog(@NonNull Context context, Config config) {
        this.context = context;
        this.config = config;
    }

    public void show() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.InkDialogStyle);
        if (config.title != null) {
            builder.setTitle(config.title);
        }
        if (config.message != null) {
            builder.setMessage(config.message);
        }
        if (config.positiveText != null) {
            builder.setPositiveButton(config.positiveText, config.onPositive);
        }
        if (config.neutralText != null) {
            builder.setNeutralButton(config.neutralText, config.onNeutral);
        }
        if (config.negativeText != null) {
            builder.setNegativeButton(config.negativeText, config.onNegative);
        }
        builder.setCancelable(config.cancelable);
        alertDialog = builder.create();
        applyInkStyle(alertDialog);
        alertDialog.show();
    }

    public static AlertDialog applyInkStyle(AlertDialog alertDialog) {
        Window window = alertDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setBackgroundDrawableResource(R.drawable.ink_dialog);
            //window.getAttributes().windowAnimations = 0;
        }
        return alertDialog;
    }

    public void dismiss() {
        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }
    }

    public static class Builder {
        private final Context context;
        private final Config config = new Config();

        public Builder(@NonNull Context context) {
            this.context = context;
        }

        public Builder setTitle(CharSequence title) {
            config.title = title;
            return this;
        }

        public Builder setTitle(@StringRes int titleId) {
            config.title = ContextCompat.getString(context, titleId);
            return this;
        }

        public Builder setMessage(CharSequence message) {
            config.message = message;
            return this;
        }

        public Builder setMessage(@StringRes int messageId) {
            config.message = ContextCompat.getString(context, messageId);
            return this;
        }

        public Builder setPositiveButton(CharSequence text, @Nullable DialogInterface.OnClickListener listener) {
            config.positiveText = text;
            config.onPositive = listener;
            return this;
        }

        public Builder setPositiveButton(@StringRes int textRes, @Nullable DialogInterface.OnClickListener listener) {
            config.positiveText = ContextCompat.getString(context, textRes);
            config.onPositive = listener;
            return this;
        }

        public Builder setNeutralButton(CharSequence text, @Nullable DialogInterface.OnClickListener listener) {
            config.neutralText = text;
            config.onNeutral = listener;
            return this;
        }

        public Builder setNeutralButton(@StringRes int textRes, @Nullable DialogInterface.OnClickListener listener) {
            config.neutralText = ContextCompat.getString(context, textRes);
            config.onNeutral = listener;
            return this;
        }

        public Builder setNegativeButton(CharSequence text, @Nullable DialogInterface.OnClickListener listener) {
            config.negativeText = text;
            config.onNegative = listener;
            return this;
        }

        public Builder setNegativeButton(@StringRes int textRes, @Nullable DialogInterface.OnClickListener listener) {
            config.negativeText = ContextCompat.getString(context, textRes);
            config.onNegative = listener;
            return this;
        }

        public Builder setCancelable(boolean cancelable) {
            config.cancelable = cancelable;
            return this;
        }

        public InkDialog create() {
            return new InkDialog(context, config);
        }
    }
}