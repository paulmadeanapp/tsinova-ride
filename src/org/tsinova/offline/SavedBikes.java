package org.tsinova.offline;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.*;
import java.util.*;

public final class SavedBikes {
    public static final class Bike {
        public final String name,address,label;
        public final boolean encrypted;
        public Bike(String name,String address,String label,boolean encrypted){
            if(name==null||name.trim().isEmpty()||address==null||!address.matches("(?i)[0-9a-f]{2}(:[0-9a-f]{2}){5}"))throw new IllegalArgumentException("A Bluetooth name and valid address are required");
            if(encrypted)Protocol.key(name);
            this.name=name;this.address=address.toUpperCase(Locale.US);this.label=label==null||label.trim().isEmpty()?name:label.trim();this.encrypted=encrypted;
        }
    }
    private final SharedPreferences prefs;
    public SavedBikes(Context context){prefs=context.getSharedPreferences("controller",Context.MODE_PRIVATE);}
    public List<Bike> all(){
        List<Bike> result=new ArrayList<>();
        try{JSONArray a=new JSONArray(prefs.getString("bikes","[]"));for(int i=0;i<a.length();i++){JSONObject b=a.getJSONObject(i);try{result.add(new Bike(b.getString("name"),b.getString("address"),b.optString("label"),b.optBoolean("encrypted",true)));}catch(Exception ignored){}}}catch(Exception ignored){}
        return result;
    }
    public Bike selected(){String address=prefs.getString("selected","");for(Bike b:all())if(b.address.equals(address))return b;return null;}
    public void save(Bike bike){List<Bike> list=all();list.removeIf(b->b.address.equals(bike.address));list.add(bike);write(list);}
    public void select(Bike bike){prefs.edit().putString("selected",bike==null?"":bike.address).commit();}
    public void delete(Bike bike){List<Bike> list=all();list.removeIf(b->b.address.equals(bike.address));write(list);Bike selected=selected();if(prefs.getString("selected","").equals(bike.address)||selected==null)select(null);}
    private void write(List<Bike> bikes){
        JSONArray a=new JSONArray();for(Bike b:bikes)try{JSONObject j=new JSONObject();j.put("name",b.name);j.put("address",b.address);j.put("label",b.label);j.put("encrypted",b.encrypted);a.put(j);}catch(JSONException ignored){}
        prefs.edit().putString("bikes",a.toString()).commit();
    }
    public double trip(Bike b){try{return Double.parseDouble(prefs.getString("trip:"+b.address,"0"));}catch(Exception ignored){return 0;}}
    public void trip(Bike b,double km){prefs.edit().putString("trip:"+b.address,Double.toString(km)).commit();}
    public RangeLearner learning(Bike b){return new RangeLearner(prefs.getString("learning:"+b.address,""));}
    public void learning(Bike b,RangeLearner learner){prefs.edit().putString("learning:"+b.address,learner.encode()).commit();}
}
