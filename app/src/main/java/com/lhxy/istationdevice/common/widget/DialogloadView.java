package com.lhxy.istationdevice.common.widget;

import android.app.Dialog;
import android.content.Context;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.annotation.StyleRes;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import com.lhxy.istationdevice.R;


/**
 * --
 * Created by 李凯 on 2017/11/13.
 */

public class DialogloadView extends Dialog {

    private Context context;
    private ImageView imageView;
    private TextView textView;

    public DialogloadView(@NonNull Context context) {
        super(context, R.style.dialogLoading);
        this.context=context;
        initView();
    }

    public DialogloadView(@NonNull Context context, @StyleRes int themeResId) {
        super(context, themeResId);
        this.context=context;
        initView();
    }

    protected DialogloadView(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
        this.context=context;
        initView();
    }

    private void initView() {
        setContentView(R.layout.dlg_loading);
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        imageView=(ImageView) this.findViewById(R.id.ivDloLoading);
        textView=(TextView) this.findViewById(R.id.tvText);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if(hasFocus && imageView!=null){
            Animation animation = AnimationUtils.loadAnimation(context, R.anim.dialog_load_rotate);
            imageView.startAnimation(animation);
        }
    }

    public void setTipTextView(String strTip){
        if(textView!=null){
            textView.setText(strTip);
        }
    }


}
