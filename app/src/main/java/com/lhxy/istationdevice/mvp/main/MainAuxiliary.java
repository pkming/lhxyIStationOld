package com.lhxy.istationdevice.mvp.main;

import android.content.Context;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.lhxy.istationdevice.R;

public class MainAuxiliary {

    /**
     * 生成省略号
     * @param context
     * @param lyEllipsis
     */
    public void produceEllipsisLayout(Context context,LinearLayout lyEllipsis) {
        LinearLayout llIvEllipsis = new LinearLayout(context);
        llIvEllipsis.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        llIvEllipsis.setGravity(Gravity.CENTER);
        ImageView ivEllipsis = new ImageView(context);
        ivEllipsis.setBackgroundResource(R.drawable.shape_ellipsis_circular);
        llIvEllipsis.addView(ivEllipsis);

        LinearLayout llIvEllipsis1 = new LinearLayout(context);
        llIvEllipsis1.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        llIvEllipsis1.setGravity(Gravity.CENTER);
        ImageView ivEllipsis1 = new ImageView(context);
        ivEllipsis1.setBackgroundResource(R.drawable.shape_ellipsis_circular);
        llIvEllipsis1.addView(ivEllipsis1);
        lyEllipsis.addView(llIvEllipsis1);

        LinearLayout llIvEllipsis2 = new LinearLayout(context);
        llIvEllipsis2.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        llIvEllipsis2.setGravity(Gravity.CENTER);
        ImageView ivEllipsis2 = new ImageView(context);
        ivEllipsis2.setBackgroundResource(R.drawable.shape_ellipsis_circular);
        llIvEllipsis2.addView(ivEllipsis2);
        lyEllipsis.addView(llIvEllipsis2);

        LinearLayout llIvEllipsis3 = new LinearLayout(context);
        llIvEllipsis3.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        llIvEllipsis3.setGravity(Gravity.CENTER);
        ImageView ivEllipsis3 = new ImageView(context);
        ivEllipsis3.setBackgroundResource(R.drawable.shape_ellipsis_circular);
        llIvEllipsis3.addView(ivEllipsis3);
        lyEllipsis.addView(llIvEllipsis3);

        LinearLayout llIvEllipsis4 = new LinearLayout(context);
        llIvEllipsis4.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        llIvEllipsis4.setGravity(Gravity.CENTER);
        ImageView ivEllipsis4 = new ImageView(context);
        ivEllipsis4.setBackgroundResource(R.drawable.shape_ellipsis_circular);
        llIvEllipsis4.addView(ivEllipsis4);
        lyEllipsis.addView(llIvEllipsis4);

        LinearLayout llIvEllipsis5 = new LinearLayout(context);
        llIvEllipsis5.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        llIvEllipsis5.setGravity(Gravity.CENTER);
        ImageView ivEllipsis5 = new ImageView(context);
        ivEllipsis5.setBackgroundResource(R.drawable.shape_ellipsis_circular);
        llIvEllipsis5.addView(ivEllipsis5);
        lyEllipsis.addView(llIvEllipsis5);
    }
}
