package com.lhxy.istationdevice.common.service.download;

import android.annotation.SuppressLint;

import com.lhxy.istationdevice.common.utils.greendao.GreenDaoUtils;
import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModel;
import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModelDao;

import org.greenrobot.greendao.query.QueryBuilder;

import java.util.List;

/**
 * --实现下载功能的内部类，通过读取断点来设置向服务器请求的数据区间。
 * Created by 李凯 on 2018/11/6.
 */
public class DownLoadManage {

    @SuppressLint("StaticFieldLeak") //忽略警告
    private static DownLoadManage downLoadManage = null;
    private DownLoadInfoModelDao downLoadInfoModelDao = GreenDaoUtils.getSingleTon().getmDaoSession().getDownLoadInfoModelDao();

    private DownLoadManage() {
    }

    public static DownLoadManage getInstance() {
        if (downLoadManage == null) {
            downLoadManage = new DownLoadManage();
        }
        return downLoadManage;
    }

    public List<DownLoadInfoModel> getInfos(String url) {
        List<DownLoadInfoModel> downLoadInfoModels = downLoadInfoModelDao.queryBuilder().where(DownLoadInfoModelDao.Properties.Url.eq(url)).orderAsc(DownLoadInfoModelDao.Properties.Thread_id).list();
        return downLoadInfoModels;
    }

    public void saveInfos(List<DownLoadInfoModel> downLoadInfoModels) {
        for (DownLoadInfoModel downLoadInfoModel : downLoadInfoModels) {
            downLoadInfoModelDao.insert(downLoadInfoModel);
        }
    }

    public void saveInfo(DownLoadInfoModel downLoadInfoModel) {
        downLoadInfoModelDao.insert(downLoadInfoModel);
    }

    public void updataInfos(int threadId, String url, Long compeleteSize) {
        QueryBuilder<DownLoadInfoModel> downLoadInfoModelQueryBuilder = downLoadInfoModelDao.queryBuilder().where(DownLoadInfoModelDao.Properties.Thread_id.eq(threadId), DownLoadInfoModelDao.Properties.Url.eq(url)).orderAsc(DownLoadInfoModelDao.Properties.Thread_id).limit(1);
        DownLoadInfoModel downLoadInfoModel = downLoadInfoModelQueryBuilder.unique();
        downLoadInfoModel.setCompelete_size(compeleteSize);
        downLoadInfoModelDao.update(downLoadInfoModel);
    }

    public void updataInfos(List<DownLoadInfoModel> downLoadInfoModels) {
        for (DownLoadInfoModel downLoadInfoModel : downLoadInfoModels) {
            downLoadInfoModelDao.update(downLoadInfoModel);
        }
    }

    public void updataInfos(DownLoadInfoModel downLoadInfoModel) {
        downLoadInfoModelDao.update(downLoadInfoModel);
    }

    public void deleInfos(DownLoadInfoModel downLoadInfoModel) {
        downLoadInfoModelDao.delete(downLoadInfoModel);
    }


}
