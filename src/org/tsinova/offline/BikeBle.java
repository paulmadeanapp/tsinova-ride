package org.tsinova.offline;

import android.bluetooth.*;
import android.bluetooth.le.*;
import android.content.Context;
import android.os.*;
import java.util.*;

@SuppressWarnings("deprecation")
public final class BikeBle {
    public interface Listener {
        void device(BluetoothDevice device,String name,int rssi);
        void status(String text);
        void frame(String json);
        void closed();
        void log(String text);
        default void scanEnded() {}
    }
    private final Context context;
    private final Listener listener;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final BluetoothAdapter adapter;
    private BluetoothLeScanner scanner;
    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic write;
    private Protocol.Stream stream;
    private final ArrayDeque<byte[]> queue=new ArrayDeque<>();
    private boolean scanning=false,subscribed=false,busy=false,waitingForWrite=false;
    private int generation=0;
    public BikeBle(Context context,Listener listener) {
        this.context=context;this.listener=listener;
        BluetoothManager manager=(BluetoothManager)context.getSystemService(Context.BLUETOOTH_SERVICE);
        adapter=manager==null?null:manager.getAdapter();
    }
    public boolean enabled(){return adapter!=null && adapter.isEnabled();}
    public void scan() {
        stopScan();
        if(!enabled()){listener.status("Turn Bluetooth on, then scan again.");return;}
        scanner=adapter.getBluetoothLeScanner();
        if(scanner==null){listener.status("Bluetooth scanner unavailable.");return;}
        scanning=true;
        scanner.startScan(null,new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),scanCallback);
        listener.status("Scanning nearby devices for 12 seconds…");
        handler.postDelayed(stopScanRunnable,12000);
    }
    private final Runnable stopScanRunnable=()->stopScan();
    public void stopScan() {
        handler.removeCallbacks(stopScanRunnable);
        if(scanning && scanner!=null){try{scanner.stopScan(scanCallback);}catch(SecurityException ignored){}}
        boolean wasScanning=scanning;scanning=false;if(wasScanning)listener.scanEnded();
    }
    private final ScanCallback scanCallback=new ScanCallback() {
        @Override public void onScanResult(int type,ScanResult result) {
            if(!scanning)return;
            String name=result.getScanRecord()==null?null:result.getScanRecord().getDeviceName();
            if(name==null)try{name=result.getDevice().getName();}catch(SecurityException ignored){}
            String finalName=name;
            handler.post(()->{if(scanning)listener.device(result.getDevice(),finalName,result.getRssi());});
        }
        @Override public void onScanFailed(int error){handler.post(()->{scanning=false;listener.scanEnded();listener.status("Scan failed ("+error+"). Check Bluetooth permission and retry.");});}
    };
    public void connect(BluetoothDevice device,String name,boolean encrypted) {
        close();stopScan();stream=new Protocol.Stream(name,encrypted);
        listener.status("Connecting to "+name+"…");
        gatt=device.connectGatt(context,false,callback,BluetoothDevice.TRANSPORT_LE);
        int token=generation;
        handler.postDelayed(()->{if(token==generation && !subscribed){listener.status("Connection timed out. Wake the bike, close the original app, and retry.");close();}},20000);
    }
    public void connectAddress(String address,String name,boolean encrypted) {
        if(adapter==null)throw new IllegalStateException("Bluetooth is unavailable");
        connect(adapter.getRemoteDevice(address),name,encrypted);
    }
    public boolean linkOpen(){return gatt!=null;}
    public boolean ready(){return subscribed;}
    private final BluetoothGattCallback callback=new BluetoothGattCallback() {
        @Override public void onConnectionStateChange(BluetoothGatt source,int status,int state) {
            handler.post(()->{
                if(source!=gatt)return;
                if(status==BluetoothGatt.GATT_SUCCESS && state==BluetoothProfile.STATE_CONNECTED) {
                    listener.status("Connected; discovering bike service…");
                    if(!source.discoverServices())fail("Service discovery could not start.");
                } else if(state==BluetoothProfile.STATE_DISCONNECTED || status!=BluetoothGatt.GATT_SUCCESS) {
                    fail("Disconnected (Bluetooth status "+status+").");
                }
            });
        }
        @Override public void onServicesDiscovered(BluetoothGatt source,int status) {
            handler.post(()->{
                if(source!=gatt)return;
                BluetoothGattService service=source.getService(Protocol.SERVICE);
                if(status!=BluetoothGatt.GATT_SUCCESS || service==null){fail("This device does not expose the TSINOVA FF00 service.");return;}
                BluetoothGattCharacteristic notify=service.getCharacteristic(Protocol.NOTIFY);
                write=service.getCharacteristic(Protocol.WRITE);
                if(notify==null || write==null || (write.getProperties()&(BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE|BluetoothGattCharacteristic.PROPERTY_WRITE))==0) {fail("Bike control characteristics are missing or not writable.");return;}
                BluetoothGattDescriptor cccd=notify.getDescriptor(Protocol.CCCD);
                if(cccd==null || !source.setCharacteristicNotification(notify,true)){fail("Bike notifications could not be enabled.");return;}
                cccd.setValue((notify.getProperties()&BluetoothGattCharacteristic.PROPERTY_NOTIFY)!=0?BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE:BluetoothGattDescriptor.ENABLE_INDICATION_VALUE);
                if(!source.writeDescriptor(cccd))fail("Bike notification subscription failed.");
            });
        }
        @Override public void onDescriptorWrite(BluetoothGatt source,BluetoothGattDescriptor descriptor,int status) {
            handler.post(()->{
                if(source!=gatt || !descriptor.getUuid().equals(Protocol.CCCD))return;
                if(status!=BluetoothGatt.GATT_SUCCESS){fail("Notification setup failed ("+status+").");return;}
                subscribed=true;listener.status("Waiting for bike telemetry; controls unlock after valid data arrives.");
                int token=generation;
                handler.postDelayed(()->{if(token==generation)listener.log("If no telemetry has appeared, verify the exact Bluetooth name/key. Export diagnostics for analysis.");},20000);
            });
        }
        @Override public void onCharacteristicChanged(BluetoothGatt source,BluetoothGattCharacteristic characteristic) {
            received(source,characteristic,characteristic.getValue());
        }
        @Override public void onCharacteristicChanged(BluetoothGatt source,BluetoothGattCharacteristic characteristic,byte[] value) {
            received(source,characteristic,value);
        }
        @Override public void onCharacteristicWrite(BluetoothGatt source,BluetoothGattCharacteristic characteristic,int status) {
            handler.post(()->{
                if(source!=gatt)return;
                if(status!=BluetoothGatt.GATT_SUCCESS){fail("Bluetooth rejected a command fragment ("+status+"). Reconnect before retrying.");return;}
                if(waitingForWrite){waitingForWrite=false;handler.removeCallbacks(writeTimeout);handler.postDelayed(pumpRunnable,80);}
            });
        }
    };
    private void received(BluetoothGatt source,BluetoothGattCharacteristic characteristic,byte[] data) {
        if(!Protocol.NOTIFY.equals(characteristic.getUuid()) || data==null)return;
        byte[] copy=data.clone();
        handler.post(()->{
            if(source!=gatt || stream==null)return;
            listener.log("RX "+hex(copy));
            try{for(String json:stream.feed(copy))listener.frame(json);}
            catch(Exception error){listener.log("Decode: "+error.getMessage());}
        });
    }
    public boolean send(byte[] data) {
        if(!subscribed || gatt==null || write==null || busy)return false;
        queue.addAll(Protocol.chunks(data));busy=true;pump();return true;
    }
    private void pump() {
        if(gatt==null || write==null){queue.clear();busy=false;return;}
        byte[] packet=queue.poll();if(packet==null){busy=false;return;}
        boolean noResponse=(write.getProperties()&BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE)!=0;
        waitingForWrite=!noResponse;
        write.setWriteType(noResponse?BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE:BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
        write.setValue(packet);
        if(!gatt.writeCharacteristic(write)){fail("Bluetooth could not queue the command. Reconnect before retrying.");return;}
        listener.log("TX "+hex(packet));
        if(noResponse)handler.postDelayed(pumpRunnable,80); // original sends 20 bytes every 50 ms
        else handler.postDelayed(writeTimeout,3000);
    }
    private final Runnable pumpRunnable=()->pump();
    private final Runnable writeTimeout=()->{if(waitingForWrite)fail("Bluetooth write timed out. Reconnect before retrying.");};
    public boolean busy(){return busy;}
    private void fail(String message){close();listener.status(message);}
    public void close() {
        generation++;subscribed=false;busy=false;waitingForWrite=false;write=null;stream=null;queue.clear();handler.removeCallbacks(pumpRunnable);handler.removeCallbacks(writeTimeout);
        BluetoothGatt old=gatt;gatt=null;
        if(old!=null){try{old.disconnect();old.close();}catch(SecurityException ignored){}}
        listener.closed();
    }
    public static String hex(byte[] data){StringBuilder b=new StringBuilder();for(byte v:data)b.append(String.format(java.util.Locale.US,"%02x",v&255));return b.toString();}
}
