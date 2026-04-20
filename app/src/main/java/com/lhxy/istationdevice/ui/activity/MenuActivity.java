package com.lhxy.istationdevice.ui.activity;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.lhxy.istationdevice.mvp.main.MainPresenter;
import com.lhxy.istationdevice.mvp.main.MainView;

import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class MenuActivity extends MvpActivity<MainView, MainPresenter> implements MainView {

    private final String TAG = "MenuActivity";

    private final int REQUEST_SET_CODE = 1000;
    @Bind(R.id.toolbar_title)
    TextView toolbarTitle;
    @Bind(R.id.toolbar)
    Toolbar toolbar;
    @Bind(R.id.tvLineSele)
    TextView tvLineSele;
    @Bind(R.id.lyLineSele)
    RelativeLayout lyLineSele;
    @Bind(R.id.tvSiteLearn)
    TextView tvSiteLearn;
    @Bind(R.id.lySiteLearn)
    RelativeLayout lySiteLearn;
    @Bind(R.id.tvFileManage)
    TextView tvFileManage;
    @Bind(R.id.lyFileManage)
    RelativeLayout lyFileManage;
    @Bind(R.id.tvSystemSet)
    TextView tvSystemSet;
    @Bind(R.id.lySystemSet)
    RelativeLayout lySystemSet;
    @Bind(R.id.tvVoiceCall)
    TextView tvVoiceCall;
    @Bind(R.id.lyVoiceCall)
    RelativeLayout lyVoiceCall;
    @Bind(R.id.tvDispatchingCenter)
    TextView tvDispatchingCenter;
    @Bind(R.id.lyDispatchingCenter)
    RelativeLayout lyDispatchingCenter;
    @Bind(R.id.tvInfoBrowsing)
    TextView tvInfoBrowsing;
    @Bind(R.id.lyInfoBrowsing)
    RelativeLayout lyInfoBrowsing;
    @Bind(R.id.tvSysInfo)
    TextView tvSysInfo;
    @Bind(R.id.lySysInfo)
    RelativeLayout lySysInfo;
    @Bind(R.id.lyFinance1)
    LinearLayout lyFinance1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_menu);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        initToolBarBack(getResources().getString(R.string.menu_title));

        ImageView iv = new ImageView(this);
        Drawable mDrawable = getResources().getDrawable(R.drawable.ic_launcher);
        iv.setImageDrawable(mDrawable);
    }

    @Override
    protected MainPresenter createPresenter() {
        return new MainPresenter(this);
    }

    @Override
    public void getDataSuccess() {

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_SET_CODE) {
            if (resultCode == RESULT_OK) {
                finish();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_index, menu);
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.index) {
            finish();
        }
        return true;
    }


    @Override
    public void getDataFail(String msg) {

    }

    @Override
    public void showLoading(String msg) {

    }

    @Override
    public void authorizationResult(int result, String msg) {

    }

    @Override
    public void setPresenter(Object presenter) {

    }

    @OnClick({R.id.lyLineSele, R.id.lySiteLearn, R.id.lyFileManage, R.id.lySystemSet, R.id.lyVoiceCall, R.id.lyDispatchingCenter, R.id.lyInfoBrowsing, R.id.lySysInfo})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.lyLineSele:
                showIntentForResult(this, LineChoiceActivity.class, REQUEST_SET_CODE);
                break;
            case R.id.lySiteLearn:
                showIntentForResult(this, SiteCollectionActivity.class, REQUEST_SET_CODE);
                break;
            case R.id.lyFileManage:
                showIntentForResult(this, FileManageActivity.class, REQUEST_SET_CODE);
                break;
            case R.id.lyVoiceCall:
                showIntentForResult(this, VoiceCallActivity.class, REQUEST_SET_CODE);
                break;
            case R.id.lyDispatchingCenter:
                showIntentForResult(this,DispatchCenterActivity.class,REQUEST_SET_CODE);
                break;
            case R.id.lyInfoBrowsing:
                showIntentForResult(this,InfoBrowsActivity.class,REQUEST_SET_CODE);
                break;
            case R.id.lySystemSet:
                showIntentForResult(this, BasicSetupActivity.class, REQUEST_SET_CODE);
                break;
            case R.id.lySysInfo:
                showIntentForResult(this, SystemInfoActivity.class,REQUEST_SET_CODE);
                break;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }
}
