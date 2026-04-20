package com.lhxy.istationdevice.greendao.gen;

/**
 * --
 * Created by 李凯 on 2019/5/8.
 */
public class ReportInfoModel {
    private String terminalID;//终端ID
    private String terminalDate;//终端时间
    private String authorityData;//鉴权
    private String lineNumber;//线路编号
    private String firstLineNumber;//前线路编号
    private String promptInfo;//提示信息
    private int type;//通用类型
    private String responseID;//应答ID
    private byte[] contentByte;
    private int channelNumber;//通道号

    private int upgradeProgress;//升级进度
    private int upgradeStatus;//升级状态
    private int busNo;//站台编号
    private int firstBusNo;//前站台编号
    private String busName;//站名
    private String busLineName;//公交路线
    private int direction;//方向 1:上行 2:下行
    private int firstDirection;//前方向 1:上行 2:下行
    private int angle;//角度
    private String longitude;//经度
    private String longitudeE;//东经
    private String latitude;//纬度
    private String latitudeN;//北纬
    private int status;//0:到站 1:下一站
    private int overSpeed;//0:无效 1:没超速 2:超速
    private int speed;//速度
    private int speedLimit;//限速
    private String driverName;//司机
    private long startTime;//开始时间
    private long continueTime;//持续时间
    private String cardNo;//卡片序号
    private long driverId;//司机工号
    private int dStatus;//1:签到 0:签退
    private int totalMileage;//总里程
    private String content;//内容
    private int alarmFlag;//报警标志

    //调度下发回复消息
    private long msgSn;
    private long lineGuid;
    private int scheduleNo;
    private int timesNo;
    private int result;

    private String serialNumber;//应答流水号

    public String getTerminalID() {
        return terminalID;
    }

    public void setTerminalID(String terminalID) {
        this.terminalID = terminalID;
    }

    public String getTerminalDate() {
        return terminalDate;
    }

    public void setTerminalDate(String terminalDate) {
        this.terminalDate = terminalDate;
    }

    public String getAuthorityData() {
        return authorityData;
    }

    public void setAuthorityData(String authorityData) {
        this.authorityData = authorityData;
    }

    public String getLineNumber() {
        return lineNumber;
    }

    public void setLineNumber(String lineNumber) {
        this.lineNumber = lineNumber;
    }

    public String getFirstLineNumber() {
        return firstLineNumber;
    }

    public void setFirstLineNumber(String firstLineNumber) {
        this.firstLineNumber = firstLineNumber;
    }

    public String getPromptInfo() {
        return promptInfo;
    }

    public void setPromptInfo(String promptInfo) {
        this.promptInfo = promptInfo;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getResponseID() {
        return responseID;
    }

    public void setResponseID(String responseID) {
        this.responseID = responseID;
    }

    public int getBusNo() {
        return busNo;
    }

    public void setBusNo(int busNo) {
        this.busNo = busNo;
    }

    public String getBusName() {
        return busName;
    }

    public void setBusName(String busName) {
        this.busName = busName;
    }

    public String getBusLineName() {
        return busLineName;
    }

    public void setBusLineName(String busLineName) {
        this.busLineName = busLineName;
    }

    public int getDirection() {
        return direction;
    }

    public void setDirection(int direction) {
        this.direction = direction;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getOverSpeed() {
        return overSpeed;
    }

    public void setOverSpeed(int overSpeed) {
        this.overSpeed = overSpeed;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public String getLongitudeE() {
        return longitudeE;
    }

    public void setLongitudeE(String longitudeE) {
        this.longitudeE = longitudeE;
    }

    public String getLatitudeN() {
        return latitudeN;
    }

    public void setLatitudeN(String latitudeN) {
        this.latitudeN = latitudeN;
    }

    public int getAngle() {
        return angle;
    }

    public void setAngle(int angle) {
        this.angle = angle;
    }

    public int getSpeedLimit() {
        return speedLimit;
    }

    public void setSpeedLimit(int speedLimit) {
        this.speedLimit = speedLimit;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getContinueTime() {
        return continueTime;
    }

    public void setContinueTime(long continueTime) {
        this.continueTime = continueTime;
    }

    public String getCardNo() {
        return cardNo;
    }

    public void setCardNo(String cardNo) {
        this.cardNo = cardNo;
    }

    public long getDriverId() {
        return driverId;
    }

    public void setDriverId(long driverId) {
        this.driverId = driverId;
    }

    public int getdStatus() {
        return dStatus;
    }

    public void setdStatus(int dStatus) {
        this.dStatus = dStatus;
    }

    public long getMsgSn() {
        return msgSn;
    }

    public void setMsgSn(long msgSn) {
        this.msgSn = msgSn;
    }

    public long getLineGuid() {
        return lineGuid;
    }

    public void setLineGuid(long lineGuid) {
        this.lineGuid = lineGuid;
    }

    public int getScheduleNo() {
        return scheduleNo;
    }

    public void setScheduleNo(int scheduleNo) {
        this.scheduleNo = scheduleNo;
    }

    public int getTimesNo() {
        return timesNo;
    }

    public void setTimesNo(int timesNo) {
        this.timesNo = timesNo;
    }

    public int getResult() {
        return result;
    }

    public void setResult(int result) {
        this.result = result;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public int getFirstBusNo() {
        return firstBusNo;
    }

    public void setFirstBusNo(int firstBusNo) {
        this.firstBusNo = firstBusNo;
    }

    public int getFirstDirection() {
        return firstDirection;
    }

    public void setFirstDirection(int firstDirection) {
        this.firstDirection = firstDirection;
    }

    public byte[] getContentByte() {
        return contentByte;
    }

    public void setContentByte(byte[] contentByte) {
        this.contentByte = contentByte;
    }

    public int getChannelNumber() {
        return channelNumber;
    }

    public void setChannelNumber(int channelNumber) {
        this.channelNumber = channelNumber;
    }

    public int getTotalMileage() {
        return totalMileage;
    }

    public void setTotalMileage(int totalMileage) {
        this.totalMileage = totalMileage;
    }

    public int getUpgradeProgress() {
        return upgradeProgress;
    }

    public void setUpgradeProgress(int upgradeProgress) {
        this.upgradeProgress = upgradeProgress;
    }

    public int getUpgradeStatus() {
        return upgradeStatus;
    }

    public void setUpgradeStatus(int upgradeStatus) {
        this.upgradeStatus = upgradeStatus;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getAlarmFlag() {
        return alarmFlag;
    }

    public void setAlarmFlag(int alarmFlag) {
        this.alarmFlag = alarmFlag;
    }
}
