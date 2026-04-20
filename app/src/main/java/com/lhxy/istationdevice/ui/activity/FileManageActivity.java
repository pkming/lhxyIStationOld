package com.lhxy.istationdevice.ui.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.language.SPUtil;
import com.lhxy.istationdevice.common.widget.DialogConfirmView;
import com.lhxy.istationdevice.common.widget.DialogloadView;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.lhxy.istationdevice.mvp.file.FilePresenter;
import com.lhxy.istationdevice.mvp.file.FileView;

import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class FileManageActivity extends MvpActivity<FileView, FilePresenter> implements FileView {

    private final String TAG = "SiteLearnActivity";
    @Bind(R.id.toolbar_title)
    TextView toolbarTitle;
    @Bind(R.id.toolbar)
    Toolbar toolbar;
    @Bind(R.id.butImport)
    Button butImport;
    @Bind(R.id.butExport)
    Button butExport;
    @Bind(R.id.tvFileTips)
    TextView tvFileTips;
    @Bind(R.id.butUpgrade)
    Button butUpgrade;
    @Bind(R.id.tvUpgradeFile)
    TextView tvUpgradeFile;
    @Bind(R.id.butExportLog)
    Button butExportLog;

    private String upgradeFileName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_file_manage);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        initToolBarBack(getResources().getString(R.string.filemanage_title));
        String fileName = mvpPresenter.readApk();
        upgradeFileName = getResources().getString(R.string.file_upgrade_find);
        if (!fileName.trim().equals("")) {
            tvUpgradeFile.setText(String.format(upgradeFileName, fileName));
            ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_000000);
            butUpgrade.setTextColor(csl);
            butUpgrade.setBackgroundResource(R.drawable.btn_basic_setup_bg);
            butUpgrade.setEnabled(true);
        }

        if (mvpPresenter.checkTFLogCatalogue()) {
            ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_000000);
            butExportLog.setTextColor(csl);
            butExportLog.setBackgroundResource(R.drawable.btn_basic_setup_bg);
            butExportLog.setEnabled(true);
        }

        // 检测移动sd存储卡广播
        sdReceiver = new SDReceiver();
        IntentFilter sdFilter = new IntentFilter();
        sdFilter.addAction(Intent.ACTION_MEDIA_MOUNTED);
        sdFilter.addAction(Intent.ACTION_MEDIA_UNMOUNTED);
        sdFilter.addAction(Intent.ACTION_MEDIA_REMOVED);
        sdFilter.addAction(Intent.ACTION_MEDIA_BAD_REMOVAL);
        sdFilter.addDataScheme("file");
        // 动态注册BroadcastReceiver
        registerReceiver(sdReceiver, sdFilter);
    }

    @Override
    protected FilePresenter createPresenter() {
        return new FilePresenter(this);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_index, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.index) {
            setResult(RESULT_OK);
            finish();
        }
        return true;
    }

    @Override
    public void getDataSuccess(int type, int result, String msg) {
        tvFileTips.setText(msg);
        tvFileTips.setVisibility(View.VISIBLE);
        if (type == 1) {
            if (result == 0) {
                if (shouldSkipAutoReboot()) {
                    tvFileTips.setText(msg + "\n当前运行环境不自动重启，请手动重新打开应用。");
                    return;
                }
                new Thread() {
                    @Override
                    public void run() {
                        super.run();
                        try {
                            Thread.sleep(1000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                PowerManager pManager = (PowerManager) getSystemService(POWER_SERVICE);
                                if (pManager != null) {
                                    pManager.reboot("重启");
                                } else {
                                    tvFileTips.setText(msg + "\n系统未执行自动重启，请手动重新打开应用。");
                                }
                            }
                        });

                    }
                }.start();
            }
        }

    }

    private boolean shouldSkipAutoReboot() {
        return isLikelyEmulator();
    }

    private boolean isLikelyEmulator() {
        return Build.FINGERPRINT != null && Build.FINGERPRINT.contains("generic")
                || Build.MODEL != null && (Build.MODEL.contains("Emulator") || Build.MODEL.contains("Android SDK built for x86"))
                || Build.MANUFACTURER != null && Build.MANUFACTURER.toLowerCase().contains("netease")
                || Build.BRAND != null && Build.BRAND.startsWith("generic")
                || Build.DEVICE != null && Build.DEVICE.startsWith("generic")
                || Build.PRODUCT != null && (Build.PRODUCT.contains("sdk") || Build.PRODUCT.contains("emulator") || Build.PRODUCT.contains("simulator"));
    }

    @Override
    public void getDataFail(String msg) {

    }

    private DialogloadView dialogloadView;

    @Override
    public void showLoading(String msg) {
        dialogloadView = new DialogloadView(this);
        dialogloadView.setTipTextView(msg);
        dialogloadView.show();
    }

    @Override
    public void hideLoading() {
        if (dialogloadView != null) {
            dialogloadView.dismiss();
        }
    }

    @Override
    public void setPresenter(Object presenter) {

    }

    private volatile DialogConfirmView dialogConfirmView;

    @OnClick({R.id.butImport, R.id.butExport, R.id.butUpgrade, R.id.butExportLog})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.butImport:
                tvFileTips.setVisibility(View.GONE);
                dialogConfirmView = new DialogConfirmView.Builder(this).setContent(getResources().getString(R.string.file_import_tip)).setButOkTxt(getResources().getString(R.string.confirm)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                    @Override
                    public void onOKClick() {
                        dialogConfirmView.dismiss();
                        mvpPresenter.fileImport();
                    }

                    @Override
                    public void onCancelClick() {
                        dialogConfirmView.dismiss();
                    }
                }).build();
                dialogConfirmView.show();
                break;
            case R.id.butExport:
                tvFileTips.setVisibility(View.GONE);
                dialogConfirmView = new DialogConfirmView.Builder(this).setContent(getResources().getString(R.string.file_export_tip)).setButOkTxt(getResources().getString(R.string.confirm)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                    @Override
                    public void onOKClick() {
                        dialogConfirmView.dismiss();
                        mvpPresenter.fileExport();
                    }

                    @Override
                    public void onCancelClick() {
                        dialogConfirmView.dismiss();
                    }
                }).build();
                dialogConfirmView.show();
                break;
            case R.id.butUpgrade:
                tvFileTips.setVisibility(View.GONE);
                dialogConfirmView = new DialogConfirmView.Builder(this).setContent(getResources().getString(R.string.file_upgrade_tip)).setButOkTxt(getResources().getString(R.string.confirm)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                    @Override
                    public void onOKClick() {
                        dialogConfirmView.dismiss();
                        try {
                            PackageManager packageManager = getPackageManager();
                            Intent intent = packageManager.getLaunchIntentForPackage("com.lhxy.rebootk80");
                            int seleLanguage = SPUtil.getInstance(AppApplication.getContext()).getSelectLanguage();
                            if (seleLanguage > 2) {
                                seleLanguage = 3;
                            }
                            intent.putExtra("seleLanguage", "" + seleLanguage);
                            startActivity(intent);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        mvpPresenter.apkUpgrade();
                    }

                    @Override
                    public void onCancelClick() {
                        dialogConfirmView.dismiss();
                    }
                }).build();
                dialogConfirmView.show();
                break;
            case R.id.butExportLog:
