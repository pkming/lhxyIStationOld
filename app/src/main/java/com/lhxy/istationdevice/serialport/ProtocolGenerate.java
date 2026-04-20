package com.lhxy.istationdevice.serialport;

import com.lhxy.istationdevice.greendao.gen.BusLineModel;

import java.util.List;

/**
 * --
 * Created by 李凯 on 2018/11/16.
 */

public interface ProtocolGenerate {

    byte[] createNewspaperStation(BusLineModel busLineModel);//生成报站协议

    byte[] createLineName(BusLineModel busLineModel);//生成线路名协议

    byte[] createLineState(BusLineModel busLineModel);//生成线路状态

    ProtocolResult createSiteInfo(List<BusLineModel> busLineModels);//生成站点信息

    byte[] createInternalScreen(BusLineModel busLineModel);//生成车内屏协议

    byte[] createServiceTone(byte byteValue);//生成服务音协议

}
