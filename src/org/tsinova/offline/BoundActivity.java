package org.tsinova.offline;

import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.widget.Toast;

public abstract class BoundActivity extends Activity implements ConnectionService.Observer {
    protected ConnectionService service;
    protected SavedBikes saved;
    private boolean bound=false,visible=false;
    private Runnable permissionAction;
    private final ServiceConnection connection=new ServiceConnection(){
        public void onServiceConnected(ComponentName name,IBinder binder){service=((ConnectionService.LocalBinder)binder).service();if(visible)service.observe(BoundActivity.this);ready();}
        public void onServiceDisconnected(ComponentName name){service=null;changed();}
    };
    protected abstract void ready();
    @Override public void onCreate(Bundle state){super.onCreate(state);saved=new SavedBikes(this);bound=bindService(new Intent(this,ConnectionService.class),connection,BIND_AUTO_CREATE);}
    @Override public void onStart(){super.onStart();visible=true;if(service!=null){service.log(getClass().getSimpleName()+" visible; connection owned by service");service.observe(this);}}
    @Override public void onStop(){visible=false;if(service!=null){service.log(getClass().getSimpleName()+" hidden; keeping bike connection active");service.remove(this);}super.onStop();}
    @Override public void onDestroy(){if(service!=null)service.remove(this);if(bound)unbindService(connection);super.onDestroy();}
    protected void withBluetooth(Runnable action){
        if(ConnectionService.allowed(this)){action.run();return;}
        permissionAction=action;
        requestPermissions(Build.VERSION.SDK_INT>=31?new String[]{Manifest.permission.BLUETOOTH_SCAN,Manifest.permission.BLUETOOTH_CONNECT}:new String[]{Manifest.permission.ACCESS_FINE_LOCATION},12);
    }
    protected void connectSelected(){
        withBluetooth(()->{try{ConnectionService.requestConnect(this);if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},13);}catch(Exception error){Toast.makeText(this,"Could not start connection: "+error.getMessage(),Toast.LENGTH_LONG).show();}});
    }
    @Override public void onRequestPermissionsResult(int request,String[] names,int[] results){super.onRequestPermissionsResult(request,names,results);if(request==12){Runnable next=permissionAction;permissionAction=null;if(ConnectionService.allowed(this)&&next!=null)next.run();else Toast.makeText(this,"Nearby Devices permission is needed for Bluetooth.",Toast.LENGTH_LONG).show();}}
}
