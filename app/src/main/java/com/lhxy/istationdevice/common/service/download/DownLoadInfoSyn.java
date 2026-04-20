package com.lhxy.istationdevice.common.service.download;

import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModel;

import java.util.HashMap;
import java.util.Map;

/**
 * --
 * Created by 李凯 on 2018/11/14.
 */

public class DownLoadInfoSyn {

    private Map<String, DownLoadInfoModel> downLoadInfoModelMap = new HashMap<>();


    public void putMap(String key, DownLoadInfoModel value) {
        synchronized (this) {
            downLoadInfoModelMap.put(key, value);
        }
    }

    public void removeMap(String key) {
        synchronized (this) {
            downLoadInfoModelMap.remove(key);
        }
    }

    public DownLoadInfoModel getMap(String key) {
        synchronized (this) {
            return downLoadInfoModelMap.get(key);
        }
    }

    public void addCompelete(String key,long lCompelete) {
        synchronized (this) {
            DownLoadInfoModel downLoadInfoModel=getMap(key);
            downLoadInfoModel.setCompelete_size((downLoadInfoModel.getCompelete_size()+lCompelete));
        }
    }



}
