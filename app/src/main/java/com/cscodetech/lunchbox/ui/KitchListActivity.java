package com.cscodetech.lunchbox.ui;

import static com.cscodetech.lunchbox.retrofit.APIClient.baseUrl;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.adepter.KitchenfullAdepter;
import com.cscodetech.lunchbox.model.MyAddress;
import com.cscodetech.lunchbox.model.RetorentList;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class KitchListActivity extends BaseActivity implements KitchenfullAdepter.RecyclerTouchListener, GetResult.MyListener {

    @BindView(R.id.kitch_recyclview)
    public RecyclerView kitchRecyclview;

    @BindView(R.id.appbar)
    public AppBarLayout appbar;
    @BindView(R.id.profile_id)
    public AppCompatImageView profileId;
    @BindView(R.id.toolbar)
    public Toolbar toolbar;
    @BindView(R.id.collapsing_toolbar)
    public CollapsingToolbarLayout collapsingToolbar;
    @BindView(R.id.main_content)
    public CoordinatorLayout mainContent;
    @BindView(R.id.lvl_notfound)
    public LinearLayout lvlNotfound;
    KitchenfullAdepter adapter2;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    MyAddress myAddress;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kitch_list);
        ButterKnife.bind(this);


        custPrograssbar=new CustPrograssbar();
        sessionManager=new SessionManager(this);
        myAddress=sessionManager.getAddress();
        LinearLayoutManager mLayoutManager3 = new LinearLayoutManager(this);
        mLayoutManager3.setReverseLayout(false);
        mLayoutManager3.setOrientation(LinearLayoutManager.VERTICAL);
        kitchRecyclview.setLayoutManager(mLayoutManager3);
        kitchRecyclview.setItemAnimator(new DefaultItemAnimator());

        kitchRecyclview.smoothScrollToPosition(0);
        kitchRecyclview.setOnTouchListener(handleTouch);
        Glide.with(this).load(baseUrl+getIntent().getStringExtra("image")).into(profileId);

        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // back button pressed
                finish();
            }
        });
        toolbar.setTitle(""+getIntent().getStringExtra("title"));
        getRetorantList();
    }
    private void getRetorantList() {

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("cid", getIntent().getExtras().get("cid"));
            jsonObject.put("lats", myAddress.getLatMap());
            jsonObject.put("longs", myAddress.getLongMap());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getCarData(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    View.OnTouchListener mOnItemTouchListener = new View.OnTouchListener() {
        @Override
        public boolean onTouch(View view, MotionEvent motionEvent) {
            Log.e("TAG", motionEvent.getAction() + "");
            int action = motionEvent.getAction();
            if (action == MotionEvent.ACTION_UP) {
                Log.e("TAG", "ACTION_UP: UUUUUUUUUU");
            } else if (action == MotionEvent.ACTION_DOWN) {
                Log.e("TAG", "ACTION_DOWN: DDDDDDDDDDDD");
                appbar.setVisibility(View.VISIBLE);
            }
            return false;
        }
    };

    private View.OnTouchListener handleTouch = new View.OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {

            int x = (int) event.getX();
            int y = (int) event.getY();
            adapter2.getItemCount();

            int action = event.getAction();
            if (action == MotionEvent.ACTION_DOWN) {
                Log.i("TAG", "touched down");
                appbar.setVisibility(View.VISIBLE);
            } else if (action == MotionEvent.ACTION_MOVE) {
                Log.i("TAG", "moving: (" + x + ", " + y + ")");
                appbar.setVisibility(View.GONE);
            } else if (action == MotionEvent.ACTION_UP) {
                Log.i("TAG", "touched up");
                appbar.setVisibility(View.GONE);
            }

            return true;
        }
    };


    @Override
    public void onKitchensfullItem(String rid, int position) {
        startActivity(new Intent(this, KitchenDetailsActivity.class).putExtra("rid",rid));

    }

    @Override
    public void onBackPressed() {
        finish();
    }


    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            Gson gson = new Gson();
            RetorentList home = gson.fromJson(result.toString(), RetorentList.class);
            if (home.getResult().equalsIgnoreCase("true")) {
                if (home.getRestuarantData().size() != 0) {
                    lvlNotfound.setVisibility(View.GONE);
                    adapter2 = new KitchenfullAdepter(this, home.getRestuarantData(), this);
                    kitchRecyclview.setAdapter(adapter2);

                } else {
                    lvlNotfound.setVisibility(View.VISIBLE);
                    kitchRecyclview.setVisibility(View.GONE);

                }
            }
        }catch (Exception e){
e.printStackTrace();
        }
    }
}