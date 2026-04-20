package com.lhxy.istationdevice.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.TextView;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.mvp.busset.LineNameModel;

import java.util.List;


public class LineChoiceAdapter extends BaseAdapter {

    private List<LineNameModel> data;
    private LayoutInflater inflater;
    private Context context;

    public LineChoiceAdapter(Context context, List<LineNameModel> list) {
        this.context = context;
        inflater = LayoutInflater.from(context);
        data = list;
    }

    public void replaceAll(List<LineNameModel> list) {
        if (data != null && !data.isEmpty()) {
            data.clear();
            data.addAll(list);
        }
    }

    public void cleanList() {
        data.clear();
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Object getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder = null;
        LineNameModel lineNameModel = data.get(position);
        if (convertView == null) {
            holder = new ViewHolder();
            convertView = inflater.inflate(R.layout.item_line_choice, parent,false);
            holder.cbLine = convertView.findViewById(R.id.cbLine);
            holder.tvUpStartName = convertView.findViewById(R.id.tvUpStartName);
            holder.tvUpEndName = convertView.findViewById(R.id.tvUpEndName);
            holder.tvDownStartName = convertView.findViewById(R.id.tvDownStartName);
            holder.tvDownEndName = convertView.findViewById(R.id.tvDownEndName);
            holder.tvLineAttribute = convertView.findViewById(R.id.tvLineAttribute);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.cbLine.setText(lineNameModel.getBusName());
        holder.tvUpStartName.setText(lineNameModel.getUpStartName());
        holder.tvUpEndName.setText(lineNameModel.getUpEndName());
        holder.tvDownStartName.setText(lineNameModel.getDownStartName());
        holder.tvDownEndName.setText(lineNameModel.getDownEndName());

        switch (lineNameModel.getAttribute()) {
            case 1:
                holder.tvLineAttribute.setText(R.string.basic_newspaper_attribute_open);
                break;
            case 2:
                holder.tvLineAttribute.setText(R.string.basic_newspaper_attribute_loop);
                break;
            case 3:
                holder.tvLineAttribute.setText(R.string.basic_newspaper_attribute_anti);
                break;
        }

        //判断CheckBox的状态
        if (lineNameModel.isChecked()) {
            holder.cbLine.setChecked(true);//选中
        } else {
            holder.cbLine.setChecked(false);//未选中
        }

        return convertView;
    }

    class ViewHolder {
        private CheckBox cbLine;
        private TextView tvUpStartName;
        private TextView tvUpEndName;
        private TextView tvDownStartName;
        private TextView tvDownEndName;
        private TextView tvLineAttribute;
    }


}
