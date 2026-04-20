package com.lhxy.istationdevice.ui.activity;

import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.lhxy.istationdevice.mvp.main.MainPresenter;
import com.lhxy.istationdevice.mvp.main.MainView;

import butterknife.Bind;
import butterknife.ButterKnife;

public class InfoBrowsActivity extends MvpActivity<MainView, MainPresenter> implements MainView {

    private final String TAG = "InfoBrowsActivity";
    @Bind(R.id.toolbar_title)
    TextView toolbarTitle;
    @Bind(R.id.toolbar)
    Toolbar toolbar;
    @Bind(R.id.lvInfoBrows)
    ListView lvInfoBrows;
    @Bind(R.id.tvLineTip)
    TextView tvLineTip;
    @Bind(R.id.lyNotInfo)
    LinearLayout lyNotInfo;
    @Bind(R.id.rlToolbar)
    RelativeLayout rlToolbar;
    @Bind(R.id.vInfo)
    View vInfo;
    @Bind(R.id.butAffirm)
    Button butAffirm;
    @Bind(R.id.rlAffirm)
    RelativeLayout rlAffirm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_infobrows);
        ButterKnife.bind(this);
        initView();
    }


    private void initView() {
        initToolBarBack(getResources().getString(R.string.infobrows_title));
        lyNotInfo.setVisibility(View.VISIBLE);
        rlAffirm.setVisibility(View.GONE);
    }

    @Override
    protected MainPresenter createPresenter() {
        return new MainPresenter(this);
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
    public void authorizationResult(int result, String msg) {

    }

    @Override
    public void setPresenter(Object presenter) {

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_del, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.del) {

        } else if (item.getItemId() == R.id.index) {
            setResult(RESULT_OK);
            finish();
        }
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }
}
