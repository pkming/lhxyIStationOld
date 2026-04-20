package com.lhxy.istationdevice.serialport;

/**
 * --
 * Created by 李凯 on 2018/11/16.
 */

public class SerialPortManager {

    public ProtocolGenerate crateTongdaProtocol() {
        return new TongDaProtocol();
    }

    public ProtocolGenerate crateHengWuProtocol() {
        return new HengWuProtocol();
    }

    public ProtocolGenerate crateLEDProtocol() {
        return new LEDProtocol();
    }

    public ProtocolGenerate crateLHXYProtocol() {
        return new LHXYProtocol();
    }

}
