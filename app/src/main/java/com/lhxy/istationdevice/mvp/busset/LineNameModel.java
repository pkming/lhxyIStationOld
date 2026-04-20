package com.lhxy.istationdevice.mvp.busset;

import com.lhxy.istationdevice.mvp.BaseModel;

/**
 * --
 * Created by 李凯 on 2018/8/19.
 */

public class LineNameModel extends BaseModel {

    private String busName;//线路号
    private String upStartName;//上行起点站
    private String upEndName;//上行终点站
    private String downStartName;//下行起点站
    private String downEndName;//下行终点站
    private int direction;//方向
    private int attribute;//属性
    private boolean isChecked; //每条item的状态

    public String getUpStartName() {
        return upStartName;
    }

    public void setUpStartName(String upStartName) {
        this.upStartName = upStartName;
    }

    public String getUpEndName() {
        return upEndName;
    }

    public void setUpEndName(String upEndName) {
        this.upEndName = upEndName;
    }

    public String getDownStartName() {
        return downStartName;
    }

    public void setDownStartName(String downStartName) {
        this.downStartName = downStartName;
    }

    public String getDownEndName() {
        return downEndName;
    }

    public void setDownEndName(String downEndName) {
        this.downEndName = downEndName;
    }

    public int getDirection() {
        return direction;
    }

    public void setDirection(int direction) {
        this.direction = direction;
    }

    public String getBusName() {
        return busName;
    }

    public void setBusName(String busName) {
        this.busName = busName;
    }

    public int getAttribute() {
        return attribute;
    }

    public void setAttribute(int attribute) {
        this.attribute = attribute;
    }

    public boolean isChecked() {
        return isChecked;
    }

    public void setChecked(boolean checked) {
        isChecked = checked;
    }
}
