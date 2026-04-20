package com.lhxy.istationdevice.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.lhxy.istationdevice.R;

import java.util.List;

/**
 * --
 * Created by 李凯 on 2019/5/23.
 */
public class InfoSelectorAdapter extends BaseAdapter {

    private List<String> mList;
    private Context mContext;
    private LayoutInflater inflater;

    public InfoSelectorAdapter(Context pContext, List<String> pList) {
        this.mContext = pContext;
        this.mList = pList;
        inflater = LayoutInflater.from(pContext);
    }

    @Override
    public int getCount() {
        return mList.size();
    }

    @Override
    public Object getItem(int position) {
        return mList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder = null;
        String lineNameModel = mList.get(position);
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = inflater.inflate(R.layout.item_info_select, parent,false);
            holder.tvName = convertView.findViewById(R.id.tvName);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }
        holder.tvName.setText(lineNameModel);
        return convertView;
    }

    class ViewHolder {
        private TextView tvName;
    }
}
