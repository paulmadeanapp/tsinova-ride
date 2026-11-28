package org.tsinova.offline;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;

/** Display preference only; independent of bike state, commands and service lifetime. */
final class DisplayOrientation {
    private static final String PREFERENCES="display_layout";
    private static final String LANDSCAPE="landscape";
    private DisplayOrientation(){}
    static void apply(Activity activity){
        boolean landscape=activity.getSharedPreferences(PREFERENCES,Context.MODE_PRIVATE).getBoolean(LANDSCAPE,false);
        activity.setRequestedOrientation(landscape?ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE:ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    }
    static void toggle(Activity activity){
        boolean landscape=activity.getResources().getConfiguration().orientation!=Configuration.ORIENTATION_LANDSCAPE;
        activity.getSharedPreferences(PREFERENCES,Context.MODE_PRIVATE).edit().putBoolean(LANDSCAPE,landscape).apply();
        apply(activity);
    }
}
