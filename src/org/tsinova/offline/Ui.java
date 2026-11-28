package org.tsinova.offline;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public final class Ui {
    public static final int BG=0xff091116,CARD=0xff14212a,LINE=0xff2b3b45,WHITE=0xfff3f7f8,MUTED=0xff91a5b1,LIME=0xffb8f269,BLUE=0xff78caff,AMBER=0xfff5c46d;
    public static int dp(Context c,float n){return (int)(n*c.getResources().getDisplayMetrics().density+.5f);}
    public static GradientDrawable background(int color,int stroke,float radius,Context c){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(c,radius));if(stroke!=0)d.setStroke(dp(c,1),stroke);return d;}
    public static TextView text(Context c,String value,float size,int color){TextView v=new TextView(c);v.setText(value);v.setTextSize(size);v.setTextColor(color);v.setFontFeatureSettings("tnum");v.setIncludeFontPadding(false);return v;}
    public static Button button(Context c,String label){Button b=new Button(c);b.setAllCaps(false);b.setText(label);b.setTextSize(14);b.setTextColor(WHITE);b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(c,10),0,dp(c,10),0);b.setBackground(background(CARD,LINE,12,c));return b;}
    public static LinearLayout vertical(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);return l;}
    public static LinearLayout horizontal(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    public static void strong(TextView t){t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));}
    private Ui(){}
}
