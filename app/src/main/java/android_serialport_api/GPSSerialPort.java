package android_serialport_api;

/**
 * --
 * Created by 李凯 on 2019/5/27.
 */
public class GPSSerialPort extends SerialHelper{

    public GPSSerialPort(){
        super("/dev/ttyS2");
    }

    @Override
    protected void onDataReceived(ComBean paramComBean) {

    }


}
