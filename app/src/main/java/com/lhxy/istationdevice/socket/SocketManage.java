package com.lhxy.istationdevice.socket;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.SystemClock;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.ReportInfoModel;
import com.lhxy.istationdevice.socket.request.Generate808ReqPackage;
import com.lhxy.istationdevice.socket.request.GenerateAL808ReqPackage;
import com.lhxy.istationdevice.socket.request.GenerateReqPackage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * --
 * Created by 李凯 on 2018/10/24.
 */
public class SocketManage {
    private static final int sotimeout = 8000;//连接超时时间
    private Socket clientSocket;
    private InputStream inputStream;//输入流对象
    private OutputStream outputStream;//输出流对象
    private int overtimeCount = 3;//超时次数
    private int count = 0;
    private ScheduledExecutorService mThreadPool = Executors.newSingleThreadScheduledExecutor();
    private AtomicLong seqId = new AtomicLong(SystemClock.uptimeMillis());//每个请求的唯一标识
    private static final int REQUEST_TIMEOUT = 10000;//请求超时时间
    public long heartbeatTime;
    public boolean iHeartbeat = false;
    private String mDispatchProtocol;
    private ReportInfoModel reportInfoModel = new ReportInfoModel();
    private int heartbeatIntervalTime = 15;

    private SocketManage() {
    }

    private static class SingletonHolder {
        private final static SocketManage instance = new SocketManage();
    }

    public static SocketManage getInstance() {
        return SingletonHolder.instance;
    }

