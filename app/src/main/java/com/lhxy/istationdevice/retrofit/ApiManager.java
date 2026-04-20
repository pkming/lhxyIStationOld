package com.lhxy.istationdevice.retrofit;

import android.util.Log;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Cache;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

/*
   rxjava+Retrofit+okhttp3 之间串联
 */
public class ApiManager {

    public static final String SERVER_PRODUCT;

    private static final String TAG = "ApiManager";

    public static final String apiKey = "ofcourseistillloveyou";

    static {
        String advIP = (String) SPUserInfoUtils.get(AppApplication.getContext(), "netAdvertIP", "39.104.66.194");
        String advPort = (String) SPUserInfoUtils.get(AppApplication.getContext(), "netAdvertPort", "8081");

        SERVER_PRODUCT = "http://" + String.valueOf(advIP.trim().length() > 0 ? advIP : "39.104.66.194") + ":" +
                String.valueOf(advPort.trim().length() > 0 ? advPort : "8081");
    }

    //设置缓存目录
    private static File cacheDirectory = new File(AppApplication.getInstance().getApplicationContext().getCacheDir().getAbsolutePath(), "MyCache");
    private static Cache cache = new Cache(cacheDirectory, 10 * 1024 * 1024);

    // OkHttp3 的监听
    private static class LogInterceptor implements Interceptor {
        @Override
        public okhttp3.Response intercept(Chain chain) throws IOException {

//            boolean connected = LiveNetworkMonitor.isConnected();
//            if (!connected) {
//                throw new NoNetworkException();
//            }

            Request request = chain.request();
            Log.e(TAG, "okhttp3:" + request.toString());//输出请求前整个url
            long t1 = System.nanoTime();
            okhttp3.Response response = chain.proceed(chain.request());
            long t2 = System.nanoTime();
            okhttp3.MediaType mediaType = response.body().contentType();
            String content = response.body().string();
            Log.e(TAG, "Url:" + response.request().url() + "; response body:" + content);//输出返回信息
            return response.newBuilder()
                    .body(okhttp3.ResponseBody.create(mediaType, content))
                    .build();
        }
    }

    //初始化OkHttp3的客户端
    private static OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(new LogInterceptor())
            .cache(cache)//缓存
            .retryOnConnectionFailure(true)
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();


    //初始化Retrofit
    private static final Retrofit sRetrofit = new Retrofit.Builder()
            .baseUrl(SERVER_PRODUCT)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())//加入json解析
            .addCallAdapterFactory(RxJava2CallAdapterFactory.create()) // 使用RxJava作为回调适配器
            .build();


    public static ApiManagerService apiManager = sRetrofit.create(ApiManagerService.class);

}
