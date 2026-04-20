package com.lhxy.istationdevice.ui.activity;

import android.graphics.Rect;
import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.KeyboardUtils;
import com.lhxy.istationdevice.mvp.BasePresenter;
import com.lhxy.istationdevice.mvp.BaseView;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.rengwuxian.materialedittext.MaterialEditText;

import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class LoginActivity extends MvpActivity<BaseView, BasePresenter> implements BaseView {

    private final String TAG = "LoginActivity";
    @Bind(R.id.toolbar_title)
    TextView toolbarTitle;
    @Bind(R.id.toolbar)
    Toolbar toolbar;
    @Bind(R.id.etUserName)
    MaterialEditText etUserName;
    @Bind(R.id.lyUserName)
    LinearLayout lyUserName;
    @Bind(R.id.etUserPwd)
    MaterialEditText etUserPwd;
    @Bind(R.id.lyUserPwd)
    LinearLayout lyUserPwd;
    @Bind(R.id.butLogin)
    Button butLogin;
    @Bind(R.id.lyLoginRoot)
    LinearLayout lyLoginRoot;
    @Bind(R.id.rlLoginRoot)
    RelativeLayout rlLoginRoot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_login);
        ButterKnife.bind(this);
        initView();
    }

    private void initView() {
        initToolBarBack(getResources().getString(R.string.login_title));
        keepLoginBtnNotOver(lyLoginRoot,rlLoginRoot);
    }

    @Override
    protected BasePresenter createPresenter() {
        return new BasePresenter();
    }

    @Override
    public void setPresenter(Object presenter) {

    }

    @OnClick(R.id.butLogin)
    public void onViewClicked() {
        if (etUserName.getText().toString().trim().length() == 0 || etUserPwd.getText().toString().trim().length() == 0) {
            toastShow(R.string.login_notnull_hint1);
            return;
        }

        if (!etUserName.getText().toString().trim().equals("admin") || !etUserPwd.getText().toString().trim().equals("999999")) {
            toastShow(R.string.login_error_hint1);
            return;
        }

        showIntent(this, MenuActivity.class);
        finish();
    }

    /**
     * 保持登录按钮始终不会被覆盖
     *
     * @param root
     * @param subView
     */
    private void keepLoginBtnNotOver(final View root, final View subView) {
        root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect rect = new Rect();
                // 获取root在窗体的可视区域
                root.getWindowVisibleDisplayFrame(rect);
                // 获取root在窗体的不可视区域高度(被其他View遮挡的区域高度)
                int rootInvisibleHeight = root.getRootView().getHeight() - rect.bottom;
                // 若不可视区域高度大于200，则键盘显示,其实相当于键盘的高度
                if (rootInvisibleHeight > 200) {
                    // 显示键盘时
                    int srollHeight = rootInvisibleHeight - (root.getHeight() - subView.getHeight()) - KeyboardUtils.getNavigationBarHeight(root.getContext());
                    if (srollHeight > 0) {//当键盘高度覆盖按钮时
                        root.scrollTo(0, srollHeight);
                    }
                } else {
                    // 隐藏键盘时
                    root.scrollTo(0, 0);
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }
}
