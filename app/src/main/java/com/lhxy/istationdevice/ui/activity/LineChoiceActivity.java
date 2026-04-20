package com.lhxy.istationdevice.ui.activity;

import android.os.Bundle;
import android.support.v7.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.lhxy.istationdevice.R;
import com.lhxy.istationdevice.common.utils.SPUserInfoUtils;
import com.lhxy.istationdevice.common.widget.DialogBusDirectionSeleView;
import com.lhxy.istationdevice.greendao.gen.BusLineInfoModel;
import com.lhxy.istationdevice.mvp.MvpActivity;
import com.lhxy.istationdevice.mvp.busset.BusSetPresenter;
import com.lhxy.istationdevice.mvp.busset.BusSetView;
import com.lhxy.istationdevice.mvp.busset.LineNameModel;
import com.lhxy.istationdevice.ui.adapter.LineChoiceAdapter;

import java.util.List;

import butterknife.Bind;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class LineChoiceActivity extends MvpActivity<BusSetView, BusSetPresenter> implements BusSetView {

    private final String TAG = "LineChoiceActivity";
    @Bind(R.id.toolbar_title)
    TextView toolbarTitle;
    @Bind(R.id.toolbar)
    Toolbar toolbar;
    @Bind(R.id.rlToolbar)
    RelativeLayout rlToolbar;
    @Bind(R.id.rlLineInfoTitle)
    RelativeLayout rlLineInfoTitle;
    @Bind(R.id.vLineList)
    View vLineList;
    @Bind(R.id.butAffirm)
    Button butAffirm;
    @Bind(R.id.rlAffirm)
    RelativeLayout rlAffirm;
    @Bind(R.id.lvLine)
    ListView lvLine;
    @Bind(R.id.tvLineTip)
    TextView tvLineTip;
    @Bind(R.id.lyNotLine)
    LinearLayout lyNotLine;

    private LineChoiceAdapter lineChoiceAdapter;
    private List<LineNameModel> lineNameModels;

    private String lineDirectionName = "S";
    private String lineName = "";
    private int lineAttribute = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.act_linelist);
        ButterKnife.bind(this);
        initView();
    }


    private void initView() {
        initToolBarBack(getResources().getString(R.string.line_choice_title));
        mvpPresenter.getLineList();

        lvLine.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            int currentNum = -1;

            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                for (LineNameModel lineNameModel : lineNameModels) { //遍历list集合中的数据
                    lineNameModel.setChecked(false);//全部设为未选中
                }
                if (currentNum == -1) { //选中
                    lineNameModels.get(position).setChecked(true);
                    lineName = lineNameModels.get(position).getBusName();
                    lineAttribute = lineNameModels.get(position).getAttribute();
                    currentNum = position;
                } else if (currentNum == position) { //同一个item选中变未选中
                    for (LineNameModel lineNameModel : lineNameModels) {
                        lineNameModel.setChecked(false);
                    }
                    currentNum = -1;
                } else if ((currentNum != position)) { //不是同一个item选中当前的，去除上一个选中的
                    for (LineNameModel lineNameModel : lineNameModels) {
                        lineNameModel.setChecked(false);
                    }
                    lineNameModels.get(position).setChecked(true);
                    currentNum = position;
                    lineName = lineNameModels.get(position).getBusName();
                    lineAttribute = lineNameModels.get(position).getAttribute();
                }
                lineChoiceAdapter.notifyDataSetChanged();//刷新adapter
            }
        });
    }

    @Override
    protected BusSetPresenter createPresenter() {
        return new BusSetPresenter(this);
    }

    @Override
    public void getLineNameDataSuccess(List<LineNameModel> list) {

        lineName = String.valueOf(SPUserInfoUtils.get(this, SPUserInfoUtils.BUSLINENAME, ""));
        lineAttribute = (int) SPUserInfoUtils.get(this, SPUserInfoUtils.LINEATTRIBUTE, 1);
        lineDirectionName = String.valueOf(SPUserInfoUtils.get(this, SPUserInfoUtils.BUSDIRECTIONNAME, ""));

        if (list != null && list.size() > 0) {

            if (!"".equals(lineName.trim())) {
                for (LineNameModel lineNameModel : list) { //遍历list集合中的数据
                    if (lineName.trim().equals(lineNameModel.getBusName().trim())) {
                        lineNameModel.setChecked(true);//全部设为未选中
                    } else {
                        lineNameModel.setChecked(false);//全部设为未选中
                    }
                }
            }

            lvLine.setVisibility(View.VISIBLE);
            lyNotLine.setVisibility(View.GONE);
            rlAffirm.setVisibility(View.VISIBLE);
            lineNameModels = list;
            lineChoiceAdapter = new LineChoiceAdapter(this, lineNameModels);
            lvLine.setAdapter(lineChoiceAdapter);
        } else {
            lvLine.setVisibility(View.GONE);
            lyNotLine.setVisibility(View.VISIBLE);
            rlAffirm.setVisibility(View.GONE);
        }

    }

    @Override
    public void getDataFail(String msg) {

    }

    @Override
    public void showLoading(String msg) {

    }

    @Override
    public void setPresenter(Object presenter) {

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
    protected void onDestroy() {
        super.onDestroy();
        lineChoiceAdapter=null;
        lineNameModels=null;
        ButterKnife.unbind(this);
//        RefWatcher refWatcher = AppApplication.getRefWatcher(this);//1
//        refWatcher.watch(this);
    }

    @OnClick(R.id.butAffirm)
    public void onViewClicked() {
        DialogBusDirectionSeleView dialogSingleSeleView = new DialogBusDirectionSeleView(this, lineDirectionName, lineName);
        dialogSingleSeleView.setOnOKClickListener(new DialogBusDirectionSeleView.OnOKClickListener() {
            @Override
            public void onOKClick(String strDirection) {
                dialogSingleSeleView.dismiss();

                BusLineInfoModel busLineInfoModel = new BusLineInfoModel();
                busLineInfoModel.setLineName((String) SPUserInfoUtils.get(LineChoiceActivity.this, SPUserInfoUtils.BUSLINENAME, ""));
                busLineInfoModel.setISelect(false);
                mvpPresenter.upBusLineInfo(busLineInfoModel);
                busLineInfoModel=null;

                SPUserInfoUtils.put(LineChoiceActivity.this, SPUserInfoUtils.BUSLINENAME, lineName);
                SPUserInfoUtils.put(LineChoiceActivity.this, SPUserInfoUtils.BUSDIRECTIONNAME, lineName + strDirection.substring(strDirection.length() - 1));
                SPUserInfoUtils.put(LineChoiceActivity.this, SPUserInfoUtils.ISSWITCHBUSLINE, true);
                SPUserInfoUtils.put(LineChoiceActivity.this, SPUserInfoUtils.LINEATTRIBUTE, lineAttribute);

                BusLineInfoModel busLineInfoModel1 = new BusLineInfoModel();
                busLineInfoModel1.setLineName(lineName);
                busLineInfoModel1.setISelect(true);
                mvpPresenter.upBusLineInfo(busLineInfoModel1);
                busLineInfoModel1=null;

                toastShow(R.string.line_line_switch_suc);
                finish();
            }

            @Override
            public void onCancelClick() {
                dialogSingleSeleView.dismiss();
            }
        });
        dialogSingleSeleView.show();
    }
}
