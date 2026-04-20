package com.lhxy.istationdevice.common.widget;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.annotation.StyleRes;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.lhxy.istationdevice.R;


/**
 * --
 * Created by 李凯 on 2017/11/13.
 */

public class DialogSingleView extends Dialog {

    private Context context;
    private Button butOk;
    private String content;
    private OnOKCancelClickListener onOKCancelClickListener;

    public DialogSingleView(Builder builder) {
        super(builder.context, R.style.dialogPrompt);
        this.context = builder.context;
        this.content = builder.content;
        this.onOKCancelClickListener = builder.onOKCancelClickListener;
    }

    public DialogSingleView(@NonNull Context context, @StyleRes int themeResId) {
        super(context, themeResId);
        this.context = context;
    }

    protected DialogSingleView(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
        this.context = context;
    }

    //重写onCreate方法，
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dlg_single);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        initView();
        initEvent();
    }

    private void initView() {
        butOk = (Button) this.findViewById(R.id.butOk);
        ((TextView) this.findViewById(R.id.tvTip)).setText(content);
    }

    /**
     * 初始化界面的确定和取消监听器
     */
    private void initEvent() {

        butOk.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onOKCancelClickListener != null) {
                    onOKCancelClickListener.onOKClick();
                }
            }
        });
    }


    /**
     * 设置确定,关闭,发送验证码被点击的接口
     */
    public interface OnOKCancelClickListener {
        void onOKClick();
    }

    public void setContent(String content) {
        this.content = content;
    }

    public static final class Builder {

        private Context context;
        private String content;
        private OnOKCancelClickListener onOKCancelClickListener;

        public Builder(Context context) {
            this.context = context;
        }

        public Builder setContent(String content) {
            this.content = content;
            return this;
        }

        public Builder setOnOKClickListener(OnOKCancelClickListener onOKCancelClickListener) {
            this.onOKCancelClickListener = onOKCancelClickListener;
            return this;
        }

        public DialogSingleView build() {
            return new DialogSingleView(this);
        }
    }
}
