package com.lhxy.istationdevice.retrofit;

/**
 * --
 * Created by 李凯 on 2017/11/22.
 */

public class SystemReq{
    private String machine_code;
    private String version;
    private String time_stamp;

    public String getMachine_code() {
        return machine_code;
    }

    public void setMachine_code(String machine_code) {
        this.machine_code = machine_code;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getTime_stamp() {
        return time_stamp;
    }

    public void setTime_stamp(String time_stamp) {
        this.time_stamp = time_stamp;
    }
}
