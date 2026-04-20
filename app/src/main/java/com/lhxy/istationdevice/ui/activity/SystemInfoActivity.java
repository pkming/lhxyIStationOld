package com.lhxy.istationdevice.ui.activity;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.FrameLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.log.LogUtils;
import com.lhxy.istationdevice.mvp.BaseFragment;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.lhxy.istationdevice.mvp.main.MainPresenter;
import com.lhxy.istationdevice.mvp.main.MainView;
import com.lhxy.istationdevice.ui.fragment.systeminfo.NetworkInfoFragment;
import com.lhxy.istationdevice.ui.fragment.systeminfo.VersionInfoFragment;

import java.util.List;

import butterknife.Bind;
import butterknife.ButterKnife;

public class SystemInfoActivity extends MvpActivity<MainView, MainPresenter> implements MainView {

    private final String TAG = "SystemInfoActivity";
    @Bind(R.id.toolbar_title)
    TextView toolbarTitle;
    @Bind(R.id.toolbar)
    Toolbar toolbar;
    @Bind(R.id.rlToolbar)
    RelativeLayout rlToolbar;
    @Bind(R.id.rb_radio_sys_version)
    RadioButton rbRadioSysVersion;
    @Bind(R.id.rb_radio_sys_network)
    RadioButton rbRadioSysNetwork;
    @Bind(R.id.rg_radio_sys_navigation)
    RadioGroup rgRadioSysNavigation;
    @Bind(R.id.flSysContext)
    FrameLayout flSysContext;

    BaseFragment baseFragment = null;
    private String tagShowFragment = "VersionInfoFragment";
    private FragmentManager fragmentManager;
    private FragmentTransaction transaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_sys_info);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        initToolBarBack(getResources().getString(R.string.sysinfo_title));
        fragmentManager = getSupportFragmentManager();
        //默认点击首页
        rgRadioSysNavigation.check(R.id.rb_radio_sys_version);
        baseFragment = new VersionInfoFragment();
        rgRadioSysNavigation.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup grou, int checkedId) {

                switch (checkedId) {
                    case R.id.rb_radio_sys_version:
                        tagShowFragment = "VersionInfoFragment";
                        break;
                    case R.id.rb_radio_sys_network:
                        tagShowFragment = "NetworkInfoFragment";
                        break;
                }
                loadFragment();
            }
        });
        loadFragment();
    }

    private void loadFragment() {
        transaction = fragmentManager.beginTransaction();
        //步骤一：添加一个FragmentTransaction的实例
        Fragment fragment = fragmentManager.findFragmentByTag(tagShowFragment);
        if (fragment != null) {
            List<Fragment> fragmentList = fragmentManager.getFragments();
            for (Fragment fragmentTmp : fragmentList) {
                if (fragmentTmp.getClass().getName().equals(fragment.getClass().getName())) {
                    transaction.show(fragmentTmp);
                } else {
                    transaction.hide(fragmentTmp);
                }
            }
            transaction.commit();
        } else {

            List<Fragment> fragmentList = fragmentManager.getFragments();
            for (Fragment fragmentTmp : fragmentList) {
                transaction.hide(fragmentTmp);
            }

            if (tagShowFragment.equals("VersionInfoFragment")) {
                baseFragment = new VersionInfoFragment();
            } else {
                baseFragment = new NetworkInfoFragment();
            }

            //步骤二：用add()方法加上Fragment的对象rightFragment
            transaction.add(R.id.flSysContext, baseFragment, tagShowFragment);
            //步骤三：调用commit()方法使得FragmentTransaction实例的改变生效
            transaction.commit();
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
            setResult(RESULT_OK);
            finish();
        }
        return true;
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
    protected void onDestroy() {
        super.onDestroy();
        LogUtils.d(TAG,"onDestroy");
        transaction=null;
        fragmentManager=null;
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }


}
