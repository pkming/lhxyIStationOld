package com.lhxy.istationdevice.common.utils.greendao;

import android.database.sqlite.SQLiteDatabase;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.greendao.gen.DaoMaster;
import com.lhxy.istationdevice.greendao.gen.DaoSession;

/**
 * --
 * Created by 李凯 on 2018/8/12.
 */

public class GreenDaoUtils {

    private MyOpenHelper mHelper;
    private SQLiteDatabase db;
    private DaoMaster mDaoMaster;
    private DaoSession mDaoSession;

    private static GreenDaoUtils greenDaoUtils;

    private GreenDaoUtils(){}

    public static GreenDaoUtils getSingleTon(){
        if (greenDaoUtils==null){
            greenDaoUtils=new GreenDaoUtils();
        }
        return greenDaoUtils;
    }

    private void initGreenDao(){
        mHelper=new MyOpenHelper(AppApplication.getInstance(),"istationdevice-db",null);
        db=mHelper.getWritableDatabase();
        mDaoMaster=new DaoMaster(db);
        mDaoSession=mDaoMaster.newSession();
    }

    public DaoSession getmDaoSession() {
        if (mDaoMaster==null){
            initGreenDao();
        }
        return mDaoSession;
    }

    public SQLiteDatabase getDb() {
        if (db==null){
            initGreenDao();
        }
        return db;
    }

}
