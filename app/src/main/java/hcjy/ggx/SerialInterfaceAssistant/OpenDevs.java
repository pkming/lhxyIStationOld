package hcjy.ggx.SerialInterfaceAssistant;

public class OpenDevs implements IOpenDevs {
    static {
        System.loadLibrary("scan");
    }

    public void closePorts() {
        closePorts_native();
    }

    public native void closePorts_native();

    public int openPorts(String paramString, int paramInt) {
        return openPorts_native(paramString, paramInt);
    }

    public native int openPorts_native(String paramString, int paramInt);

    public String readMes() {
        return read_native();
    }

    public native String read_native();

    public int send(byte[] paramArrayOfByte) {
        return send_native(paramArrayOfByte);
    }

    public native int send_native(byte[] paramArrayOfByte);
}

/*
 * Location:
 * C:\Users\Administrator\Desktop\APK反编译工具及说明\APK反编译工具\jdgui\classes_dex2jar
 * .jar Qualified Name: hcjy.ggx.SerialInterfaceAssistant.OpenDevs JD-Core
 * Version: 0.5.4
 */