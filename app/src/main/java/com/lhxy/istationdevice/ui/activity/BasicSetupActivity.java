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
import com.lhxy.istationdevice.ui.fragment.systemsetup.LanguageSetupFragment;
import com.lhxy.istationdevice.ui.fragment.systemsetup.NetworkSetupFragment;
import com.lhxy.istationdevice.ui.fragment.systemsetup.NewspaperSetupFragment;
import com.lhxy.istationdevice.ui.fragment.systemsetup.OtherSetupFragment;
import com.lhxy.istationdevice.ui.fragment.systemsetup.SerialPortSetupFragment;
import com.lhxy.istationdevice.ui.fragment.systemsetup.TTSSetupFragment;
import com.lhxy.istationdevice.ui.fragment.systemsetup.WirelessSetupFragment;

import java.util.List;

import butterknife.Bind;
import butterknife.ButterKnife;

public class BasicSetupActivity extends MvpActivity<MainView, MainPresenter> implements MainView {

    private final String TAG = "BasicSetupActivity";

    BaseFragment baseFragment = null;
    @Bind(R.id.toolbar_title)
    TextView toolbarTitle;
    @Bind(R.id.toolbar)
    Toolbar toolbar;
    @Bind(R.id.rlToolbar)
    RelativeLayout rlToolbar;
    @Bind(R.id.rb_radio_newspaper)
    RadioButton rbRadioNewspaper;
    @Bind(R.id.rb_radio_network)
    RadioButton rbRadioNetwork;
    @Bind(R.id.rb_radio_serial_port)
    RadioButton rbRadioSerialPort;
    @Bind(R.id.rb_radio_language)
    RadioButton rbRadioLanguage;
    @Bind(R.id.rg_radio_setup_navigation)
    RadioGroup rgRadioSetupNavigation;
    @Bind(R.id.flSetupContext)
    FrameLayout flSetupContext;

    private String tagShowFragment="NewspaperSetupFragment";
    private FragmentManager fragmentManager;
    private FragmentTransaction transaction;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_basic_setup);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        initToolBarBack(getResources().getString(R.string.systemsetup_title));
        fragmentManager = getSupportFragmentManager();
        //默认点击首页
        rgRadioSetupNavigation.check(R.id.rb_radio_newspaper);
        baseFragment = new NewspaperSetupFragment();
        rgRadioSetupNavigation.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup grou, int checkedId) {

                switch (checkedId) {
                    case R.id.rb_radio_newspaper:
                        tagShowFragment="NewspaperSetupFragment";
                        break;
                    case R.id.rb_radio_network:
                        tagShowFragment="NetworkSetupFragment";
                        break;
                    case R.id.rb_radio_serial_port:
                        tagShowFragment="SerialPortSetupFragment";
                        break;
                    case R.id.rb_radio_tts:
                        tagShowFragment="TTSSetupFragment";
                        break;
                    case R.id.rb_radio_language:
                        tagShowFragment="LanguageSetupFragment";
                        break;
                    case R.id.rb_radio_other:
                        tagShowFragment="OtherSetupFragment";
                        break;
                    case R.id.rb_radio_wireless:
                        tagShowFragment="WirelessSetupFragment";
                        break;
                }

                loadFragment();
            }
        });

        loadFragment();
    }

    private void loadFragment() {
        //步骤一：添加一个FragmentTransaction的实例
        transaction = fragmentManager.beginTransaction();
        Fragment fragment=fragmentManager.findFragmentByTag(tagShowFragment);
        if (fragment!=null) {
            List<Fragment> fragmentList=fragmentManager.getFragments();
            for (Fragment fragmentTmp:fragmentList){
                if(fragmentTmp.getClass().getName().equals(fragment.getClass().getName())){
                    transaction.show(fragmentTmp);
                }else {
                    transaction.hide(fragmentTmp);
                }
            }
            transaction.commit();
        }else {
            List<Fragment> fragmentList = fragmentManager.getFragments();
            for (Fragment fragmentTmp : fragmentList) {
                transaction.hide(fragmentTmp);
            }

            if(tagShowFragment.equals("NewspaperSetupFragment")){
                baseFragment = new NewspaperSetupFragment();
            }else if(tagShowFragment.equals("NetworkSetupFragment")){
                baseFragment = new NetworkSetupFragment();
            }else if(tagShowFragment.equals("SerialPortSetupFragment")){
                baseFragment = new SerialPortSetupFragment();
            }else if(tagShowFragment.equals("TTSSetupFragment")){
                baseFragment = new TTSSetupFragment();
            }else if(tagShowFragment.equals("LanguageSetupFragment")){
                baseFragment = new LanguageSetupFragment();
            }else if(tagShowFragment.equals("OtherSetupFragment")){
                baseFragment = new OtherSetupFragment();
            }else if(tagShowFragment.equals("WirelessSetupFragment")){
                baseFragment = new WirelessSetupFragment();
            }

            //步骤二：用add()方法加上Fragment的对象rightFragment
            transaction.add(R.id.flSetupContext, baseFragment,tagShowFragment);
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
