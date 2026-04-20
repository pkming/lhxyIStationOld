package com.lhxy.istationdevice.common.utils.greendao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.lhxy.istationdevice.greendao.gen.BusLineFriendRemindModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.BusLineModelDao;
import com.lhxy.istationdevice.greendao.gen.BusMediaModelDao;
import com.lhxy.istationdevice.greendao.gen.ChannelModelDao;
import com.lhxy.istationdevice.greendao.gen.ConfigInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.DaoMaster;
import com.lhxy.istationdevice.greendao.gen.DownLoadInfoModelDao;
import com.lhxy.istationdevice.greendao.gen.PlayListModelDao;
import com.lhxy.istationdevice.greendao.gen.ProgramModelDao;

import org.greenrobot.greendao.database.Database;

/**
 * --
 * Created by 李凯 on 2019/6/5.
 */
public class MyOpenHelper extends DaoMaster.OpenHelper {

    public MyOpenHelper(Context context, String name, SQLiteDatabase.CursorFactory factory) {
        super(context, name, factory);
    }

    @Override
    public void onUpgrade(Database db, int oldVersion, int newVersion) {
        super.onUpgrade(db, oldVersion, newVersion);

        if (oldVersion < newVersion) {
            //把需要管理的数据库表DAO作为最后一个参数传入到方法中
            MigrationHelper.getInstance().migrate(db, BusLineFriendRemindModelDao.class, BusLineInfoModelDao.class, BusLineModelDao.class, BusMediaModelDao.class, ChannelModelDao.class, ConfigInfoModelDao.class,
                    DownLoadInfoModelDao.class, PlayListModelDao.class, ProgramModelDao.class);
        }
    }
}
