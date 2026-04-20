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

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.mvp.BaseFragment;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.lhxy.istationdevice.mvp.main.MainPresenter;
import com.lhxy.istationdevice.mvp.main.MainView;
import com.lhxy.istationdevice.ui.fragment.sitelearn.OtherCollectionFragment;
import com.lhxy.istationdevice.ui.fragment.sitelearn.SiteCollectionFragment;

import java.util.List;

import butterknife.Bind;
import butterknife.ButterKnife;

public class SiteCollectionActivity extends MvpActivity<MainView, MainPresenter> implements MainView {

    private final String TAG = "SiteCollectionActivity";
    @Bind(R.id.toolbar_title)
    TextView toolbarTitle;
    @Bind(R.id.toolbar)
    Toolbar toolbar;
    @Bind(R.id.rlToolbar)
    RelativeLayout rlToolbar;
    @Bind(R.id.rb_radio_site_learn)
    RadioButton rbRadioSiteLearn;
    @Bind(R.id.rb_radio_other)
    RadioButton rbRadioOther;
    @Bind(R.id.flSiteContext)
    FrameLayout flSiteContext;
    @Bind(R.id.rg_radio_learn_navigation)
    RadioGroup rgRadioLearnNavigation;

    BaseFragment baseFragment = null;
    private String tagShowFragment="SiteCollectionFragment";
    private FragmentManager fragmentManager;
    private FragmentTransaction transaction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_site_collection);
        ButterKnife.bind(this);
        initView();
        AppApplication.gotoSiteCollection = true;
    }

    private void initView() {
        initToolBarBack(getResources().getString(R.string.sitelearn_title));
        fragmentManager = getSupportFragmentManager();
        //默认点击首页
        rgRadioLearnNavigation.check(R.id.rb_radio_site_learn);
        baseFragment =new SiteCollectionFragment();
        rgRadioLearnNavigation.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup grou, int checkedId) {

                switch (checkedId) {
                    case R.id.rb_radio_site_learn:
                        tagShowFragment="SiteCollectionFragment";
                        break;
                    case R.id.rb_radio_other:
                        tagShowFragment="OtherCollectionFragment";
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

            if(tagShowFragment.equals("SiteCollectionFragment")){
                baseFragment=new SiteCollectionFragment();
            }else {
                baseFragment=new OtherCollectionFragment();
            }

            //步骤二：用add()方法加上Fragment的对象rightFragment
            transaction.add(R.id.flSiteContext, baseFragment,tagShowFragment);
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
        toastShow(msg);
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
        transaction=null;
        fragmentManager=null;
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }
}
