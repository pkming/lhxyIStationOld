package com.lhxy.istationdevice.greendao.gen;

import org.greenrobot.greendao.annotation.Entity;
import org.greenrobot.greendao.annotation.Generated;
import org.greenrobot.greendao.annotation.Id;

/**
 * --
 * Created by 李凯 on 2018/11/5.
 */
@Entity
public class DownLoadFTPModel {

    @Id
    private Long _id;
    private String url;
    private int type;//1:公交资源 2:Apk
    private int status;//0:未下载完 1:下载完成 2:服务器无法连接
    private int analysisStatus;//0:未解析 1:已解析
    private String msgSerialNumber;//消息流水号
    private String fileUpgradeTime;//更新时间
    private String localPath;
    private String serverAddress;
    private int serverAddressPort;
    private int protocolType;
    private String loginName;
    private String loginPwd;
    private int upgradeType;
    private String platform;//平台 al808
    @Generated(hash = 800842235)
    public DownLoadFTPModel(Long _id, String url, int type, int status,
            int analysisStatus, String msgSerialNumber, String fileUpgradeTime,
            String localPath, String serverAddress, int serverAddressPort,
            int protocolType, String loginName, String loginPwd, int upgradeType,
            String platform) {
        this._id = _id;
        this.url = url;
        this.type = type;
        this.status = status;
        this.analysisStatus = analysisStatus;
        this.msgSerialNumber = msgSerialNumber;
        this.fileUpgradeTime = fileUpgradeTime;
        this.localPath = localPath;
        this.serverAddress = serverAddress;
        this.serverAddressPort = serverAddressPort;
        this.protocolType = protocolType;
        this.loginName = loginName;
        this.loginPwd = loginPwd;
        this.upgradeType = upgradeType;
        this.platform = platform;
    }
    @Generated(hash = 376772295)
    public DownLoadFTPModel() {
    }
    public Long get_id() {
        return this._id;
    }
    public void set_id(Long _id) {
        this._id = _id;
    }
    public String getUrl() {
        return this.url;
    }
    public void setUrl(String url) {
        this.url = url;
    }
    public int getType() {
        return this.type;
    }
    public void setType(int type) {
        this.type = type;
    }
    public int getStatus() {
        return this.status;
    }
    public void setStatus(int status) {
        this.status = status;
    }
    public int getAnalysisStatus() {
        return this.analysisStatus;
    }
    public void setAnalysisStatus(int analysisStatus) {
        this.analysisStatus = analysisStatus;
    }
    public String getMsgSerialNumber() {
        return this.msgSerialNumber;
    }
    public void setMsgSerialNumber(String msgSerialNumber) {
        this.msgSerialNumber = msgSerialNumber;
    }
    public String getFileUpgradeTime() {
        return this.fileUpgradeTime;
    }
    public void setFileUpgradeTime(String fileUpgradeTime) {
        this.fileUpgradeTime = fileUpgradeTime;
    }
    public String getLocalPath() {
        return this.localPath;
    }
    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }
    public String getServerAddress() {
        return this.serverAddress;
    }
    public void setServerAddress(String serverAddress) {
        this.serverAddress = serverAddress;
    }
    public int getServerAddressPort() {
        return this.serverAddressPort;
    }
    public void setServerAddressPort(int serverAddressPort) {
        this.serverAddressPort = serverAddressPort;
    }
    public int getProtocolType() {
        return this.protocolType;
    }
    public void setProtocolType(int protocolType) {
        this.protocolType = protocolType;
    }
    public String getLoginName() {
        return this.loginName;
    }
    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }
    public String getLoginPwd() {
        return this.loginPwd;
    }
    public void setLoginPwd(String loginPwd) {
        this.loginPwd = loginPwd;
    }
    public int getUpgradeType() {
        return this.upgradeType;
    }
    public void setUpgradeType(int upgradeType) {
        this.upgradeType = upgradeType;
    }
    public String getPlatform() {
        return this.platform;
    }
    public void setPlatform(String platform) {
        this.platform = platform;
    }



}
