package com.lhxy.istationdevice.serialport;

import com.lhxy.istationdevice.common.utils.JavaUtils;
import com.lhxy.istationdevice.greendao.gen.BusLineModel;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * LED的协议
 * Created by 李凯 on 2018/11/16.
 * <p>
 * 命令数据格式
 * 一帧数据，由帧头 + 帧头项 + 数据项  + 帧尾组成
 */
public class NiKeProtocol {

    public byte[] createLineState(BusLineModel busLineModel) {
        byte[] mBufferBreak = new byte[17];
        mBufferBreak[0] = (byte) 0xBB;
        mBufferBreak[1] = (byte) 0x10;
        mBufferBreak[2] = (byte) 0x0F;
        mBufferBreak[3] = (byte) 0x01;
        mBufferBreak[4] = (byte) 0x00;
        mBufferBreak[5] = (byte) 0x09;
        mBufferBreak[6] = (byte) 0x15;
        mBufferBreak[7] = (byte) 0x05;
        mBufferBreak[8] = (byte) 0x07;
        mBufferBreak[9] = (byte) 0x11;
        if (busLineModel.getDirection() == 1) {
            mBufferBreak[10] = (byte) 0x00;
            mBufferBreak[11] = (byte) 0x00;
            mBufferBreak[12] = (byte) 0x00;
            mBufferBreak[13] = (byte) 0x00;
            mBufferBreak[14] = (byte) 0x5B;
        } else {
            mBufferBreak[10] = (byte) 0x80;
            mBufferBreak[11] = (byte) 0x00;
            mBufferBreak[12] = (byte) 0x00;
            mBufferBreak[13] = (byte) 0x00;
            mBufferBreak[14] = (byte) 0xDB;
        }
        mBufferBreak[15] = (byte) 0x00;
        mBufferBreak[16] = (byte) 0x55;

        return mBufferBreak;
    }

    public List<ProtocolResult> createLEDFileData(File file) {
        List<ProtocolResult> list = new ArrayList<>();
        FileInputStream inputStream = null;
        try {
            byte[] byteFileName = file.getName().getBytes("gb2312");
            long fileSize = file.length();
            byte[] byteFileSize = JavaUtils.longToBytes_Little(fileSize);
            int packageCount = (int) (fileSize / 210);
            if (fileSize % 210 > 0) {
                packageCount++;
            }

            byte[] mBufferBreak = new byte[15 + byteFileName.length];
            mBufferBreak[0] = (byte) 0xBB;
            mBufferBreak[1] = (byte) 0x10;
            mBufferBreak[2] = (byte) Integer.parseInt(Integer.toHexString((13 + byteFileName.length)), 16);//长度
            mBufferBreak[3] = (byte) 0x20;
            mBufferBreak[4] = (byte) 0x01;

            mBufferBreak[5] = (byte) Integer.parseInt(Integer.toHexString(packageCount), 16);
            mBufferBreak[6] = (byte) 0x00;//总包数

            mBufferBreak[7] = (byte) byteFileSize[0];
            mBufferBreak[8] = (byte) byteFileSize[1];
            mBufferBreak[9] = (byte) byteFileSize[2];
            mBufferBreak[10] = (byte) byteFileSize[3];
            mBufferBreak[11] = (byte) Integer.parseInt(Integer.toHexString(byteFileName.length), 16);

            int n = 0;
            for (int i = 12; i < 12 + byteFileName.length; i++) {//文件名
                mBufferBreak[i] = (byte) byteFileName[n];
                n++;
            }
            int crc = JavaUtils.sumCheckINT(mBufferBreak, 1, (12 + byteFileName.length));
            byte[] byteSUM = JavaUtils.longToBytes_Little(crc);
            mBufferBreak[(12 + byteFileName.length)] = (byte) byteSUM[0];
            mBufferBreak[(13 + byteFileName.length)] = (byte) byteSUM[1];
            mBufferBreak[(14 + byteFileName.length)] = (byte) 0x55;

            ProtocolResult protocolResult = new ProtocolResult();
            protocolResult.setmBufferBreak(mBufferBreak);
            list.add(protocolResult);//通知包

            //打开文件输入流
            inputStream = new FileInputStream(file);
            byte[] buffer = new byte[210];
            int len = inputStream.read(buffer);
            //读取文件内容
            int index = 0;
            while (len > 0) {
                byte[] mBufferBreakData = new byte[12 + len];
                mBufferBreakData[0] = (byte) 0xBB;
                mBufferBreakData[1] = (byte) 0x10;
                mBufferBreakData[2] = (byte) Integer.parseInt(Integer.toHexString((10 + len)), 16);//长度
                mBufferBreakData[3] = (byte) 0x21;
                mBufferBreakData[4] = (byte) 0x01;

                mBufferBreakData[5] = (byte) Integer.parseInt(Integer.toHexString(packageCount), 16);
                mBufferBreakData[6] = (byte) 0x00;//总包数
                mBufferBreakData[7] = (byte) Integer.parseInt(Integer.toHexString(index), 16);
                mBufferBreakData[8] = (byte) 0x00;//当前包流水号

                n = 0;
                for (int i = 9; i < 9 + len; i++) {//文件名
                    mBufferBreakData[i] = (byte) buffer[n];
                    n++;
                }

                crc = JavaUtils.sumCheckINT(mBufferBreakData, 1, (9 + len));
                byteSUM = JavaUtils.longToBytes_Little(crc);
                mBufferBreakData[(9 + len)] = (byte) byteSUM[0];
                mBufferBreakData[(10 + len)] = (byte) byteSUM[1];
                mBufferBreakData[(11 + len)] = (byte) 0x55;
                //继续将数据放到buffer中
                len = inputStream.read(buffer);
                index++;
                ProtocolResult protocolResult1 = new ProtocolResult();
                protocolResult1.setmBufferBreak(mBufferBreakData);
                list.add(protocolResult1);//通知包
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return list;
    }


}
