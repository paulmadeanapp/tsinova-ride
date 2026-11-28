package org.tsinova.offline;

import android.Manifest;
import android.app.*;
import android.bluetooth.BluetoothDevice;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.os.*;
import org.json.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Owns the GATT link independently of either activity or the screen state. */
public final class ConnectionService extends Service implements BikeBle.Listener {
    public static final String CONNECT="org.tsinova.offline.CONNECT",DISCONNECT="org.tsinova.offline.DISCONNECT";
    private static final int NOTIFICATION=101;
    private final Binder binder=new LocalBinder();
    public final class LocalBinder extends Binder {public ConnectionService service(){return ConnectionService.this;}}
    public interface Observer {
        void changed();
        default void found(BluetoothDevice device,String name,int rssi) {}
    }
    private final List<Observer> observers=new ArrayList<>();
    private final Handler handler=new Handler(Looper.getMainLooper());
    private BikeBle ble;
    private SavedBikes saved;
    private PersistentLog logs;
    private SavedBikes.Bike active;
    private BikeData data;
    private TripMeter trip=new TripMeter(0);
    private RangeLearner learner=new RangeLearner();
    private PendingCommand pending;
    private long sequence=0,lastTripSaved=0;
    private String message="Choose a bike in Bluetooth to begin.";
    private boolean wanted=false,suppressClosed=false,foreground=false,scanning=false;
    private int retries=0;
    public BikeData data(){return data;}
    public PendingCommand pending(){return pending;}
    public SavedBikes.Bike active(){return active;}
    public boolean fresh(){return data!=null&&data.fresh(SystemClock.elapsedRealtime())&&ble.ready();}
    public boolean connecting(){return ble.linkOpen()&&!ble.ready();}
    public boolean connected(){return ble.ready();}
    public boolean scanning(){return scanning;}
    public boolean busy(){return pending!=null||ble.busy();}
    public String message(){return message;}
    public double trip(){return trip.km();}
    public RangeLearner learner(){return learner;}
    public void observe(Observer observer){if(!observers.contains(observer))observers.add(observer);observer.changed();}
    public void remove(Observer observer){observers.remove(observer);}
    private void changed(){for(Observer o:new ArrayList<>(observers))o.changed();}
    @Override public void onCreate(){
        super.onCreate();saved=new SavedBikes(this);logs=new PersistentLog(new File(getFilesDir(),"connection.log"),300000);ble=new BikeBle(this,this);
        NotificationManager manager=getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel("bike","Bike connection",NotificationManager.IMPORTANCE_LOW));
        log("SERVICE CREATED · app 0.3.5 · Android "+Build.VERSION.RELEASE+" · "+Build.MANUFACTURER+" "+Build.MODEL);
        handler.post(tick);
    }
    @Override public IBinder onBind(Intent intent){return binder;}
    public static boolean allowed(Context context){
        return Build.VERSION.SDK_INT<31?context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED:
            context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)==PackageManager.PERMISSION_GRANTED && context.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN)==PackageManager.PERMISSION_GRANTED;
    }
    public static void requestConnect(Context context){
        Intent intent=new Intent(context,ConnectionService.class).setAction(CONNECT);
        context.startForegroundService(intent);
    }
    @Override public int onStartCommand(Intent intent,int flags,int id){
        if(intent==null){stopSelf();return START_NOT_STICKY;}
        if(DISCONNECT.equals(intent.getAction())){disconnect();return START_NOT_STICKY;}
        if(!allowed(this)){status("Allow Nearby Devices permission, then reconnect.");stopSelf();return START_NOT_STICKY;}
        SavedBikes.Bike bike=saved.selected();
        if(bike==null){status("No saved bike selected. Open Bluetooth to choose one.");stopSelf();return START_NOT_STICKY;}
        wanted=true;showNotification();
        if(active==null||!active.address.equals(bike.address)||!ble.linkOpen())connect(bike);
        return START_NOT_STICKY; // no unattended reconnect after force-stop/process termination
    }
    private void connect(SavedBikes.Bike bike){
        handler.removeCallbacks(reconnect);
        persistTrip();suppressClosed=true;ble.stopScan();ble.close();suppressClosed=false;
        active=bike;data=null;pending=null;trip=new TripMeter(saved.trip(bike));learner=saved.learning(bike);lastTripSaved=0;
        log("CONNECT "+bike.name+" / "+bike.address+"; encrypted="+bike.encrypted);
        if(!ble.enabled()){status("Bluetooth is off. Turn it on to reconnect.");scheduleReconnect();return;}
        try{suppressClosed=true;ble.connectAddress(bike.address,bike.name,bike.encrypted);}catch(Exception error){status("Connection failed: "+error.getMessage());scheduleReconnect();}finally{suppressClosed=false;}
        changed();
    }
    public void disconnect(){
        wanted=false;handler.removeCallbacks(reconnect);persistTrip();ble.stopScan();ble.close();
        message="Disconnected. Your saved bike is remembered.";log(message);hideNotification();stopSelf();changed();
    }
    public void delete(SavedBikes.Bike bike){if(active!=null&&active.address.equals(bike.address))disconnect();saved.delete(bike);changed();}
    public void scan(){
        if(!allowed(this)){status("Allow Bluetooth permissions to search.");return;}
        try{scanning=true;log("SCAN requested");ble.scan();if(!ble.enabled())scanning=false;}catch(Exception error){scanning=false;status("Scan failed: "+error.getMessage());}changed();
    }
    public void stopScan(){ble.stopScan();scanning=false;changed();}
    @Override public void scanEnded(){scanning=false;if(data==null&&!ble.linkOpen())message="Search finished. Tap a device to save it, or search again.";log("SCAN finished");changed();}
    @Override public void device(BluetoothDevice device,String name,int rssi){for(Observer o:new ArrayList<>(observers))o.found(device,name,rssi);}
    @Override public void status(String text){message=text;log(text);if(foreground)showNotification();changed();}
    @Override public void closed(){
        persistTrip();trip.gap();learner.gap();data=null;pending=null;
        if(!suppressClosed){message="Bike disconnected. Reconnecting to the saved bike…";changed();scheduleReconnect();}
    }
    private void scheduleReconnect(){if(!wanted||active==null)return;handler.removeCallbacks(reconnect);long delay=Math.min(60000,5000L<<Math.min(retries++,4));log("Reconnect scheduled in "+delay+" ms");handler.postDelayed(reconnect,delay);}
    private final Runnable reconnect=()->{if(wanted&&active!=null&&!ble.linkOpen()&&allowed(this))connect(active);};
    @Override public void frame(String json){
        try{
            JSONObject j=new JSONObject(json);JSONArray list=j.getJSONArray("da");JSONObject a=list.getJSONObject(0);
            String light=a.get("lt").toString();if(!light.matches("[01]"))throw new IllegalArgumentException("Unexpected lamp value");
            BikeData next=new BikeData(a.getInt("be"),Double.parseDouble(a.get("sp").toString())/10.0,light.equals("1"),a.getInt("ge"),j.getInt("md"),j.get("ve").toString(),a.optString("st","?"),j.optString("su","?"),json,SystemClock.elapsedRealtime(),PowerIndicator.parse(a.opt("po")));
            boolean first=data==null;data=next;sequence++;retries=0;trip.sample(data.speed,data.received);
            if(learner.sample(data.battery,data.speed,data.gear,data.received)){
                if(active!=null)saved.learning(active,learner);
                log("RANGE MODEL UPDATED · "+learner.summary(data.gear).replace('\n',' '));
            }
            if(data.received-lastTripSaved>=2000){persistTrip();lastTripSaved=data.received;}
            log("TELEMETRY "+json);
            if(pending!=null&&pending.confirms(data,sequence)){message=pending.describe()+" confirmed by bike.";log(message);pending=null;}
            else if(pending==null&&first)message="Bike connected · controls ready";
            changed();
        }catch(Exception error){learner.gap();log("Ignored telemetry: "+error.getMessage()+" / "+json);}
    }
    public void light(boolean on){command(on,null);}
    public void gear(int gear){command(null,gear);}
    private void command(Boolean light,Integer gear){
        if(!fresh()||busy()||active==null){status("Waiting for fresh bike data before changing controls.");return;}
        try{
            PendingCommand request=new PendingCommand(light,gear,SystemClock.elapsedRealtime(),sequence);
            String json=Protocol.command(light==null?(data.light?"1":"0"):(light?"1":"0"),"1",gear==null?""+data.gear:""+gear,""+data.defaultGear,data.firmware);
            pending=request;log("REQUEST "+request.describe()+" · "+json);
            if(!ble.send(Protocol.encode(json,active.name,active.encrypted))){pending=null;status("Could not send command. Wait for Bluetooth and retry.");return;}
            message=request.describe()+" requested · waiting for bike";changed();
        }catch(Exception error){pending=null;status("Command not sent: "+error.getMessage());}
    }
    public void resetTrip(){trip.reset();if(active!=null)persistTrip();else if(saved.selected()!=null)saved.trip(saved.selected(),0);log("Trip reset by user");changed();}
    public void resetLearning(){learner=new RangeLearner();SavedBikes.Bike bike=active==null?saved.selected():active;if(bike!=null)saved.learning(bike,learner);log("Range learning reset to 50 km full-charge prior by user");changed();}
    private void persistTrip(){if(active!=null)saved.trip(active,trip.km());}
    private final Runnable tick=new Runnable(){public void run(){
        if(pending!=null&&pending.expired(SystemClock.elapsedRealtime())){message=pending.describe()+" not confirmed. Showing bike's reported settings.";log(message);pending=null;changed();}
        handler.postDelayed(this,500);
    }};
    private void showNotification(){
        Intent open=new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent content=PendingIntent.getActivity(this,1,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        PendingIntent stop=PendingIntent.getService(this,2,new Intent(this,ConnectionService.class).setAction(DISCONNECT),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(this,"bike").setSmallIcon(android.R.drawable.stat_sys_data_bluetooth).setContentTitle("TSINOVA · "+(active==null?"Connecting":active.label)).setContentText(ble!=null&&ble.ready()?"Bike connection stays active while screen is off":"Connecting to saved bike").setContentIntent(content).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder(null,"Disconnect",stop).build()).build();
        if(Build.VERSION.SDK_INT>=29)startForeground(NOTIFICATION,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);else startForeground(NOTIFICATION,n);
        foreground=true;
    }
    private void hideNotification(){stopForeground(STOP_FOREGROUND_REMOVE);foreground=false;}
    @Override public void log(String text){if(logs!=null)logs.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS",Locale.US).format(new Date())+" "+text+"\n");}
    public String diagnostics(){return "TSINOVA Ride 0.3.5 (standalone)\nAndroid "+Build.VERSION.RELEASE+"; "+Build.MANUFACTURER+" "+Build.MODEL+"\nSelected bike: "+(saved.selected()==null?"none":saved.selected().name+" / "+saved.selected().address)+"\nService running in foreground: "+foreground+"\nStatus: "+message+"\nRange model: "+learner.summary(data==null?0:data.gear).replace('\n',' ')+"\nCurrent telemetry: "+(data==null?"none":data.json)+"\n\nContains bike identifiers. Review before sharing.\n\n"+logs.snapshot();}
    @Override public void onDestroy(){wanted=false;persistTrip();handler.removeCallbacksAndMessages(null);suppressClosed=true;ble.stopScan();ble.close();observers.clear();hideNotification();log("SERVICE DESTROYED");super.onDestroy();}
}
