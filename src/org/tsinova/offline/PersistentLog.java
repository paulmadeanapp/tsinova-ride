package org.tsinova.offline;

import java.io.*;
import java.nio.charset.StandardCharsets;

/** Bounded on-device log. Every append survives an ordinary app restart. */
public final class PersistentLog {
    private final File file;
    private final int limit;
    private final StringBuilder content=new StringBuilder();
    private String error="";
    public PersistentLog(File file,int limit) {
        this.file=file;this.limit=limit;
        try {
            if(file.exists()) {
                try(RandomAccessFile in=new RandomAccessFile(file,"r")) {
                    long skip=Math.max(0,in.length()-limit);in.seek(skip);
                    byte[] bytes=new byte[(int)(in.length()-skip)];in.readFully(bytes);
                    String previous=new String(bytes,StandardCharsets.UTF_8);
                    if(skip>0){int newline=previous.indexOf('\n');previous=newline<0?"":previous.substring(newline+1);}
                    content.append(previous);
                }
            }
        }catch(IOException failure){error=failure.toString();}
    }
    public synchronized void append(String line) {
        content.append(line);
        boolean trim=content.length()>limit;
        if(trim) {
            int start=content.length()-limit;int newline=content.indexOf("\n",start);
            content.delete(0,newline<0?start:newline+1);
        }
        try {
            // Compact occasionally instead of rewriting the file for each BLE fragment.
            if(file.length()>limit*2L || line.length()>limit) {
                try(FileOutputStream out=new FileOutputStream(file,false)){out.write(content.toString().getBytes(StandardCharsets.UTF_8));}
            } else {
                try(FileOutputStream out=new FileOutputStream(file,true)){out.write(line.getBytes(StandardCharsets.UTF_8));}
            }
            error="";
        }catch(IOException failure){error=failure.toString();}
    }
    public synchronized String snapshot(){return (error.isEmpty()?"":"LOG STORAGE ERROR: "+error+"\n")+content;}
}
