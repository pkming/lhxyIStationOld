package android_serialport_api;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public abstract class SerialHelper {
    private byte[] _bLoopData;
    private boolean _isOpen = false;
    private int iBaudRate = 9600;
    private int iDelay;
    private InputStream mInputStream;
    private OutputStream mOutputStream;
    private ReadThread mReadThread;
    private SerialPort mSerialPort;
    private String sPort = "/dev/s3c2410_serial0";

    public SerialHelper() {
        this("/dev/ttyS3", 9600);
    }

    public SerialHelper(String paramString) {
        this(paramString, 9600);
    }

    public SerialHelper(String paramString, int paramInt) {
        byte[] arrayOfByte = new byte[1];
        arrayOfByte[0] = 48;
        this._bLoopData = arrayOfByte;
        this.iDelay = 500;
        this.sPort = paramString;
        this.iBaudRate = paramInt;
    }

    public SerialHelper(String paramString1, String paramString2) {
        this(paramString1, Integer.parseInt(paramString2));
    }

    public void close() {
        this._isOpen = false;
        if (this.mReadThread != null) {
            this.mReadThread.interrupt();
        }
        if (this.mSerialPort != null) {
            try {
                if(mInputStream!=null){
                    this.mInputStream.close();
                    this.mOutputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            this.mSerialPort.close();
            this.mSerialPort = null;
        }
    }

    public int getBaudRate() {
        return this.iBaudRate;
    }

    public String getPort() {
        return this.sPort;
    }

    public byte[] getbLoopData() {
        return this._bLoopData;
    }

    public int getiDelay() {
        return this.iDelay;
    }

    public boolean isOpen() {
        return this._isOpen;
    }

    protected abstract void onDataReceived(ComBean paramComBean);

    public void open() throws SecurityException, IOException {
        this.mSerialPort = new SerialPort(new File(this.sPort), this.iBaudRate,
                0);
        this.mOutputStream = this.mSerialPort.getOutputStream();
        this.mInputStream = this.mSerialPort.getInputStream();
        this.mReadThread = new ReadThread();
        this.mReadThread.start();
        this._isOpen = true;
    }

    public void send(byte[] paramArrayOfByte) {
        try {
            this.mOutputStream.write(paramArrayOfByte);
            return;
        } catch (IOException localIOException) {
            localIOException.printStackTrace();
        }
    }

    public void sendHex(String paramString) {
    }

    public void sendTxt(String paramString) {
        send(paramString.getBytes());
    }

    public boolean setBaudRate(int paramInt) {
        this.iBaudRate = paramInt;
        return true;
    }

    public boolean setBaudRate(String paramString) {
        return setBaudRate(Integer.parseInt(paramString));
    }

    public void setHexLoopData(String paramString) {
    }

    public boolean setPort(String paramString) {
        this.sPort = paramString;
        return true;
    }

    public void setTxtLoopData(String paramString) {
        this._bLoopData = paramString.getBytes();
    }

    public void setbLoopData(byte[] paramArrayOfByte) {
        this._bLoopData = paramArrayOfByte;
    }

    public void setiDelay(int paramInt) {
        this.iDelay = paramInt;
    }

    private class ReadThread extends Thread {
        byte[] arrayOfByte=null;
        public void run() {
            super.run();
            while (_isOpen) {
                if (mInputStream != null) {
                    arrayOfByte=null;
                    arrayOfByte = new byte[512];
                    int i = 0;
                    try {
                        i = mInputStream.read(arrayOfByte);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    if (i > 0) {
                        ComBean localComBean = new ComBean(sPort, arrayOfByte, i);
                        onDataReceived(localComBean);
                    }
                    try {
                        Thread.sleep(90L);
                    } catch (InterruptedException localInterruptedException) {
                        localInterruptedException.printStackTrace();
                    }
                }
            }
        }
    }
}
