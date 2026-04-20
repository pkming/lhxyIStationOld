package com.lhxy.istationdevice.ui.activity;

import android.graphics.ImageFormat;
import android.hardware.Camera;
import android.os.Bundle;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.mvp.BasePresenter;
import com.lhxy.istationdevice.mvp.BaseView;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.lhxy.istationdevice.serialport.DVRProtocol;
import com.softwinner.Gpio;

import java.io.IOException;

import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class VideoMonitorActivity extends MvpActivity<BaseView, BasePresenter> implements BaseView {

    private final String TAG = "VideoMonitorActivity";
    @Bind(R.id.butDVRM)
    Button butDVRM;
    @Bind(R.id.butDVRENT)
    Button butDVRENT;
    @Bind(R.id.butDVRDEL)
    Button butDVRDEL;
    @Bind(R.id.butDVRESC)
    Button butDVRESC;
    @Bind(R.id.lyDVRkeyboard)
    LinearLayout lyDVRkeyboard;
    @Bind(R.id.core_surface)
    SurfaceView coreSurface;
    @Bind(R.id.butNumber1)
    Button butNumber1;
    @Bind(R.id.butNumber3)
    Button butNumber3;
    @Bind(R.id.butNumber5)
    Button butNumber5;
    @Bind(R.id.butNumber7)
    Button butNumber7;
    @Bind(R.id.butNumber9)
    Button butNumber9;
    @Bind(R.id.butDVRUP)
    Button butDVRUP;
    @Bind(R.id.butDVRLeft)
    Button butDVRLeft;
    @Bind(R.id.butNumber2)
    Button butNumber2;
    @Bind(R.id.butNumber4)
    Button butNumber4;
    @Bind(R.id.butNumber6)
    Button butNumber6;
    @Bind(R.id.butNumber8)
    Button butNumber8;
    @Bind(R.id.butNumber0)
    Button butNumber0;
    @Bind(R.id.butDVRDown)
    Button butDVRDown;
    @Bind(R.id.butDVRRight)
    Button butDVRRight;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_video_monitor);
        ButterKnife.bind(this);
        openDVRCamera();
    }

    @OnClick({R.id.butBack, R.id.butNumber1, R.id.butNumber3, R.id.butNumber5, R.id.butNumber7, R.id.butNumber9, R.id.butDVRUP, R.id.butDVRLeft, R.id.butDVRM, R.id.butDVRENT, R.id.butNumber2, R.id.butNumber4, R.id.butNumber6, R.id.butNumber8, R.id.butNumber0, R.id.butDVRDown, R.id.butDVRRight, R.id.butDVRDEL, R.id.butDVRESC})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.butBack:
                finish();
                break;
            case R.id.butNumber1:
                DVRProtocol.getInstance().sendKey((byte) 0x09);
                break;
            case R.id.butNumber3:
                DVRProtocol.getInstance().sendKey((byte) 0x0B);
                break;
            case R.id.butNumber5:
                DVRProtocol.getInstance().sendKey((byte) 0x0D);
                break;
            case R.id.butNumber7:
                DVRProtocol.getInstance().sendKey((byte) 0x0F);
                break;
            case R.id.butNumber9:
                DVRProtocol.getInstance().sendKey((byte) 0x11);
                break;
            case R.id.butDVRUP:
                DVRProtocol.getInstance().sendKey((byte) 0x04);
                break;
            case R.id.butDVRLeft:
                DVRProtocol.getInstance().sendKey((byte) 0x06);
                break;
            case R.id.butDVRM:
                DVRProtocol.getInstance().sendKey((byte) 0x01);
                break;
            case R.id.butDVRENT:
                DVRProtocol.getInstance().sendKey((byte) 0x02);
                break;
            case R.id.butNumber2:
                DVRProtocol.getInstance().sendKey((byte) 0x0A);
                break;
            case R.id.butNumber4:
                DVRProtocol.getInstance().sendKey((byte) 0x0C);
                break;
            case R.id.butNumber6:
                DVRProtocol.getInstance().sendKey((byte) 0x0E);
                break;
            case R.id.butNumber8:
                DVRProtocol.getInstance().sendKey((byte) 0x10);
                break;
            case R.id.butNumber0:
                DVRProtocol.getInstance().sendKey((byte) 0x12);
                break;
            case R.id.butDVRDown:
                DVRProtocol.getInstance().sendKey((byte) 0x05);
                break;
            case R.id.butDVRRight:
                DVRProtocol.getInstance().sendKey((byte) 0x07);
                break;
            case R.id.butDVRDEL:
                DVRProtocol.getInstance().sendKey((byte) 0x08);
                break;
            case R.id.butDVRESC:
                DVRProtocol.getInstance().sendKey((byte) 0x03);
                break;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected BasePresenter createPresenter() {
        return new BasePresenter();
    }


    @Override
    public void setPresenter(Object presenter) {

    }

    private Camera camera = null;
    private Camera.Parameters param = null;
    private boolean previewRunning = false;
    private boolean isOpen = false;

    private void openDVRCamera() {
        Gpio.writeGpio('h', 12, 1);//打开摄像头
        coreSurface.getHolder().addCallback(new CoreSurfaceViewCallback());
        coreSurface.getHolder().setType(coreSurface.getHolder().SURFACE_TYPE_PUSH_BUFFERS);
    }

    private class CoreSurfaceViewCallback implements SurfaceHolder.Callback {

        @Override
        public void surfaceChanged(SurfaceHolder holder, int format, int width,
                                   int height) {
        }

        @Override
        public void surfaceCreated(SurfaceHolder holder) {
            InitCamera(holder);
        }

        @Override
        public void surfaceDestroyed(SurfaceHolder holder) {
        }
    }

    // 初始化camera
    private void InitCamera(SurfaceHolder holder) {
        if (!isOpen) {
            camera = Camera.open(6); // 取得第一个摄像头
            param = camera.getParameters();// 获取param
            param.setPreviewSize(720, 576);// 设置预览大小 PAL:720*576 NTSC:720*480
            param.setPreviewFpsRange(4, 10);// 预览照片时每秒显示多少帧的范围张
            param.setPictureFormat(ImageFormat.JPEG);// 图片形式
            param.set("jpeg-quality", 95);
            param.setPictureSize(1600, 900);
            camera.setParameters(param);
            try {
                camera.setPreviewDisplay(holder);// 设置预览显示
            } catch (IOException e) {

            }
            // 进行预览
            if (!previewRunning) {
                camera.startPreview(); // 进行预览
                previewRunning = true; // 已经开始预览
            }
            isOpen = true;
        }

        param.setPreviewSize(702, 501);
        camera.setParameters(param);
    }

    // 关闭摄像头
    private void closeCamera() {
        if (camera != null) {
            if (previewRunning) {
                camera.stopPreview(); // 停止预览
                previewRunning = false;
            }
            camera.release();
            param = null;
            camera = null;
            isOpen = false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Gpio.writeGpio('h', 12, 0);//关闭摄像头
        closeCamera();
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }
}
