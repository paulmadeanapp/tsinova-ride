package org.tsinova.offline;

import android.os.Build;
import android.view.DisplayCutout;
import android.view.View;
import android.view.WindowInsets;

/** Dashboard safe padding only; no bike, command or service dependencies. */
final class DisplayInsets {
    private DisplayInsets(){}
    static void apply(View view,WindowInsets insets,boolean landscape,int horizontal,int topMargin,int bottomMargin){
        int left=0,top=0,right=0,bottom=0;
        if(insets!=null){
            left=insets.getSystemWindowInsetLeft();top=insets.getSystemWindowInsetTop();
            right=insets.getSystemWindowInsetRight();bottom=insets.getSystemWindowInsetBottom();
        }
        boolean cameraOnRight=false;
        if(Build.VERSION.SDK_INT>=28){
            // The root can retain cutout information that an ancestor consumed from dispatch.
            WindowInsets rootInsets=view.getRootWindowInsets();
            DisplayCutout cutout=insets==null?null:insets.getDisplayCutout();
            if(cutout==null&&rootInsets!=null)cutout=rootInsets.getDisplayCutout();
            if(cutout!=null){
                left=Math.max(left,cutout.getSafeInsetLeft());top=Math.max(top,cutout.getSafeInsetTop());
                right=Math.max(right,cutout.getSafeInsetRight());bottom=Math.max(bottom,cutout.getSafeInsetBottom());
                cameraOnRight=cutout.getSafeInsetRight()>0&&cutout.getSafeInsetLeft()==0;
            }
        }
        if(landscape){
            // Some small phones expose the camera without reporting usable cutout insets.
            // Fixed landscape puts the A18 camera on the left; reserve a conservative strip.
            int cameraMargin=Ui.dp(view.getContext(),64);
            if(cameraOnRight)right=Math.max(right,cameraMargin);
            else left=Math.max(left,cameraMargin);
        }
        view.setPadding(horizontal+left,topMargin+top,horizontal+right,bottomMargin+bottom);
    }
}
