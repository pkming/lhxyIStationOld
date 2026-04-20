package com.lhxy.istationdevice.common.widget;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.annotation.StyleRes;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.JavaUtils;


/**
 * --
 * Created by 李凯 on 2017/11/13.
 */

public class DialogBusDirectionSeleView extends Dialog {

    private Context context;
    private Button butCancel;
    private Button butOk;
    private String content;
    private RadioGroup rgDirection;
    private RadioButton rbDirectionUpstream;
    private RadioButton rbDirectionDown;

    private String strVersionName;
    private String strVersionContent;

    private String strDirection = "S";
    private String lineName;

    public DialogBusDirectionSeleView(@NonNull Context context, String strDirection,String lineName) {
        super(context, R.style.dialogPrompt);
        this.context = context;
        this.strDirection = strDirection;
        this.lineName=lineName;
    }

    public DialogBusDirectionSeleView(@NonNull Context context, @StyleRes int themeResId) {
        super(context, themeResId);
        this.context = context;
    }

    protected DialogBusDirectionSeleView(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
        this.context = context;
    }

    //重写onCreate方法，
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dlg_bus_direction);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        initView();
        initEvent();
    }

    private void initView() {
        butCancel = (Button) this.findViewById(R.id.butCancel);
        butOk = (Button) this.findViewById(R.id.butOk);
        rgDirection = (RadioGroup) this.findViewById(R.id.rgDirection);
        rbDirectionUpstream = (RadioButton) this.findViewById(R.id.rbDirectionUpstream);
        rbDirectionDown = (RadioButton) this.findViewById(R.id.rbDirectionDown);

        if(!JavaUtils.isEmpty(lineName)){
            if(!(lineName.trim().equals(strDirection.trim().substring(0,strDirection.length()-1)))){
                rgDirection.check(R.id.rbDirectionUpstream);
                strDirection="S";
            }else {
                if (strDirection.endsWith("S")) {
                    rgDirection.check(R.id.rbDirectionUpstream);
                    strDirection="S";
                }else {
                    rgDirection.check(R.id.rbDirectionDown);
                    strDirection="X";
                }
            }
        }else {
            rgDirection.check(R.id.rbDirectionUpstream);
            strDirection="S";
        }


    }

    /**
     * 初始化界面的确定和取消监听器
     */
    private void initEvent() {

        rgDirection.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                switch (checkedId) {
                    case R.id.rbDirectionUpstream:
                        strDirection = "S";
                        break;
                    case R.id.rbDirectionDown:
                        strDirection = "X";
                        break;
                }
            }
        });

        butOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onOKclickListener != null) {
                    onOKclickListener.onOKClick(strDirection);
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
        void onOKClick(String strDirection);

        void onCancelClick();
    }

    public void setOnOKClickListener(OnOKClickListener onOKClickListener) {
        this.onOKclickListener = onOKClickListener;
    }

    public void setContext(String context) {
        this.content = context;
    }


}
