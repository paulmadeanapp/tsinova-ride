package org.tsinova.offline;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Window;
import android.view.WindowManager;

/** Colour the window/decor/system-bar surroundings without changing layout or bike behaviour. */
final class WindowAppearance {
    private WindowAppearance(){}
    static void apply(Activity activity){
        Window window=activity.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Ui.BG));
        window.getDecorView().setBackgroundColor(Ui.BG);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(Ui.BG);
        window.setNavigationBarColor(Ui.BG);
        if(Build.VERSION.SDK_INT>=28)window.setNavigationBarDividerColor(Ui.BG);
        if(Build.VERSION.SDK_INT>=29){
            window.setStatusBarContrastEnforced(false);
            window.setNavigationBarContrastEnforced(false);
        }
    }
}
