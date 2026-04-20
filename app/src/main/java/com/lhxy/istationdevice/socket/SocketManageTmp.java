package com.lhxy.istationdevice.socket;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.SystemClock;
import android.util.Log;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.socket.request.Action;
import com.lhxy.istationdevice.socket.request.GenerateReqPackage;
import com.lhxy.istationdevice.socket.request.Request;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * --
 * Created by 李凯 on 2018/10/24.
 */

public class SocketManageTmp {

    private static final String serverIp = "211.154.159.34";//服务器ip
    private static final int serverPort = 7000;//服务器端口
    private static final int sotimeout = 8000;//连接超时时间
    private Socket clientSocket;
    private InputStream inputStream;//输入流对象
    private OutputStream outputStream;//输出流对象
    private int overtimeCount = 3;//超时次数
    private int count = 0;
    private ExecutorService mThreadPool;
    private AtomicLong seqId = new AtomicLong(SystemClock.uptimeMillis());//每个请求的唯一标识
    private static final int REQUEST_TIMEOUT = 10000;//请求超时时间
//    private Map<String, CallbackWrapper> callbacks = new HashMap<>();

    private SocketManageTmp() {
        clientSocket = new Socket();
    }

    private static class SingletonHolder {
        private final static SocketManageTmp instance = new SocketManageTmp();
    }

    public static SocketManageTmp getInstance() {
        return SingletonHolder.instance;
    }

    public void connect() {
        new OpenSocketConnect().start();
    }

    class OpenSocketConnect extends Thread {

        @Override
        public void run() {
            try {
                if (mThreadPool != null) {
                    mThreadPool.shutdown();
                    mThreadPool = null;
                    mThreadPool = Executors.newCachedThreadPool();
                } else {
                    mThreadPool = Executors.newCachedThreadPool();
                }

                SocketAddress saAdd = new InetSocketAddress(serverIp, serverPort);
                clientSocket.connect(saAdd, sotimeout);
                clientSocket.setKeepAlive(true);//默认false
                inputStream = clientSocket.getInputStream();
                outputStream = clientSocket.getOutputStream();
                acceptServerMsg();
                registerDevice();
            } catch (UnknownHostException e) {
                socketActionCallback.onSocketConnectionFailed(e.getMessage());
                closeSocket();
            } catch (SocketTimeoutException e) {
                socketActionCallback.onSocketTimeoutException("连接超时");
            } catch (SocketException e) {
                socketActionCallback.onSocketDisconnection("连接关闭");
                closeSocket();
            } catch (IOException e) {
                socketActionCallback.onSocketConnectionFailed(e.getMessage());
                closeSocket();
            } catch (Exception e) {
                socketActionCallback.onSocketConnectionFailed(e.getMessage());
                closeSocket();
            }
        }
    }

    private void acceptServerMsg() {
        mThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    while (true) {
                        boolean alive = clientSocket.getKeepAlive();//判断服务端是否在线
                        if (!alive) {
                            throw new Exception("服务端不在线！");
                        } else {
                            String msg = readStream(inputStream);
                            if ((msg != null) && msg.length() > 0) {
                                Log.d("SocketManageTmp", "acceptServerMsg:" + msg);
                                if (!filterDataPacket(msg)) {
                                    socketActionCallback.onSocketReadResponse(msg);
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.d("SocketManageTmp", "acceptServerMsg Exception:" + e.getMessage());
                    e.printStackTrace();
                }
            }
        });

    }

    private void registerDevice() {
        mThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                boolean bb = true;
                while (bb) {
                    if (!clientSocket.isClosed() && clientSocket.isConnected()) {
                        byte[] pLog = GenerateReqPackage.registerDevice();
                        Log.d("SocketManageTmp", "registerDevice pLog:" + JavaUtils.bytesToHexString(pLog, pLog.length));
                        sendReq(Action.HEARTBEAT, pLog);
                        bb = false;
                    }
                }

            }
        });
    }

    /**
     * 过滤服务器返回公共数据
     *
     * @param msg
     * @return false 不是公共数据，需要下发给用户处理 ；true 是公共数据，不需要下发给用户处理
     */
    private boolean filterDataPacket(String msg) {
        if (msg.length() >= (32 * 2)) {
            if (msg.substring(8, 12).equals("0110")) {//心跳包
                Log.d("SocketManageTmp", "msg:" + msg);
                byte[] cNumber = JavaUtils.hexStringToByteArray(msg.substring(16, 24));
//                byte[] cNumber = JavaUtils.hexStringToByteArray(msg.substring(msg.length()-52));
                Log.d("SocketManageTmp", "cNumber:" + JavaUtils.bytesToHexString(cNumber, cNumber.length));
//                byte[] pLog = GenerateReqPackage.generateeartbeat(cNumber);
//                Log.d("SocketManageTmp", "pLog:" + JavaUtils.bytesToHexString(pLog, pLog.length));
//                sendReq(Action.HEARTBEAT, pLog);
                return true;
            }
        }
        return false;
    }


    public void sendReq(Action action, Object req) {
        sendReq(action, req, REQUEST_TIMEOUT);
    }


    public void sendReq(Action action, Object req, long timeout) {
        sendReq(action, req, timeout, 1);
    }

    private <T> void sendReq(Action action, T req, final long timeout, int reqCount) {
        if (!isNetConnect()) {
            return;
        }

        Request request = new Request.Builder<T>()
                .action(action.getAction())
                .seqId(seqId.getAndIncrement())
                .reqCount(reqCount)
                .req(req)
                .build();

        mThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Log.d("SocketManageTmp", "sendReq：" + JavaUtils.bytesToHexString((byte[]) req, ((byte[]) req).length));
                    // 步骤2：写入需要发送的数据到输出流对象中
                    outputStream.write((byte[]) req);
                    // 特别注意：数据的结尾加上换行符才可让服务器端的readline()停止阻塞
                    // 步骤3：发送数据到服务端
                    outputStream.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void closeAllServer() {
        if (mThreadPool != null) {
            mThreadPool.shutdown();
            mThreadPool = null;
        }
        if (clientSocket != null) {
            try {
                inputStream.close();
                outputStream.close();
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void closeSocket() {
        if (clientSocket != null) {
            try {
                inputStream.close();
                outputStream.close();
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * @param inStream
     * @return 字节数组
     * @throws Exception
     * @功能 读取流
     */
    private String readStream(InputStream inStream) throws Exception {
        StringBuffer stringBuffer = new StringBuffer();
        byte[] buffer = new byte[32];
        int len = -1;
        while ((len = inStream.read(buffer)) != -1) {
            stringBuffer.append(JavaUtils.bytesToHexString(buffer, len));
        }
        return stringBuffer.toString();
    }


    private SocketActionCallback socketActionCallback;

    public interface SocketActionCallback {
        void onSocketConnectionSuccess();

        void onSocketDisconnection(String msg);

        void onSocketConnectionFailed(String msg);

        void onSocketTimeoutException(String msg);

        void onSocketReadResponse(String msg);
    }

    public void registerReceiver(SocketActionCallback socketActionCallback) {
        this.socketActionCallback = socketActionCallback;
    }

    private boolean isNetConnect() {
        ConnectivityManager connectivity = (ConnectivityManager) AppApplication.getContext()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivity != null) {
            NetworkInfo info = connectivity.getActiveNetworkInfo();
            if (info != null && info.isConnected()) {
                // 当前网络是连接的
                if (info.getState() == NetworkInfo.State.CONNECTED) {
                    // 当前所连接的网络可用
                    return true;
                }
            }
        }
        return false;
    }


}
