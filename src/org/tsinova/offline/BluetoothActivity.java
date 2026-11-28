package org.tsinova.offline;

import android.app.AlertDialog;
import android.bluetooth.BluetoothDevice;
import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class BluetoothActivity extends BoundActivity {
    private LinearLayout savedList,nearby;
    private TextView status;
    private Button scan;
    private final Map<String,Button> discovered=new LinkedHashMap<>();
    private String savedFingerprint="";
    private int dp(float n){return Ui.dp(this,n);}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);WindowAppearance.apply(this);DisplayOrientation.apply(this);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().setStatusBarColor(Ui.BG);getWindow().setNavigationBarColor(Ui.BG);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(Ui.BG);LinearLayout root=Ui.vertical(this);root.setPadding(dp(20),dp(20),dp(20),dp(32));scroll.addView(root);setContentView(scroll);
        Button back=Ui.button(this,"‹  Back to controller");root.addView(back,new LinearLayout.LayoutParams(-1,dp(48)));back.setOnClickListener(v->finish());
        TextView title=Ui.text(this,"Bluetooth",30,Ui.WHITE);title.setPadding(0,dp(24),0,dp(12));Ui.strong(title);root.addView(title);
        status=Ui.text(this,"Preparing Bluetooth…",14,Ui.MUTED);root.addView(status);
        heading(root,"SAVED BIKES");savedList=Ui.vertical(this);root.addView(savedList);
        TextView remember=Ui.text(this,"The selected bike is remembered. The app tries it automatically when opened, and keeps an active connection when the screen locks.",13,Ui.MUTED);remember.setPadding(0,dp(12),0,dp(20));root.addView(remember);
        heading(root,"FIND A BIKE");
        scan=Ui.button(this,"Search nearby Bluetooth devices");root.addView(scan,new LinearLayout.LayoutParams(-1,dp(52)));scan.setOnClickListener(v->withBluetooth(()->{if(service!=null){discovered.clear();nearby.removeAllViews();service.scan();}}));
        TextView help=Ui.text(this,"Wake the bike and stand nearby. Tap its Bluetooth name to save it. No account or QR scan is required.",13,Ui.MUTED);help.setPadding(0,dp(12),0,dp(12));root.addView(help);
        nearby=Ui.vertical(this);root.addView(nearby);
        heading(root,"CONNECTION & SUPPORT");
        Button disconnect=Ui.button(this,"Disconnect from bike");root.addView(disconnect,new LinearLayout.LayoutParams(-1,dp(48)));disconnect.setOnClickListener(v->{if(service!=null)service.disconnect();});
        Button settings=Ui.button(this,"Open phone Bluetooth settings");addButton(root,settings);settings.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS)));
        Button export=Ui.button(this,"Export connection diagnostics");addButton(root,export);export.setOnClickListener(v->export());
        TextView version=Ui.text(this,"TSINOVA Ride 0.3.5 · Standalone\n10-segment PO indicator · units unconfirmed\n50 km starting range · learns as you ride\nOffline · no account · no internet permission\n\nThe selector changes motor assistance, not a speed limit. N disables assistance. Test new controls while stationary with the driven wheel clear of the ground.",12,Ui.MUTED);version.setPadding(0,dp(20),0,0);root.addView(version);
        renderSaved();changed();
    }
    private void addButton(LinearLayout root,Button b){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.topMargin=dp(8);root.addView(b,p);}
    private void heading(LinearLayout root,String title){TextView t=Ui.text(this,title,12,Ui.LIME);Ui.strong(t);t.setPadding(0,dp(23),0,dp(12));root.addView(t);}
    @Override protected void ready(){changed();}
    @Override public void changed(){
        if(status==null)return;
        status.setText(service==null?"Preparing Bluetooth…":service.message());
        scan.setEnabled(service!=null&&!service.scanning());scan.setText(service!=null&&service.scanning()?"Searching for 12 seconds…":"Search nearby Bluetooth devices");
        StringBuilder fingerprint=new StringBuilder();SavedBikes.Bike selected=saved.selected();fingerprint.append(selected==null?"":selected.address);
        for(SavedBikes.Bike b:saved.all())fingerprint.append(b.address).append(b.label);
        if(!fingerprint.toString().equals(savedFingerprint)){savedFingerprint=fingerprint.toString();renderSaved();}
    }
    private void renderSaved(){
        if(savedList==null)return;savedList.removeAllViews();List<SavedBikes.Bike> list=saved.all();SavedBikes.Bike selected=saved.selected();
        if(list.isEmpty()){savedList.addView(Ui.text(this,"No saved bikes yet. Search below to add one.",14,Ui.MUTED));return;}
        for(SavedBikes.Bike bike:list){
            LinearLayout card=Ui.vertical(this);card.setPadding(dp(14),dp(14),dp(14),dp(12));card.setBackground(Ui.background(Ui.CARD,selected!=null&&selected.address.equals(bike.address)?Ui.LIME:Ui.LINE,14,this));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(10);savedList.addView(card,cp);
            card.addView(Ui.text(this,bike.label+(selected!=null&&selected.address.equals(bike.address)?"  · SELECTED":""),16,Ui.WHITE));
            TextView identity=Ui.text(this,bike.name+"\n"+bike.address,12,Ui.MUTED);identity.setPadding(0,dp(7),0,dp(10));card.addView(identity);
            LinearLayout row=Ui.horizontal(this);card.addView(row);
            Button use=Ui.button(this,"Connect / use");use.setTextColor(Ui.LIME);row.addView(use,new LinearLayout.LayoutParams(0,dp(48),1));use.setOnClickListener(v->{saved.select(bike);connectSelected();savedFingerprint="";changed();});
            Button edit=Ui.button(this,"Rename");LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(48),1);ep.leftMargin=dp(6);row.addView(edit,ep);edit.setOnClickListener(v->rename(bike));
            Button delete=Ui.button(this,"Delete");LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.leftMargin=dp(6);row.addView(delete,lp);delete.setOnClickListener(v->{if(service!=null)service.delete(bike);else saved.delete(bike);savedFingerprint="";changed();Toast.makeText(this,"Saved connection deleted",Toast.LENGTH_SHORT).show();});
        }
    }
    @Override public void found(BluetoothDevice device,String name,int rssi){
        String address=device.getAddress();Button b=discovered.get(address);
        if(b==null){b=Ui.button(this,"");discovered.put(address,b);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(76));p.bottomMargin=dp(8);nearby.addView(b,p);}
        b.setText((name==null?"Unnamed Bluetooth device":name)+"\n"+address+"  ·  "+rssi+" dBm");b.setTextSize(12);b.setOnClickListener(v->saveDiscovered(name,address));
    }
    private void saveDiscovered(String advertised,String address){
        LinearLayout fields=Ui.vertical(this);fields.setPadding(dp(20),dp(8),dp(20),0);
        EditText label=new EditText(this);label.setSingleLine(true);label.setHint("Friendly name (optional)");fields.addView(label);
        EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Exact Bluetooth name");if(advertised!=null)name.setText(advertised);fields.addView(name);
        TextView explanation=Ui.text(this,"The Bluetooth name supplies the encryption key. Only choose your own TSINOVA bike; its service will be checked before controls are enabled.",12,Ui.MUTED);fields.addView(explanation);
        CheckBox legacy=new CheckBox(this);legacy.setText("Legacy unencrypted bike (advanced)");legacy.setTextSize(12);fields.addView(legacy);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Save this bike").setMessage(address).setView(fields).setPositiveButton("Save & connect",null).setNegativeButton("Cancel",null).create();
        dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button->{
            try{SavedBikes.Bike bike=new SavedBikes.Bike(name.getText().toString().trim(),address,label.getText().toString(),!legacy.isChecked());saved.save(bike);saved.select(bike);if(service!=null)service.stopScan();connectSelected();dialog.dismiss();savedFingerprint="";changed();}
            catch(Exception error){name.setError(error.getMessage());}
        }));dialog.show();
    }
    private void rename(SavedBikes.Bike bike){EditText input=new EditText(this);input.setText(bike.label);input.setSingleLine(true);new AlertDialog.Builder(this).setTitle("Bike name").setView(input).setPositiveButton("Save",(d,w)->{saved.save(new SavedBikes.Bike(bike.name,bike.address,input.getText().toString(),bike.encrypted));savedFingerprint="";changed();}).setNegativeButton("Cancel",null).show();}
    private void export(){
        if(service==null)return;
        try(FileOutputStream out=new FileOutputStream(new File(getCacheDir(),"diagnostics-export.txt"))){out.write(service.diagnostics().getBytes(StandardCharsets.UTF_8));}
        catch(Exception error){Toast.makeText(this,"Could not prepare diagnostics: "+error.getMessage(),Toast.LENGTH_LONG).show();return;}
        Intent create=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain").putExtra(Intent.EXTRA_TITLE,"tsinova-controller-diagnostics.txt");try{startActivityForResult(create,20);}catch(Exception error){Toast.makeText(this,"No file picker available",Toast.LENGTH_LONG).show();}
    }
    @Override public void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==20&&result==RESULT_OK&&data!=null&&data.getData()!=null){
        try(InputStream in=new FileInputStream(new File(getCacheDir(),"diagnostics-export.txt"));OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IOException("No output stream");byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);Toast.makeText(this,"Diagnostics saved",Toast.LENGTH_SHORT).show();}
        catch(Exception error){Toast.makeText(this,"Export failed: "+error.getMessage(),Toast.LENGTH_LONG).show();}
    }}
    @Override public void onStop(){if(service!=null)service.stopScan();super.onStop();}
}
