package dev.hopelink.android.ui;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;

import android.content.res.ColorStateList;

import dev.hopelink.android.R;

/**
 * Wires the shared 4-tab bottom navigation bar styled after Template.jpeg.
 */
final class BottomNavHelper {

    enum Tab {
        HOME,
        MESSAGES,
        DEVICES,
        SETTINGS
    }

    private BottomNavHelper() {
    }

    static void attach(Activity activity, Tab active) {
        View nav = activity.findViewById(R.id.bottomNav);
        if (nav == null) {
            return;
        }
        int activeColor = ContextCompat.getColor(activity, R.color.hopelink_green);
        int inactiveColor = ContextCompat.getColor(activity, R.color.text_secondary);

        bindTab(activity, R.id.navHome, R.id.navHomeIcon, R.id.navHomeLabel,
                active == Tab.HOME, activeColor, inactiveColor, HomeActivity.class);
        bindTab(activity, R.id.navMessages, R.id.navMessagesIcon, R.id.navMessagesLabel,
                active == Tab.MESSAGES, activeColor, inactiveColor, InboxActivity.class);
        bindTab(activity, R.id.navDevices, R.id.navDevicesIcon, R.id.navDevicesLabel,
                active == Tab.DEVICES, activeColor, inactiveColor, NearbyActivity.class);
        bindTab(activity, R.id.navSettings, R.id.navSettingsIcon, R.id.navSettingsLabel,
                active == Tab.SETTINGS, activeColor, inactiveColor, SettingsActivity.class);
    }

    private static void bindTab(
            Activity activity,
            int containerId,
            int iconId,
            int labelId,
            boolean selected,
            int activeColor,
            int inactiveColor,
            Class<? extends Activity> target) {
        View container = activity.findViewById(containerId);
        ImageView icon = activity.findViewById(iconId);
        TextView label = activity.findViewById(labelId);
        if (container == null) {
            return;
        }
        int color = selected ? activeColor : inactiveColor;
        if (icon != null) {
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(color));
        }
        if (label != null) {
            label.setTextColor(color);
        }
        container.setOnClickListener(v -> {
            if (selected) {
                return;
            }
            Intent intent = new Intent(activity, target);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            activity.startActivity(intent);
        });
    }
}
