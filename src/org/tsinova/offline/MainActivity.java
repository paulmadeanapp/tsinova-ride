package org.tsinova.offline;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Switchable portrait and landscape controller layouts. Connection ownership lives exclusively in ConnectionService. */
public final class MainActivity extends BoundActivity {
    private TextView speed,trip,range,rangeHint,state,assistNote,level;
    private PowerGauge power;
    private Button bluetooth,light,reset;
    private BatteryGauge battery;
    private final Button[] gears=new Button[4];
    private final Handler handler=new Handler(Looper.getMainLooper());
    private float scale=1;
    private boolean initialConnect=false;
    private int dp(float n){return Ui.dp(this,n*scale);}
    @Override public void onCreate(Bundle bundle){
        super.onCreate(bundle);
        WindowAppearance.apply(this);
        DisplayOrientation.apply(this);
        renderLayout();
    }
    @Override public void onConfigurationChanged(android.content.res.Configuration configuration){
        super.onConfigurationChanged(configuration);
        renderLayout();
    }
    private void renderLayout(){
        boolean landscape=getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setNavigationBarColor(Ui.BG);getWindow().setStatusBarColor(Ui.BG);
        float height=getResources().getDisplayMetrics().heightPixels/getResources().getDisplayMetrics().density;
        scale=Math.max(.72f,Math.min(1f,landscape?(height-20)/360f:(height-32)/720f));
        LinearLayout root=Ui.vertical(this);root.setBackgroundColor(Ui.BG);root.setPadding(dp(22),dp(22),dp(22),dp(16));
        DisplayInsets.apply(root,null,landscape,dp(landscape?16:22),dp(landscape?10:22),dp(landscape?10:16));
        root.setOnApplyWindowInsetsListener((view,insets)->{DisplayInsets.apply(view,insets,landscape,dp(landscape?16:22),dp(landscape?10:22),dp(landscape?10:16));return insets;});
        setContentView(root);
        LinearLayout header=Ui.horizontal(this);root.addView(header,new LinearLayout.LayoutParams(-1,dp(46)));
        LinearLayout brand=Ui.vertical(this);header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView title=Ui.text(this,"TSINOVA",21*scale,Ui.WHITE);Ui.strong(title);brand.addView(title);
        TextView sub=Ui.text(this,"RIDE CONTROLLER",10*scale,Ui.MUTED);sub.setPadding(0,dp(4),0,0);brand.addView(sub);
        Button rotate=Ui.button(this,"↻");rotate.setTextSize(24*scale);rotate.setTextColor(Ui.BLUE);
        String rotateLabel=landscape?"Switch to portrait layout":"Switch to landscape layout";
        rotate.setContentDescription(rotateLabel);rotate.setTooltipText(rotateLabel);
        LinearLayout.LayoutParams rotateParams=new LinearLayout.LayoutParams(dp(44),dp(44));rotateParams.rightMargin=dp(6);header.addView(rotate,rotateParams);
        rotate.setOnClickListener(v->DisplayOrientation.toggle(this));
        bluetooth=Ui.button(this,"BLUETOOTH");bluetooth.setTextSize(11*scale);bluetooth.setTextColor(Ui.BLUE);bluetooth.setBackground(Ui.background(0xff18303d,0xff315569,24,this));header.addView(bluetooth,new LinearLayout.LayoutParams(dp(120),dp(44)));bluetooth.setContentDescription("Bluetooth: search and manage saved bikes");bluetooth.setOnClickListener(v->startActivity(new Intent(this,BluetoothActivity.class)));
        gap(root,12);
        battery=new BatteryGauge(this);root.addView(battery,new LinearLayout.LayoutParams(-1,dp(68)));
        LinearLayout hero=Ui.vertical(this);hero.setGravity(Gravity.CENTER);root.addView(hero,new LinearLayout.LayoutParams(-1,0,1));
        TextView speedLabel=Ui.text(this,"SPEED",12*scale,Ui.MUTED);hero.addView(speedLabel);
        speed=Ui.text(this,"—",108*scale,Ui.WHITE);speed.setTypeface(Typeface.create("sans-serif-condensed-light",Typeface.NORMAL));speed.setGravity(Gravity.CENTER);speed.setSingleLine(true);if(Build.VERSION.SDK_INT>=26)speed.setAutoSizeTextTypeUniformWithConfiguration(36,(int)(112*scale),2,android.util.TypedValue.COMPLEX_UNIT_SP);hero.addView(speed,new LinearLayout.LayoutParams(-1,0,1));
        TextView units=Ui.text(this,"KM/H",17*scale,Ui.MUTED);Ui.strong(units);hero.addView(units);
        power=new PowerGauge(this);
        LinearLayout.LayoutParams powerLayout=new LinearLayout.LayoutParams(-1,dp(48));powerLayout.topMargin=dp(6);hero.addView(power,powerLayout);
        LinearLayout stats=Ui.horizontal(this);root.addView(stats,new LinearLayout.LayoutParams(-1,dp(104)));
        LinearLayout tripCard=card();stats.addView(tripCard,new LinearLayout.LayoutParams(0,-1,1));
        TextView tripLabel=Ui.text(this,"TRIP",11*scale,Ui.MUTED);tripCard.addView(tripLabel);
        LinearLayout tripRow=Ui.horizontal(this);tripCard.addView(tripRow,new LinearLayout.LayoutParams(-1,0,1));
        trip=Ui.text(this,"0.00",32*scale,Ui.WHITE);tripRow.addView(trip);TextView tripUnit=Ui.text(this," km",12*scale,Ui.MUTED);tripRow.addView(tripUnit);
        reset=Ui.button(this,"RESET");reset.setTextSize(10*scale);reset.setContentDescription("Reset trip distance for the selected bike");tripCard.addView(reset,new LinearLayout.LayoutParams(-1,dp(34)));reset.setOnClickListener(v->{if(service!=null)service.resetTrip();});
        Space between=new Space(this);stats.addView(between,new LinearLayout.LayoutParams(dp(10),1));
        LinearLayout rangeCard=card();stats.addView(rangeCard,new LinearLayout.LayoutParams(0,-1,1));
        rangeCard.addView(Ui.text(this,"EST. RANGE",11*scale,Ui.MUTED));
        LinearLayout rangeRow=Ui.horizontal(this);rangeCard.addView(rangeRow,new LinearLayout.LayoutParams(-1,0,1));range=Ui.text(this,"—",32*scale,Ui.WHITE);rangeRow.addView(range);rangeRow.addView(Ui.text(this," km",12*scale,Ui.MUTED));
        rangeHint=Ui.text(this,"Starting · 50 km full",10*scale,Ui.MUTED);rangeCard.addView(rangeHint,new LinearLayout.LayoutParams(-1,dp(24)));rangeCard.setContentDescription("Estimated kilometres remaining. Tap to view range learning.");rangeCard.setFocusable(true);rangeCard.setOnClickListener(v->configureRange());
        gap(root,10);
        light=Ui.button(this,"HEADLIGHT                                      —");light.setTextSize(15*scale);Ui.strong(light);root.addView(light,new LinearLayout.LayoutParams(-1,dp(56)));light.setOnClickListener(v->{if(service!=null&&service.data()!=null)service.light(!service.data().light);});
        gap(root,12);
        LinearLayout assistHeader=Ui.horizontal(this);root.addView(assistHeader,new LinearLayout.LayoutParams(-1,dp(24)));
        TextView assistLabel=Ui.text(this,"ASSIST / POWER",12*scale,Ui.MUTED);Ui.strong(assistLabel);assistHeader.addView(assistLabel,new LinearLayout.LayoutParams(0,-2,1));level=Ui.text(this,"—",11*scale,Ui.LIME);assistHeader.addView(level);
        LinearLayout selector=Ui.horizontal(this);root.addView(selector,new LinearLayout.LayoutParams(-1,dp(64)));
        String[] labels={"N","1","2","S"};
        for(int i=0;i<4;i++){
            final int g=i;Button b=Ui.button(this,labels[i]);gears[i]=b;b.setTextSize(29*scale);b.setContentDescription(new String[]{"No motor assistance","Easy assistance","Fast assistance","Maximum assistance"}[i]);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);if(i>0)lp.leftMargin=dp(8);selector.addView(b,lp);b.setOnClickListener(v->{if(service!=null)service.gear(g);});
        }
        assistNote=Ui.text(this,"Connect a bike to choose assistance",11*scale,Ui.MUTED);assistNote.setGravity(Gravity.CENTER);root.addView(assistNote,new LinearLayout.LayoutParams(-1,dp(28)));
        gap(root,8);
        View rule=new View(this);rule.setBackgroundColor(Ui.LINE);root.addView(rule,new LinearLayout.LayoutParams(-1,dp(1)));
        state=Ui.text(this,"Open Bluetooth to select your bike.",11*scale,Ui.MUTED);state.setPadding(0,dp(10),0,0);state.setMaxLines(3);root.addView(state,new LinearLayout.LayoutParams(-1,dp(44)));
        if(landscape)layoutLandscape(root,header,hero,stats,tripCard,rangeCard,assistHeader,selector,rule);
        changed();
    }
    private LinearLayout card(){LinearLayout c=Ui.vertical(this);c.setPadding(dp(13),dp(13),dp(13),dp(8));c.setBackground(Ui.background(Ui.CARD,0,14,this));return c;}
    private void gap(LinearLayout root,int n){root.addView(new Space(this),new LinearLayout.LayoutParams(1,dp(n)));}
    // Reparent the existing widgets; their listeners and data/command bindings are retained.
    private void layoutLandscape(LinearLayout root,LinearLayout header,LinearLayout hero,LinearLayout stats,LinearLayout tripCard,LinearLayout rangeCard,LinearLayout assistHeader,LinearLayout selector,View rule){
        root.removeAllViews();root.setPadding(dp(16),dp(10),dp(16),dp(10));
        place(root,header,new LinearLayout.LayoutParams(-1,dp(44)));
        bluetooth.setLayoutParams(new LinearLayout.LayoutParams(dp(120),dp(40)));
        gap(root,6);
        LinearLayout body=Ui.horizontal(this);body.setGravity(Gravity.TOP);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout left=Ui.vertical(this);body.addView(left,new LinearLayout.LayoutParams(0,-1,1));
        body.addView(new Space(this),new LinearLayout.LayoutParams(dp(16),1));
        LinearLayout right=Ui.vertical(this);body.addView(right,new LinearLayout.LayoutParams(0,-1,1.25f));
        place(left,battery,new LinearLayout.LayoutParams(-1,dp(64)));gap(left,6);
        place(left,hero,new LinearLayout.LayoutParams(-1,0,1));
        tripCard.setPadding(dp(12),dp(8),dp(12),dp(6));rangeCard.setPadding(dp(12),dp(8),dp(12),dp(6));
        place(right,stats,new LinearLayout.LayoutParams(-1,0,1));gap(right,6);
        place(right,light,new LinearLayout.LayoutParams(-1,dp(44)));gap(right,6);
        place(right,assistHeader,new LinearLayout.LayoutParams(-1,dp(20)));
        place(right,selector,new LinearLayout.LayoutParams(-1,dp(52)));
        place(right,assistNote,new LinearLayout.LayoutParams(-1,dp(22)));
        gap(root,4);place(root,rule,new LinearLayout.LayoutParams(-1,dp(1)));
        state.setPadding(0,dp(5),0,0);state.setMaxLines(2);
        place(root,state,new LinearLayout.LayoutParams(-1,dp(32)));
    }
    private void place(LinearLayout parent,View child,LinearLayout.LayoutParams params){
        if(child.getParent() instanceof ViewGroup)((ViewGroup)child.getParent()).removeView(child);
        parent.addView(child,params);
    }
    @Override protected void ready(){changed();if(!initialConnect){initialConnect=true;if(saved.selected()!=null&&ConnectionService.allowed(this)&&!service.connected()&&!service.connecting())connectSelected();}}
    @Override public void onStart(){super.onStart();handler.removeCallbacks(tick);handler.post(tick);}
    @Override public void onStop(){handler.removeCallbacks(tick);super.onStop();}
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);}
    private final Runnable tick=new Runnable(){public void run(){changed();handler.postDelayed(this,500);}};
    @Override public void changed(){
        if(speed==null)return;
        BikeData data=service==null?null:service.data();boolean fresh=service!=null&&service.fresh();boolean busy=service!=null&&service.busy();
        SavedBikes.Bike selected=saved.selected();
        bluetooth.setText(service!=null&&service.connected()?"●  CONNECTED":service!=null&&service.connecting()?"CONNECTING…":"BLUETOOTH");
        battery.value=data==null?-1:data.battery;battery.stale=data!=null&&!fresh;battery.invalidate();
        speed.setText(fresh?String.format(Locale.US,"%.1f",data.speed):"—");
        power.value=fresh?data.power:null;power.invalidate();
        power.setContentDescription(power.value==null?"Bike power indicator unavailable":"Raw bike power indicator "+power.value+", "+PowerIndicator.litSegments(power.value)+" of 10 segments. Units unconfirmed; not watts.");
        double km=service!=null&&service.active()!=null?service.trip():selected==null?0:saved.trip(selected);
        trip.setText(String.format(Locale.US,"%.2f",km));reset.setEnabled(selected!=null);reset.setAlpha(selected==null?.45f:1);
        RangeLearner model=service!=null&&service.active()!=null?service.learner():selected==null?new RangeLearner():saved.learning(selected);
        double estimate=data==null?Double.NaN:model.remainingKm(data.battery,data.gear);
        rangeHint.setText(model.stage(data==null?0:data.gear));
        range.setText(fresh&&!Double.isNaN(estimate)?String.format(Locale.US,"%.0f",estimate):"—");
        PendingCommand request=service==null?null:service.pending();
        light.setEnabled(fresh&&!busy);light.setAlpha(fresh?1:.45f);light.setText("HEADLIGHT                          "+(request!=null&&request.light!=null?"WAIT…":data==null?"—":data.light?"ON":"OFF"));light.setTextColor(data!=null&&data.light?Ui.LIME:Ui.WHITE);light.setBackground(Ui.background(Ui.CARD,data!=null&&data.light?Ui.LIME:Ui.LINE,14,this));
        for(int i=0;i<4;i++){
            boolean current=data!=null&&data.gear==i;boolean waiting=request!=null&&request.gear!=null&&request.gear==i;
            gears[i].setEnabled(fresh&&!busy);gears[i].setAlpha(fresh?1:.45f);gears[i].setTextColor(current?Ui.BG:Ui.WHITE);gears[i].setSelected(current);
            gears[i].setBackground(Ui.background(current?Ui.LIME:Ui.CARD,waiting?Ui.AMBER:current?0:Ui.LINE,12,this));
        }
        level.setText(data==null?"—":"LEVEL "+gear(data.gear));
        assistNote.setText(request!=null?request.describe()+" · waiting for bike":data==null?"N Off  ·  1 Easy  ·  2 Fast  ·  S Maximum":new String[]{"NO MOTOR ASSISTANCE","EASY ASSISTANCE","FAST ASSISTANCE","MAXIMUM ASSISTANCE"}[data.gear]);assistNote.setTextColor(request!=null?Ui.AMBER:data==null?Ui.MUTED:Ui.LIME);
        state.setText(service==null?"Preparing Bluetooth…":data!=null&&!fresh?"Bike data is stale · waiting for fresh telemetry":service.message());
        state.setTextColor(fresh?Ui.WHITE:Ui.MUTED);
    }
    private String gear(int g){return g==0?"N":g==3?"S":""+g;}
    private void configureRange(){
        SavedBikes.Bike bike=saved.selected();if(bike==null){new AlertDialog.Builder(this).setMessage("Choose and save a bike in Bluetooth first.").setPositiveButton("Bluetooth",(d,w)->startActivity(new Intent(this,BluetoothActivity.class))).setNegativeButton("Cancel",null).show();return;}
        RangeLearner model=service!=null&&service.active()!=null?service.learner():saved.learning(bike);
        int currentGear=service!=null&&service.data()!=null?service.data().gear:0;
        new AlertDialog.Builder(this).setTitle("Range learning").setMessage(model.summary(currentGear)+"\n\nStarts at 50 km on a full battery. The estimate scales with battery percentage and gradually adjusts using recorded riding.\n\nLearning needs at least a 10-point battery drop, 1 km travelled and 5 minutes of continuous data per accepted window. Charging, data gaps and abrupt battery jumps are excluded.\n\nHills, wind, load and battery condition still affect actual range.")
            .setPositiveButton("Close",null).setNeutralButton("Reset learning",(d,w)->new AlertDialog.Builder(this).setTitle("Reset range learning?").setMessage("Return this bike's full-charge starting estimate to 50 km and clear its learned consumption. Trip distance is kept.")
                .setNegativeButton("Cancel",null).setPositiveButton("Reset",(confirm,which)->{if(service!=null)service.resetLearning();else saved.learning(bike,new RangeLearner());changed();}).show()).show();
    }

    private static final class PowerGauge extends View {
        Integer value=null;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        PowerGauge(android.content.Context context){super(context);setContentDescription("Bike power indicator unavailable");setTooltipText("Raw PO on the former app's 0–100 scale. Nearest 10 per segment; 95–100 fills all ten. Not watts or measured rider power.");}
        @Override protected void onDraw(Canvas canvas){
            float density=getResources().getDisplayMetrics().density,w=getWidth(),h=getHeight(),pad=w*.038f;
            paint.setColor(Ui.CARD);canvas.drawRoundRect(0,0,w,h,14*density,14*density,paint);
            paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));paint.setColor(Ui.MUTED);paint.setTextSize(h*.23f);canvas.drawText("POWER (PO)",pad,h*.38f,paint);
            paint.setColor(value==null||value==0?Ui.MUTED:Ui.LIME);paint.setTextSize(h*.34f);paint.setTextAlign(Paint.Align.RIGHT);canvas.drawText(value==null?"—":value.toString(),w-pad,h*.43f,paint);paint.setTextAlign(Paint.Align.LEFT);
            int lit=PowerIndicator.litSegments(value);float bar=(w-2*pad)/10,gap=bar*.15f;
            for(int i=0;i<10;i++){float x=pad+i*bar;paint.setColor(i<lit?Ui.LIME:Ui.LINE);canvas.drawRoundRect(x,h*.65f,x+bar-gap,h*.85f,3*density,3*density,paint);}
        }
    }

    private static final class BatteryGauge extends View {
        int value=-1;boolean stale=false;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        BatteryGauge(android.content.Context c){super(c);setContentDescription("Bike battery level");}
        @Override protected void onDraw(Canvas canvas){
            float density=getResources().getDisplayMetrics().density;float w=getWidth(),h=getHeight(),pad=w*.038f;paint.setColor(Ui.CARD);canvas.drawRoundRect(0,0,w,h,14*density,14*density,paint);
            paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));paint.setColor(Ui.MUTED);paint.setTextSize(h*.15f);canvas.drawText("BATTERY"+(stale?" · LAST REPORTED":""),pad,h*.31f,paint);
            paint.setTextSize(h*.32f);paint.setColor(value<0?Ui.MUTED:value<=20?Ui.AMBER:Ui.LIME);String label=value<0?"—":value+"%";paint.setTextAlign(Paint.Align.RIGHT);canvas.drawText(label,w-pad,h*.40f,paint);paint.setTextAlign(Paint.Align.LEFT);
            float bar=(w-2*pad)/10,gap=bar*.15f;
            for(int i=0;i<10;i++){float x=pad+i*bar;paint.setColor(Ui.LINE);canvas.drawRoundRect(x,h*.61f,x+bar-gap,h*.79f,3*density,3*density,paint);float fill=value<0?0:Math.max(0,Math.min(1,value/10f-i));if(fill>0){paint.setColor(value<=20?Ui.AMBER:Ui.LIME);canvas.drawRoundRect(x,h*.61f,x+(bar-gap)*fill,h*.79f,3*density,3*density,paint);}}
            setContentDescription(value<0?"Battery unavailable":"Bike battery "+value+" percent"+(stale?", last reported":""));
        }
    }
}
