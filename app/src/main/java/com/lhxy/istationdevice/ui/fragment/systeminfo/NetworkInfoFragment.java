package com.lhxy.istationdevice.ui.fragment.systeminfo;

import android.app.Activity;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.service.advert.NotifyResult;
import com.lhxy.istationdevice.common.utils.AndroidUtils;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.mvp.MvpFragment;
import com.lhxy.istationdevice.mvp.main.MainPresenter;
import com.lhxy.istationdevice.mvp.main.MainView;
import com.lhxy.istationdevice.retrofit.ApiManager;
import com.lhxy.istationdevice.ui.activity.SystemInfoActivity;

import butterknife.Bind;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * --
 * Created by 李凯 on 2018/1/26.
 */

public class NetworkInfoFragment extends MvpFragment<MainView, MainPresenter> implements MainView {

    private final String TAG = "NetworkInfoFragment";
    @Bind(R.id.tvGpsState)
    TextView tvGpsState;
    @Bind(R.id.tvLanState)
    TextView tvLanState;
    @Bind(R.id.tv4GState)
    TextView tv4GState;
    @Bind(R.id.tvWifiIP)
    TextView tvWifiIP;
    @Bind(R.id.tvWifiState)
    TextView tvWifiState;
    @Bind(R.id.tvServerIP1)
    TextView tvServerIP1;
    @Bind(R.id.tvServerState1)
    TextView tvServerState1;
    @Bind(R.id.tvServerIP2)
    TextView tvServerIP2;
    @Bind(R.id.tvServerState2)
    TextView tvServerState2;
    @Bind(R.id.tvWiredIP)
    TextView tvWiredIP;

    private SystemInfoActivity systemInfoActivity;
    private Call<NotifyResult> resultCall;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        if (activity instanceof SystemInfoActivity) {
            systemInfoActivity = (SystemInfoActivity) activity;
        }
    }

    @Override
    public void onCreate(Bundle savedIntanceState) {
        super.onCreate(savedIntanceState);
        Log.d(TAG, "onCreate()");
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.f_networkinfo, container, false);
        ButterKnife.bind(this, view);
        Log.d(TAG, "onCreateView()");
        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (resultCall != null) {
            resultCall.cancel();
            resultCall = null;
        }
        systemInfoActivity = null;
        ButterKnife.unbind(this);
    }

    @Override
    public void setPresenter(Object presenter) {
    }

    @Override
    protected MainPresenter createPresenter() {
        return new MainPresenter(this);
    }

    @Override
    public void initView() {
        tvServerIP1.setText((String) SPUserInfoUtils.get(getActivity(), "NetDispatchIP", "39.104.66.194"));
        tvServerState1.setText(AppApplication.cmsState);
        tvServerIP2.setText(ApiManager.SERVER_PRODUCT.substring(ApiManager.SERVER_PRODUCT.indexOf("//") + 2, ApiManager.SERVER_PRODUCT.lastIndexOf(":")));
        tvGpsState.setText(AppApplication.gpsState);
        tvWifiState.setText(AppApplication.wifiState);
        if (AndroidUtils.isNetConnected()) {
            new Thread() {
                @Override
                public void run() {
                    super.run();
                    resultCall = ApiManager.apiManager.getNotify(AndroidUtils.getMacAddress());
                    resultCall.enqueue(new Callback<NotifyResult>() {
                        @Override
                        public void onResponse(Call<NotifyResult> call, Response<NotifyResult> response) {
                            if(tvServerState2!=null) {
                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (tvServerState2 != null) {
                                            tvServerState2.setText(getResources().getString(R.string.connected));
                                        }
                                    }
                                });
                            }
                        }

                        @Override
                        public void onFailure(Call<NotifyResult> call, Throwable t) {
                            if(tvServerState2!=null) {
                                getActivity().runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        //数据请求失败
                                        if (tvServerState2 != null) {
                                            tvServerState2.setText(getResources().getString(R.string.unconnected));
                                        }
                                    }
                                });
                            }
                        }
                    });
                }
            }.start();

        } else {
            tvServerState2.setText(getResources().getString(R.string.unconnected));
        }
        tv4GState.setText(AppApplication.simState);

        if (AndroidUtils.isNetworkAvailable() == 1) {
            tvWiredIP.setText(AndroidUtils.getEtherNetIp());
            tvLanState.setText(getResources().getString(R.string.connected));
        } else {
            tvLanState.setText(getResources().getString(R.string.unconnected));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void show() {
    }

    @Override
    public void hide() {

    }

    @Override
    public void getDataSuccess() {

    }

    @Override
    public void getDataFail(String msg) {

    }

    @Override
    public void showLoading(String msg) {

    }

    @Override
    public void showLoading() {

    }

    @Override
    public void hideLoading() {

    }

    @Override
    public void authorizationResult(int result, String msg) {

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        RefWatcher refWatcher = AppApplication.getRefWatcher(getActivity());//1
//        refWatcher.watch(this);
    }
}
