package com.cscodetech.lunchbox.ui;

import static com.cscodetech.lunchbox.utility.SessionManager.currency;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.adepter.SubDayAdp;
import com.cscodetech.lunchbox.model.OrderItemsItem;
import com.cscodetech.lunchbox.model.OrderSubcribeInfo;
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

public class OrderSubActivity extends BaseActivity implements GetResult.MyListener, SubDayAdp.RecyclerTouchListener {


    @BindView(R.id.img_back)
    public ImageView imgBack;
    @BindView(R.id.txt_orderid)
    public TextView txtOrderid;
    @BindView(R.id.txt_rtitle)
    public TextView txtRtitle;
    @BindView(R.id.txt_rlocation)
    public TextView txtRlocation;
    @BindView(R.id.txt_customer)
    public TextView txtCustomer;
    @BindView(R.id.txt_caddress)
    public TextView txtCaddress;
    @BindView(R.id.txt_deliveryboy)
    public TextView txtDeliveryboy;
    @BindView(R.id.txt_completdate)
    public TextView txtCompletdate;
    @BindView(R.id.lvl_completdate)
    public LinearLayout lvlCompletdate;
    @BindView(R.id.img_select)
    public ImageView imgSelect;
    @BindView(R.id.txt_title)
    public TextView txtTitle;
    @BindView(R.id.txt_dsct)
    public TextView txtDsct;
    @BindView(R.id.txt_more)
    public TextView txtMore;
    @BindView(R.id.txt_prize)
    public TextView txtPrize;
    @BindView(R.id.lvl_itemclick)
    public LinearLayout lvlItemclick;
    @BindView(R.id.txt_pmethod)
    public TextView txtPmethod;
    @BindView(R.id.recycler_days)
    public RecyclerView recyclerDays;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    String oId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suborder);
        ButterKnife.bind(this);
        sessionManager = new SessionManager(this);
        custPrograssbar = new CustPrograssbar();
        oId = getIntent().getStringExtra("oid");
        GridLayoutManager mLayoutManager = new GridLayoutManager(this, 3);
        mLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerDays.setLayoutManager(mLayoutManager);
        getOrdersHistry();
    }

    private void getOrdersHistry() {
        custPrograssbar.prograssCreate(OrderSubActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("orderid", oId);
        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getSubOrderDetalis(bodyRequest);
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
                OrderSubcribeInfo orderDetail = gson.fromJson(result.toString(), OrderSubcribeInfo.class);
                if (orderDetail.getResult().equalsIgnoreCase("true")) {
                    txtOrderid.setText(getResources().getString(R.string.orders) + orderDetail.getSubscribeOrderInfo().getOrderId());
                    txtRtitle.setText("" + orderDetail.getSubscribeOrderInfo().getRestName());
                    txtRlocation.setText("" + orderDetail.getSubscribeOrderInfo().getRestAddress());
                    txtCustomer.setText("" + orderDetail.getSubscribeOrderInfo().getAddressType());
                    txtCaddress.setText("" + orderDetail.getSubscribeOrderInfo().getCustAddress());

                    txtTitle.setText("" + orderDetail.getSubscribeOrderInfo().getPackTitle());
                    txtPmethod.setText("" + orderDetail.getSubscribeOrderInfo().getPMethodName());
                    txtPrize.setText(sessionManager.getStringData(currency) + orderDetail.getSubscribeOrderInfo().getOrderTotal());

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        txtDsct.setText(Html.fromHtml(orderDetail.getSubscribeOrderInfo().getPackDescription(), Html.FROM_HTML_MODE_COMPACT));
                    } else {
                        txtDsct.setText(Html.fromHtml(orderDetail.getSubscribeOrderInfo().getPackDescription()));
                    }

                    Glide.with(this).load(APIClient.baseUrl + "/" + orderDetail.getSubscribeOrderInfo().getPackImg()).thumbnail(Glide.with(this).load(R.drawable.animationbg)).centerCrop().into(imgSelect);

                    txtMore.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            detailPlan(OrderSubActivity.this, orderDetail.getSubscribeOrderInfo().getPackDescription());
                        }
                    });
                    SubDayAdp subDayAdp = new SubDayAdp(this,orderDetail.getSubscribeOrderInfo().getOrderItems());
                    recyclerDays.setAdapter(subDayAdp);
                }
            }
        } catch (Exception e) {
            Log.e("Error", "-->" + e.toString());
        }

    }


    @OnClick({R.id.img_back})
    public void onClick(View view) {

        if (view.getId() == R.id.img_back) {
            finish();
        }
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

    @Override
    public void onDayItem(OrderItemsItem item, int position) {

    }
}