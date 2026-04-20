package com.lhxydrv.lhxy_rfid;

/**
 * --
 * Created by 李凯 on 2019/6/25.
 */
public class lhxy_rfid {

    static {
        System.loadLibrary("rfid-lib");
    }

    //public native String RfidGetId();
    public native void RfidInit();
    public native void RfidWaitCardOff();
    public native byte[] RfidGetId();

}