//                tvFileTips.setVisibility(View.GONE);
                dialogConfirmView = new DialogConfirmView.Builder(this).setContent(getResources().getString(R.string.file_export_log_tip)).setButOkTxt(getResources().getString(R.string.confirm)).setOnOKClickListener(new DialogConfirmView.OnOKCancelClickListener() {
                    @Override
                    public void onOKClick() {
                        dialogConfirmView.dismiss();
                        mvpPresenter.fileExportLog();
                    }

                    @Override
                    public void onCancelClick() {
                        dialogConfirmView.dismiss();
                    }
                }).build();
                dialogConfirmView.show();
                break;
        }
    }

    private SDReceiver sdReceiver;

    private class SDReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            // TODO Auto-generated method stub
            String fileName = mvpPresenter.readApk();
            if (!fileName.trim().equals("")) {
                tvUpgradeFile.setText(String.format(upgradeFileName, fileName));
                ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_000000);
                butUpgrade.setTextColor(csl);
                butUpgrade.setBackgroundResource(R.drawable.btn_basic_setup_bg);
                butUpgrade.setEnabled(true);
            } else {
                tvUpgradeFile.setText("");
                ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_414141);
                butUpgrade.setTextColor(csl);
                butUpgrade.setBackgroundResource(R.drawable.btn_upgrade_bg);
                butUpgrade.setEnabled(false);
            }

            if (mvpPresenter.checkTFLogCatalogue()) {
                ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_000000);
                butExportLog.setTextColor(csl);
                butExportLog.setBackgroundResource(R.drawable.btn_basic_setup_bg);
                butExportLog.setEnabled(true);
            } else {
                ColorStateList csl = (ColorStateList) getResources().getColorStateList(R.color.c_414141);
                butExportLog.setTextColor(csl);
                butExportLog.setBackgroundResource(R.drawable.btn_upgrade_bg);
                butExportLog.setEnabled(false);
            }
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (sdReceiver != null) {
            unregisterReceiver(sdReceiver);
            sdReceiver = null;
        }
        dialogConfirmView = null;
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }

}
