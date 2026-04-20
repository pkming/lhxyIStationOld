package com.lhxy.istationdevice.common.utils;

import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.greendao.gen.BusMediaModel;
import com.lhxy.istationdevice.greendao.gen.BusMediaModelDao;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * --
 * Created by 李凯 on 2018/11/5.
 */

public class AdvertAnalysisUtils {


    /**
     * 解析频道内容
     *
     * @param content
     */
    public static boolean analyzeChannel(String content) {
        try {
            JSONObject jsonObject = new JSONObject(content);

            BusMediaModelDao busMediaModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getBusMediaModelDao();
            busMediaModelDao.deleteAll();
            String channelStr = getValueByName(jsonObject, "channel");
            jsonObject = new JSONObject(channelStr);
            JSONArray jsonArray = jsonObject.getJSONArray("playlist");
            JSONObject jsonOb = null;
            if (jsonArray != null && jsonArray.length() > 0) {
                for (int i = 0; i < jsonArray.length(); i++) {
                    jsonOb = (JSONObject) jsonArray.opt(i);
                    JSONArray programsArray = jsonOb.getJSONArray("programs");
//                    JSONArray programsArray = jsonOb.getJSONArray("calender");
                    JSONObject programsJsonOb = null;
                    if (programsArray != null && programsArray.length() > 0) {
                        for (int n = 0; n < programsArray.length(); n++) {
                            programsJsonOb = (JSONObject) programsArray.opt(n);
                            JSONArray regionsArray = programsJsonOb.getJSONArray("regions");
                            JSONObject regionJsonOb = null;
                            if (regionsArray != null && regionsArray.length() > 0) {
                                for (int m = 0; m < regionsArray.length(); m++) {
                                    regionJsonOb = (JSONObject) regionsArray.opt(m);

                                    JSONObject regionJsonContent = new JSONObject(regionJsonOb.getString("content"));
                                    int type = Integer.parseInt(getValueByName(regionJsonContent, "contentType"));
                                    switch (type) {
                                        case 14:
                                            BusMediaModel busMediaModel = new BusMediaModel();
                                            JSONArray urlArray = regionJsonContent.getJSONArray("images");
                                            String dUrl = "";
                                            if (urlArray != null && urlArray.length() > 0) {
                                                for (int y = 0; y < urlArray.length(); y++) {
                                                    LogUtils.d("AdvertPlatformService", "urlArray.getString(y):" + urlArray.getString(y));
                                                    dUrl += urlArray.getString(y).substring(0, urlArray.getString(y).contains("?") ? urlArray.getString(y).lastIndexOf('?') : urlArray.getString(y).length()) + ",";
                                                }
                                            }
                                            LogUtils.d("AdvertPlatformService", "dUrl:" + dUrl);
                                            busMediaModel.setDownloadUrls(dUrl);
                                            busMediaModel.setContentType(type);
                                            busMediaModel.setDownloadState(0);
                                            busMediaModel.setFileResult(0);
                                            busMediaModel.setDataState(0);
                                            busMediaModelDao.insert(busMediaModel);
                                            return true;
                                    }
                                }
                            }

                        }
                    }

                }
            }


        } catch (JSONException e) {
            e.printStackTrace();
            return false;
        }
        return true;

    }

    /**
     * 解析json 键的值
     *
     * @param jobj json对象
     * @param name 键
     * @return
     * @throws JSONException
     */
    private static String getValueByName(JSONObject jobj, String name)
            throws JSONException {
        if (jobj.has(name)) {
            return jobj.getString(name);
        }
        return null;
    }

}