    public void connect() {
        mDispatchProtocol = ((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchProtocol", "无")).trim();
        reportInfoModel.setTerminalID(((String) SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchID", "")).trim());
        heartbeatIntervalTime = Integer.parseInt(SPUserInfoUtils.get(AppApplication.getContext(), "NetDdispatchHeartbeatInterval", "15").toString());
        new Thread() {
            @Override
            public void run() {
                super.run();
                if (clientSocket == null || !clientSocket.isConnected() || clientSocket.isClosed()) {
                    try {
                        LogUtils.d("SocketManageTmp", "Socket开始连接");
                        heartbeatTime = (System.currentTimeMillis() / 1000);
                        iHeartbeat = false;
                        mThreadPool = Executors.newSingleThreadScheduledExecutor();
                        String dispatchIP = String.valueOf(SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchIP", "211.154.159.34"));
                        String dispatchPort = String.valueOf(SPUserInfoUtils.get(AppApplication.getContext(), "NetDispatchPort", "7000"));
                        LogUtils.d("SocketManageTmp", "dispatchIP:" + dispatchIP + ",dispatchPort:" + dispatchPort);
                        SocketAddress saAdd = new InetSocketAddress(dispatchIP, Integer.valueOf(dispatchPort));
                        clientSocket = new Socket();
                        clientSocket.connect(saAdd, sotimeout);
                        inputStream = clientSocket.getInputStream();
                        outputStream = clientSocket.getOutputStream();
                        acceptServerMsg = new AcceptServerMsgThread();
                        acceptServerMsg.start();
                        registerDevice();
                    } catch (UnknownHostException e) {
                        LogUtils.d("SocketManageTmp", "UnknownHostException:" + e.getMessage());
                        if (socketActionCallback != null) {
                            socketActionCallback.onSocketConnectionFailed(e.getMessage());
                        }
                        closeAllSocket();
                    } catch (SocketTimeoutException e) {
                        LogUtils.d("SocketManageTmp", "SocketTimeoutException:" + e.getMessage());
                        if (socketActionCallback != null) {
                            socketActionCallback.onSocketTimeoutException("连接超时");
                        }
                        closeAllSocket();
                    } catch (SocketException e) {
                        LogUtils.d("SocketManageTmp", "SocketException:" + e.getMessage());
                        if (socketActionCallback != null) {
                            socketActionCallback.onSocketDisconnection("连接关闭");
                        }
                        closeAllSocket();
                    } catch (IOException e) {
                        LogUtils.d("SocketManageTmp", "IOException:" + e.getMessage());
                        if (socketActionCallback != null) {
                            socketActionCallback.onSocketConnectionFailed(e.getMessage());
                        }
                        closeAllSocket();
                    } catch (Exception e) {
                        LogUtils.d("SocketManageTmp", "Exception:" + e.getMessage());
                        if (socketActionCallback != null) {
                            socketActionCallback.onSocketConnectionFailed(e.getMessage());
                        }
                        closeAllSocket();
                    }
                }
            }
        }.start();

    }

    public void reConnect() {
        mThreadPool.schedule(new Runnable() {
            @Override
            public void run() {
                connect();
            }
        }, 5000, TimeUnit.MILLISECONDS);
    }

    public boolean isConnected() {
        if (clientSocket != null) {
            return clientSocket.isConnected();
        }
        return false;
    }

    public boolean isClosed() {
        if (clientSocket != null) {
            return clientSocket.isClosed();
        }
        return true;
    }

    private AcceptServerMsgThread acceptServerMsg;

    class AcceptServerMsgThread extends Thread {

        private boolean suspend = false;

        public void setSuspend(boolean suspend) {
            this.suspend = suspend;
        }

        @Override
        public void run() {
            try {
                byte[] buffer = new byte[1024];
                int len = -1;
                while ((len = inputStream.read(buffer)) != -1) {
                    if (suspend) {
                        return;
                    }
                    if ("ALINK".equals(mDispatchProtocol)) {
                        filterDataPacket(JavaUtils.bytesToHexString(buffer, len).toLowerCase());
                    } else if ("AL808".equals(mDispatchProtocol)) {
                        LogUtils.d("SocketManage", "AL808原数据:" + JavaUtils.bytesToHexString(buffer, len));
                        int condition = len - 1;
                        byte[] pkgData = new byte[255];
                        int countTmp = 0;
                        for (int i = 0; i < len; i++) {
                            if (i < condition && i != 0 && buffer[i] == (byte) 0x7d) {
                                i++;
                                if (buffer[i] == (byte) 0x01) {
                                    pkgData[countTmp] = (byte) 0x7d;
                                } else {
                                    pkgData[countTmp] = (byte) 0x7e;
                                }
                            } else {
                                pkgData[countTmp] = buffer[i];
                            }
                            countTmp++;
                        }
                        filterAL808DataPacket(JavaUtils.bytesToHexString(pkgData, countTmp).toLowerCase());
                    }
                }
            } catch (Exception e) {
                if (socketActionCallback != null) {
                    socketActionCallback.onSocketConnectionFailed(e.getMessage());
                }
                e.printStackTrace();
            } finally {
                closeAllSocket();
            }


        }
    }

    private void closeAcceptServer() {
        if (acceptServerMsg != null) {
            acceptServerMsg.setSuspend(true);
        }
    }

    private int registerDeviceCount = 0;

    private void registerDevice() {
        mThreadPool.schedule(new Runnable() {
            @Override
            public void run() {
                if (registerDeviceCount < 2) {
                    if (!clientSocket.isClosed() && clientSocket.isConnected()) {
                        registerDeviceCount++;
                        if ("ALINK".equals(mDispatchProtocol)) {
                            byte[] pLog = GenerateReqPackage.registerDevice();
                            LogUtils.d("SocketManage", "registerDevice pLog:" + JavaUtils.bytesToHexString(pLog, pLog.length));
                            sendReq(pLog);
                        } else if ("AL808".equals(mDispatchProtocol)) {
                            byte[] pLog = GenerateAL808ReqPackage.registerDevice(reportInfoModel);
                            LogUtils.d("SocketManage", "registerDevice pLog:" + JavaUtils.bytesToHexString(pLog, pLog.length));
                            sendReq(pLog);
                        }
                    } else {
                        registerDeviceCount++;
                        LogUtils.d("SocketManage", "registerDeviceCount:" + registerDeviceCount);
                        registerDevice();
                    }
                }
            }
        }, 4000, TimeUnit.MILLISECONDS);
    }

    private void requestHeartbeat() {
        mThreadPool.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                byte[] pLog = Generate808ReqPackage.generateHeartbeat(reportInfoModel);
                sendReq(pLog);
            }
        }, 3, heartbeatIntervalTime, TimeUnit.SECONDS);
    }

    /**
     * 过滤服务器返回公共数据
     *
     * @param msg
     */
    private void filterDataPacket(String msg) {
        mThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                String msgTmp = msg;
                while (msgTmp.length() > 16) {
                    LogUtils.d("SocketManageTmp", "filterDataPacket:" + msgTmp);
                    int contentLength = JavaUtils.byteToShort_HL(JavaUtils.hexToBytes(msgTmp.substring(4, 8)), 0);
                    if (msgTmp.length() >= (16 + contentLength) * 2) {
                        if (msgTmp.substring(4, 16).equals("100001100100")) {//心跳
                            iHeartbeat = true;
                            SocketManage.getInstance().heartbeatTime = (System.currentTimeMillis() / 1000);
                            byte[] pLog = GenerateReqPackage.generateHeartbeat(JavaUtils.hexToBytes(msgTmp.substring(16, 24)));
                            sendReq(pLog);
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketConnectionSuccess();
                            }
                        } else if (msgTmp.substring(4, 16).equals("100004100400")) {//注册
                            int result = JavaUtils.byteToInt_HL(JavaUtils.hexToBytes(msgTmp.substring(32, 40)), 0);
                            if (result != 0) {
                                iHeartbeat = false;
                                registerDevice();
                            } else {
                                iHeartbeat = true;
                                if (socketActionCallback != null) {
                                    LogUtils.d("SocketManageTmp", "注册成功.");
                                    socketActionCallback.onSocketConnectionSuccess();
                                }
                            }
                        } else if (msgTmp.substring(4, 16).equals("400001200100")) {//调度信息下发
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadResponse(1, msgTmp.substring(0, (16 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(4, 16).equals("800003200100")) {//短息下发
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadResponse(2, msgTmp.substring(0, (16 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(4, 16).equals("0800aa100400")) {//过站消息反馈 现在不做处理，等有上一站和下一站信息再处理
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadResponse(3, msgTmp.substring(0, (16 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(4, 16).equals("0800ac100400")) {//超速消息反馈
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadResponse(4, msgTmp.substring(0, (16 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(4, 16).equals("4800b5100400")) {//司机签到签退反馈
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadResponse(5, msgTmp.substring(0, (16 + contentLength) * 2));
                            }
                        }
                        msgTmp = msgTmp.substring((16 + contentLength) * 2);
                    } else {
                        return;
                    }
                }
            }
        });
    }

    /**
     * 过滤AL808服务器返回公共数据
     *
     * @param msg
     */
    private void filterAL808DataPacket(String msg) {
        mThreadPool.execute(new Runnable() {
            @Override
            public void run() {
                String msgTmp = msg;
                while (msgTmp.length() > 10) {
                    LogUtils.d("SocketManage", "filterAL808DataPacket:" + msgTmp);

                    int contentLength = JavaUtils.HexToInt(msgTmp.substring(6, 10));
                    if (msgTmp.length() >= (15 + contentLength) * 2) {//7e 8001 0005 01 38 12 34 56 78 00 02 00 02 0102 00b67e
                        if (msgTmp.substring(2, 6).equals("8001")) {//通用应答
                            if (msgTmp.substring(30, 34).equals("0002")) {//心跳应答
                                iHeartbeat = true;
                                SocketManage.getInstance().heartbeatTime = (System.currentTimeMillis() / 1000);
                            } else if (msgTmp.substring(30, 34).equals("0102")) {//鉴权应答
                                int result = JavaUtils.HexToInt(msgTmp.substring(34, 36));
                                if (result != 0) {
                                    iHeartbeat = false;
                                    String msg = "";
                                    switch (result) {
                                        case 1:
                                            msg = "失败";
                                            break;
                                        case 2:
                                            msg = "消息有误";
                                            break;
                                        case 3:
                                            msg = "不支持";
                                            break;
                                        default:
                                            msg = "报警处理确认";
                                            break;
                                    }
                                    if (socketActionCallback != null) {
                                        socketActionCallback.onSocketRead808Response(2, msg);
                                    }
                                } else {
                                    iHeartbeat = true;
                                    requestHeartbeat();
                                    if (socketActionCallback != null) {
                                        LogUtils.d("SocketManage", "注册成功.");
                                        socketActionCallback.onSocketConnectionSuccess();
                                    }
                                }
                            }
                        } else if (msgTmp.substring(2, 6).equals("8100")) {//注册
                            int result = JavaUtils.HexToInt(msgTmp.substring(30, 32));
                            if (result != 0) {
                                iHeartbeat = false;
                                String msg = "";
                                switch (result) {
                                    case 1:
                                        msg = "车辆已被注册";
                                        break;
                                    case 2:
                                        msg = "数据库中无该车辆";
                                        break;
                                    case 3:
                                        msg = "终端已被注册";
                                        break;
                                    default:
                                        msg = "数据库中无该终端";
                                        break;
                                }
                                if (socketActionCallback != null) {
                                    socketActionCallback.onSocketRead808Response(1, msg);
                                }
                                registerDevice();
                            } else {
                                String autTmp = msgTmp.substring(32, ((15 + contentLength) * 2) - 4);
                                LogUtils.d("SocketManage", "filterAL808DataPacket autTmp:" + autTmp);
                                reportInfoModel.setAuthorityData(autTmp);
                                byte[] pLog = Generate808ReqPackage.generateAuthority(reportInfoModel);
                                sendReq(pLog);
                            }
                        } else if (msgTmp.substring(2, 6).equals("8b05")) {//司机考勤消息应答
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadAL808Response(6, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("8300")) {//文本信息下发
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadAL808Response(1, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("8b02")) {//业务变更指令
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketRead808Response(5, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("8b09")) {//业务请求应答
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadAL808Response(5, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("8b01")) {//发车通知
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadAL808Response(7, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("9101")) {//实时音视频传输请求
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketRead808Response(8, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("9102")) {//结束双向对讲
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketRead808Response(9, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("8105")) {//升级通知
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadAL808Response(3, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("8b06")) {//校时应答
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadAL808Response(2, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        } else if (msgTmp.substring(2, 6).equals("8107")) {//查询终端属性
                            if (socketActionCallback != null) {
                                socketActionCallback.onSocketReadAL808Response(4, msgTmp.substring(0, (15 + contentLength) * 2));
                            }
                        }
                        msgTmp = msgTmp.substring((15 + contentLength) * 2);
                    } else {
                        return;
                    }
                }
            }
        });
    }

    public void sendReq(Object req) {
        if (!isNetConnect()) {
            return;
        }

        try {
            if (outputStream != null) {
                LogUtils.d("SocketManageTmp", "sendReq：" + JavaUtils.bytesToHexString((byte[]) req, ((byte[]) req).length));
                // 步骤2：写入需要发送的数据到输出流对象中
                outputStream.write((byte[]) req);
                // 特别注意：数据的结尾加上换行符才可让服务器端的readline()停止阻塞
                // 步骤3：发送数据到服务端
                outputStream.flush();
            }
        } catch (IOException e) {
            LogUtils.d("SocketManageTmp", "发送异常：" + e.getMessage());
            try {
                if (outputStream != null) {
                    outputStream.close();
                }
                if (inputStream != null) {
                    inputStream.close();
                }
                if (clientSocket != null) {
                    clientSocket.close();
                    clientSocket = null;
                }
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        }


    }

    public void closeSocket() {
        closeAcceptServer();
        try {
            if (outputStream != null) {
                outputStream.close();
            }

            if (inputStream != null) {
                inputStream.close();
            }
            if (clientSocket != null) {
                clientSocket.close();
                clientSocket = null;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void closeAllSocket() {
        iHeartbeat = false;
        closeAcceptServer();
        if (mThreadPool != null) {
            mThreadPool.shutdownNow();
            mThreadPool = null;
        }

        try {
            if (outputStream != null) {
                outputStream.close();
            }
            if (inputStream != null) {
                inputStream.close();
            }

            if (clientSocket != null) {
                clientSocket.close();
                clientSocket = null;
            }

        } catch (IOException e) {
            e.printStackTrace();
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
        byte[] buffer = new byte[1024];
        int len = -1;
        if ((len = inStream.read(buffer)) != -1) {
            return JavaUtils.bytesToHexString(buffer, len);
        }
        return null;
    }


    private SocketActionCallback socketActionCallback;

    public interface SocketActionCallback {
        void onSocketConnectionSuccess();

        void onSocketDisconnection(String msg);

        void onSocketConnectionFailed(String msg);

        void onSocketClose(String msg);

        void onSocketTimeoutException(String msg);

        void onSocketReadResponse(int type, String msg);

        void onSocketReadAL808Response(int type, String msg);

        void onSocketRead808Response(int type, String msg);
    }

    public void registerCallback(SocketActionCallback socketActionCallback) {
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
