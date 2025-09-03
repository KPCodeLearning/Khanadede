package com.cscodetech.lunchbox.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.adepter.SPlanAdapter;
import com.cscodetech.lunchbox.model.PackageMain;
import com.cscodetech.lunchbox.model.PackagelistItem;
import com.cscodetech.lunchbox.model.RestuarantDataItem;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class SubscriptionPlanActivity extends BaseActivity implements SPlanAdapter.RecyclerTouchListener, GetResult.MyListener {

    @BindView(R.id.img_back)
    public ImageView imgBack;
    @BindView(R.id.recycler_plan)
    public RecyclerView recyclerPlan;
    @BindView(R.id.txt_planprize)
    public TextView txtPlanprize;
    @BindView(R.id.txt_subnow)
    public TextView txtSubnow;
    @BindView(R.id.lvl_subnow)
    public LinearLayout lvlSubnow;
    RestuarantDataItem item;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription_plan);
        ButterKnife.bind(this);
        sessionManager=new SessionManager(this);
        custPrograssbar = new CustPrograssbar();
        item = getIntent().getParcelableExtra("mayclass");
        GridLayoutManager layoutManager1 = new GridLayoutManager(this, 1);
        layoutManager1.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerPlan.setLayoutManager(layoutManager1);
        recyclerPlan.setItemAnimator(new DefaultItemAnimator());
        getPlan();

    }

    private void getPlan() {

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("rid", item.getRestId());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getPackege(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    @Override
    public void callback(JsonObject result, String callNo) {

        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                PackageMain packageMain = gson.fromJson(result.toString(), PackageMain.class);
                if (packageMain.getResult().equalsIgnoreCase("true")) {
                    recyclerPlan.setAdapter(new SPlanAdapter(this, packageMain.getPackagelist(), this));

                }

            }
        } catch (Exception e) {
e.printStackTrace();
        }
    }


    @OnClick({R.id.img_back, R.id.txt_subnow})
    public void onBindClick(View view) {
        int id = view.getId();
        if (id == R.id.img_back) {
            finish();
        } else if (id == R.id.txt_subnow) {
            if (packagelistItem != null) {
                startActivity(new Intent(this, SubcriptionActivity.class).putExtra("subclass", packagelistItem).putExtra("myclass", item));

            }
        } else {
            throw new IllegalStateException("Unexpected value: " + view.getId());
        }
    }
    PackagelistItem packagelistItem;
    @Override
    public void onClickSPlanItem(PackagelistItem titel, int position) {
        lvlSubnow.setVisibility(View.VISIBLE);
        packagelistItem=titel;
        txtPlanprize.setText(sessionManager.getStringData(SessionManager.currency)+packagelistItem.getPrice());
    }

    @Override
    public void onClickSPlanDItem(String dscp) {
        detailPlan(this,dscp);
    }

    public void detailPlan(Context context, String s) {


        Activity activity = (Activity) context;
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(activity);
        View rootView = activity.getLayoutInflater().inflate(R.layout.sdcp_layout, null);
        mBottomSheetDialog.setContentView(rootView);
        TextView txtDscp = rootView.findViewById(R.id.txt_dscp);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            txtDscp.setText(Html.fromHtml(s, Html.FROM_HTML_MODE_COMPACT));
        } else {
            txtDscp.setText(Html.fromHtml(s));
        }


        mBottomSheetDialog.show();


    }


}