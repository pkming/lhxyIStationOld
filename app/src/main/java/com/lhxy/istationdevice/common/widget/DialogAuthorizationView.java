package com.lhxy.istationdevice.common.widget;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.annotation.StyleRes;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.lhxy.istationdevice.AppApplication;
import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;


/**
 * --
 * Created by 李凯 on 2017/11/13.
 */

public class DialogAuthorizationView extends Dialog {

    private Context context;
    private Button butOk;
    private Button butCancel;
    private String content;
    private EditText etAuthorName;
    private EditText etAuthorUser;
    private EditText etAuthorIp;

    private String strVersionName;
    private String strVersionContent;

    public DialogAuthorizationView(@NonNull Context context) {
        super(context, R.style.dialogPrompt);
        this.context = context;
    }

    public DialogAuthorizationView(@NonNull Context context, @StyleRes int themeResId) {
        super(context, themeResId);
        this.context = context;
    }

    protected DialogAuthorizationView(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
        this.context = context;
    }

    //重写onCreate方法，
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dlg_authorization);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        initView();
        initEvent();
    }

    private void initView() {
        butOk = (Button) this.findViewById(R.id.butOk);
        butCancel = (Button) this.findViewById(R.id.butCancel);
        etAuthorName = (EditText) this.findViewById(R.id.etAuthorName);
        etAuthorUser = (EditText) this.findViewById(R.id.etAuthorUser);
        etAuthorIp = (EditText) this.findViewById(R.id.etAuthorIp);
        etAuthorUser.setText(String.valueOf(SPUserInfoUtils.get(AppApplication.getContext(),"NetAdvertUser","admin")));
        etAuthorName.setText(String.valueOf(SPUserInfoUtils.get(AppApplication.getContext(),"NetAdvertID","")));
        String ipValue=context.getResources().getString(R.string.main_dlg_author_ip_value);
        etAuthorIp.setText(String.format(ipValue,String.valueOf(SPUserInfoUtils.get(AppApplication.getContext(),"netAdvertIP","39.104.66.194")),String.valueOf(SPUserInfoUtils.get(AppApplication.getContext(),"netAdvertPort","8081"))));
    }

    /**
     * 初始化界面的确定和取消监听器
     */
    private void initEvent() {

        butOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (etAuthorName.getText().toString().trim().length() == 0 || etAuthorIp.getText().toString().trim().length() == 0) {
                    Toast.makeText(context,R.string.main_dlg_author_user_ip_tip,Toast.LENGTH_LONG).show();
                    return;
                }

                if(etAuthorIp.getText().toString().split(":").length!=2){
                    Toast.makeText(context,R.string.main_dlg_author_ip_errer_tip,Toast.LENGTH_LONG).show();
                    return;
                }

                if (onOKclickListener != null) {
                    onOKclickListener.onSuccessClick(etAuthorName.getText().toString(),etAuthorIp.getText().toString(),etAuthorUser.getText().toString());
                }
            }
        });

        butCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (onOKclickListener != null) {
                    onOKclickListener.onCancelClick();
                }
            }
        });
    }

    private OnOKClickListener onOKclickListener;

    /**
     * 设置确定,关闭,发送验证码被点击的接口
     */
    public interface OnOKClickListener {
        void onSuccessClick(String name,String ip,String userName);
        void onCancelClick();
    }

    public void setOnOKClickListener(OnOKClickListener onOKClickListener) {
        this.onOKclickListener = onOKClickListener;
    }


}
