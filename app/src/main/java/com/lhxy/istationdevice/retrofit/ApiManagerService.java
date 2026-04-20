package com.lhxy.istationdevice.retrofit;


import com.lhxy.istationdevice.common.service.advert.NotifyResult;
import com.lhxy.istationdevice.retrofit.request.AuthorizReqBody;
import com.lhxy.istationdevice.retrofit.request.RegisterReqBody;
import com.lhxy.istationdevice.retrofit.request.RequestBody;
import com.lhxy.istationdevice.retrofit.request.UploadDownloadReqBody;

import io.reactivex.Observable;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Url;

/**
 * --
 * Created by 李凯 on 17/4/10.
 */
public interface ApiManagerService {

    @POST("/pos/Index.ashx")
    Observable<Result> sendSMS(@Body RequestBody requestBody);

    @GET("/api/notify/{macAddress}")
    Call<NotifyResult> getNotify(@Path("macAddress") String macAddress);

    @GET("/api/content/{contentId}")
    Call<NotifyResult> getChannelContent(@Path("contentId") String contentId);

    @POST
    Call<NotifyResult> postNotify(@Url String url);

    @POST("/api/Myinformation")
    Call<NotifyResult> uploadDownloadInfo(@Body UploadDownloadReqBody requestBody);

    @GET("/api/Register/update/{userName}")
    Call<NotifyResult> getUpVersionInfo(@Path("userName") String userName);

    @POST("/api/register")
    Observable<Result> register(@Body RegisterReqBody requestBody);

    @PUT("/api/MyInformation/{macAddress}")
    Observable<Result> myInformation(@Path("macAddress") String macAddress,@Body AuthorizReqBody requestBody);

    @GET("/api/Myinformation/{macAddress}")
    Call<NotifyResult> myInformation(@Path("macAddress") String macAddress);
}
