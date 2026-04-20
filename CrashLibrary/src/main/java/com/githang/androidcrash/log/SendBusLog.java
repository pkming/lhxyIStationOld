package com.githang.androidcrash.log;

import com.githang.androidcrash.reporter.mailreporter.LogMail;

import java.io.File;

/**
 * --
 * Created by 李凯 on 2019/6/25.
 */
public class SendBusLog {

    private String mReceiveEmail;
    private String mSendEmail;
    private String mSendPassword;
    private String mHost;
    private String mPort;
    private File mFile;

    private static final SendBusLog sHandler = new SendBusLog();

    public static SendBusLog getInstance() {
        return sHandler;
    }

    /**
     * 设置接收者
     *
     * @param receiveEmail
     */
    public void setReceiver(String receiveEmail) {
        mReceiveEmail = receiveEmail;
    }

    /**
     * 设置发送者邮箱
     *
     * @param email
     */
    public void setSender(String email) {
        mSendEmail = email;
    }

    /**
     * 设置发送者密码
     *
     * @param password
     */
    public void setSendPassword(String password) {
        mSendPassword = password;
    }

    /**
     * 设置SMTP 主机
     *
     * @param host
     */
    public void setSMTPHost(String host) {
        mHost = host;
    }

    /**
     * 设置端口
     *
     * @param port
     */
    public void setPort(String port) {
        mPort = port;
    }

    /**
     * 设置日志文件目录
     * @param mFile
     */
    public void setFile(File mFile) {
        this.mFile = mFile;
    }

    public void sendReport() {
        LogMail sender = new LogMail().setUser(mSendEmail).setPass(mSendPassword)
                .setFrom(mSendEmail).setTo(mReceiveEmail).setHost(mHost).setPort(mPort)
                .setSubject("快看有Bus来了").setBody("快看有Bus来了");
        sender.init();
        try {
            sender.addAttachment(mFile.getPath(), mFile.getName());
            sender.send();
            mFile.delete();
            new File(mFile.getParent()).mkdirs();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
