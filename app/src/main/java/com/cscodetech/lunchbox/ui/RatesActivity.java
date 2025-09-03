package com.cscodetech.lunchbox.ui;


import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.OrderItem;
import com.cscodetech.lunchbox.model.Rate;
import com.cscodetech.lunchbox.model.RestResponse;
import com.cscodetech.lunchbox.model.User;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class RatesActivity extends BaseActivity implements GetResult.MyListener {

    @BindView(R.id.img_back)
    ImageView imgBack;
    @BindView(R.id.txt_time)
    TextView txtTime;
    @BindView(R.id.txt_storename)
    TextView txtStorename;
    @BindView(R.id.txt_ridername)
    TextView txtRidername;
    @BindView(R.id.txt_countinu)
    TextView txtCountinu;
    @BindView(R.id.txt_submit)
    TextView txtSubmit;
    @BindView(R.id.recy_rats)
    RecyclerView recyRats;
    @BindView(R.id.lvl_itmelist)
    LinearLayout lvlItmelist;
    @BindView(R.id.img_top2)
    ImageView imgTop2;
    @BindView(R.id.img_top)
    ImageView imgTop;
    @BindView(R.id.txt_ratetitle)
    TextView txtRatetitle;
    @BindView(R.id.txt_ratetitile2)
    TextView txtRatetitile2;
    List<Modeldata> restList = new ArrayList<>();

    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    String oid;
    User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rates);
        ButterKnife.bind(this);
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(RatesActivity.this);
        user = sessionManager.getUserDetails();
        oid = getIntent().getStringExtra("oid");
        LinearLayoutManager mLayoutManager1 = new LinearLayoutManager(this);
        mLayoutManager1.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyRats.setLayoutManager(mLayoutManager1);

        String[] separated = "VERY BAD,BAD,AVERAGE,GOOD,LOVED IT".split(",");
        Integer[] ints = {R.drawable.ic_emo_star_one,
                R.drawable.ic_emo_star_two
                , R.drawable.ic_emo_star_three
                , R.drawable.ic_emo_star_four
                , R.drawable.ic_emo_star_five};
        for (int i = 0; i < 5; i++) {
            Modeldata modeldata = new Modeldata();
            modeldata.setIsselect(false);
            int rt = i + 1;
            modeldata.setRates("" + rt);
            modeldata.setTitle(separated[i]);
            modeldata.setDrawable(ints[i]);
            restList.add(modeldata);
        }
        recyRats.setAdapter(new RatesAdp( restList));
        txtRatetitle.setText("How was the Kitchen ");
        txtRatetitile2.setText("Your rating and reviews go a long way in helping people decide where to eat");
        getRestorentWithorder();
    }

    private void getRestorentWithorder() {

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("orderid", oid);

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getRestorentRest(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }


    private void setNotiList(LinearLayout lnrView, List<OrderItem> list) {
        lnrView.removeAllViews();


        for (int i = 0; i < list.size(); i++) {
            LayoutInflater inflater = LayoutInflater.from(RatesActivity.this);

            View view = inflater.inflate(R.layout.item_orderitem, null);

            TextView txtTitel = view.findViewById(R.id.txt_title);
            TextView txtPrice = view.findViewById(R.id.txt_price);

            txtTitel.setText("" + list.get(i).getItemName());
            txtPrice.setText("" + sessionManager.getStringData(SessionManager.currency) + list.get(i).getItemTotal());


            switch (list.get(i).getIsVeg()) {
                case "0":
                    txtTitel.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_nonveg, 0, 0, 0);
                    break;
                case "1":
                    txtTitel.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_veg, 0, 0, 0);
                    break;
                case "2":
                    txtTitel.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_veg, 0, 0, 0);
                    break;
                default:
                    throw new IllegalStateException("Unexpected value: " + list.get(i).getIsVeg());
            }

            lnrView.addView(view);

        }

    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Rate rate = gson.fromJson(result.toString(), Rate.class);
                if (rate.getResult().equalsIgnoreCase("true")) {
                    setNotiList(lvlItmelist, rate.getRatedata().getOrderItems());
                    txtTime.setText("" + rate.getRatedata().getOrderCompleteDate());
                    txtStorename.setText("" + rate.getRatedata().getRestName());
                    txtRidername.setText("" + rate.getRatedata().getRiderName());

                    Glide.with(this).load(APIClient.baseUrl + "/" + rate.getRatedata().getRestImage()).thumbnail(Glide.with(this).load(R.drawable.animationbg)).into(imgTop);
                    Glide.with(this).load(APIClient.baseUrl + "/" + rate.getRatedata().getRiderImage()).thumbnail(Glide.with(this).load(R.drawable.animationbg)).into(imgTop2);


                }

            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                RestResponse restResponse = gson.fromJson(result.toString(), RestResponse.class);
                if (restResponse.getResult().equalsIgnoreCase("true")) {
                    Toast.makeText(RatesActivity.this,"Thank you for your review.",Toast.LENGTH_LONG).show();
                    finish();
                }

            }
        } catch (Exception e) {
            e.toString();

        }
    }

    public class Modeldata {
        String title;
        boolean isselect;
        String rates;
        int drawable;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public boolean isIsselect() {
            return isselect;
        }

        public void setIsselect(boolean isselect) {
            this.isselect = isselect;
        }

        public String getRates() {
            return rates;
        }

        public void setRates(String rates) {
            this.rates = rates;
        }

        public int getDrawable() {
            return drawable;
        }

        public void setDrawable(int drawable) {
            this.drawable = drawable;
        }
    }

    int pposition = 0;

    public class RatesAdp extends RecyclerView.Adapter<RatesAdp.MyViewHolder> {

        List<Modeldata> list;

        public class MyViewHolder extends RecyclerView.ViewHolder {
            public TextView title;
            public ImageView imgIcon;
            public LinearLayout lvlBg;

            public MyViewHolder(View view) {
                super(view);
                title = view.findViewById(R.id.txt_title);
                lvlBg = view.findViewById(R.id.lvl_bg);
                imgIcon = view.findViewById(R.id.img_icon);
            }
        }

        public RatesAdp( List<Modeldata> list) {

            this.list = list;


        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_rates, parent, false);
            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, @SuppressLint("RecyclerView") int position) {

            Modeldata item = list.get(position);
            holder.title.setText("" + item.getTitle());
            holder.imgIcon.setImageResource(item.getDrawable());
            if (item.isIsselect()) {
                holder.lvlBg.setBackground(getDrawable(R.drawable.r_circle));
                holder.title.setVisibility(View.VISIBLE);
            } else {
                holder.title.setVisibility(View.GONE);

                holder.lvlBg.setBackground(getDrawable(R.drawable.r_circle1));

            }
            holder.lvlBg.setOnClickListener(v -> {
                if (txtStorename.getVisibility() == View.VISIBLE) {
                    txtCountinu.setVisibility(View.VISIBLE);

                } else {
                    txtSubmit.setVisibility(View.VISIBLE);
                }
                if (!item.isIsselect()) {

                    Modeldata tips = list.get(pposition);
                    tips.setIsselect(false);
                    list.set(pposition, tips);
                    pposition = position;
                    item.setIsselect(true);
                    list.set(position, item);
                    notifyDataSetChanged();
                }


            });
        }

        @Override
        public int getItemCount() {
            return list.size();

        }
    }


    Modeldata restorent;

    @OnClick({R.id.txt_submit, R.id.txt_countinu, R.id.img_back})
    public void onClick(View view) {

        switch (view.getId()) {
            case R.id.txt_submit:




                break;
            case R.id.img_back:
                finish();
                break;
            case R.id.txt_countinu:

                restorent = restList.get(pposition);
                custPrograssbar.prograssCreate(this);
                JSONObject jsonObject = new JSONObject();
                try {
                    jsonObject.put("uid", user.getId());
                    jsonObject.put("orderid", oid);
                    jsonObject.put("rest_rate", restorent.getRates());
                    jsonObject.put("rest_text", restorent.getTitle());


                } catch (Exception e) {
                    e.printStackTrace();
                }
                RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
                Call<JsonObject> call = APIClient.getInterface().getSendRates(bodyRequest);
                GetResult getResult = new GetResult();
                getResult.setMyListener(this);
                getResult.callForLogin(call, "2");

                break;

            default:
                throw new IllegalStateException("Unexpected value: " + view.getId());
        }
    }
}