package com.cscodetech.lunchbox.ui;

import static com.cscodetech.lunchbox.utility.SessionManager.login;
import static com.cscodetech.lunchbox.utility.Utility.changeAddress;
import static com.cscodetech.lunchbox.utility.Utility.sentences;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.fragment.HomeFragment;
import com.cscodetech.lunchbox.model.Address;
import com.cscodetech.lunchbox.model.MenuitemDataItem;
import com.cscodetech.lunchbox.model.MyAddress;
import com.cscodetech.lunchbox.model.User;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.AnimationListener;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.HTextView;
import com.cscodetech.lunchbox.utility.MyHelper;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.cscodetech.lunchbox.utility.TyperTextView;
import com.cscodetech.lunchbox.utility.Utility;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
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

public class HomeActivity extends BaseActivity implements GetResult.MyListener {

    @BindView(R.id.lvl_changestore)
    public LinearLayout lvlChangestore;
    @BindView(R.id.img_account)
    public ImageView imgAccount;
    @BindView(R.id.lvl_actionsearch)
    public LinearLayout lvlActionsearch;
    @BindView(R.id.bottom_navigation)
    BottomNavigationView bottomNavigation;
    @BindView(R.id.container)
    FrameLayout container;
    @BindView(R.id.txt_location)
    TextView txtLocation;
    @BindView(R.id.txt_type)
    TextView txtType;

    @BindView(R.id.lvl_viewcart)
    public LinearLayout lvlViewcart;

    @BindView(R.id.txt_item)
    TextView txtItem;
    @BindView(R.id.txt_total)
    TextView txtTotal;

    @BindView(R.id.txttypeview)
    TyperTextView txttypeview;

    SessionManager sessionManager;
    MyAddress myAddress;
    MyHelper myHelper;
    CustPrograssbar custPrograssbar;
    User user;


    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        myHelper = new MyHelper(this);
        ButterKnife.bind(this);
        requestPermissions(new String[]{Manifest.permission.CALL_PHONE, Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION}, 101);
        bottomNavigation.setOnNavigationItemSelectedListener(navigationItemSelectedListener);
        sessionManager = new SessionManager(this);
        user = sessionManager.getUserDetails();
        custPrograssbar = new CustPrograssbar();


        txttypeview.setAnimationListener(new SimpleAnimationListener());
        if (txttypeview instanceof HTextView) {
            if (index + 1 >= sentences.length) {
                index = 0;
            }
            ((HTextView) txttypeview).animateText(sentences[index++]);
        }


        if (!Utility.hasGPSDevice(this)) {
            if (sessionManager.getBooleanData(login)) {
                getAddress();

            } else {
                selectLocation(this, new ArrayList<>());
            }

        }
        myAddress = sessionManager.getAddress();
        try {
            if (myAddress.getType() != null) {
                txtType.setVisibility(View.VISIBLE);

                txtType.setText("" + myAddress.getType());
            } else {
                txtType.setText(R.string.deliveryto);
            }
            txtLocation.setText("" + myAddress.getAddress());
        } catch (Exception e) {
            e.printStackTrace();
        }


        openFragment(new HomeFragment());
    }


    public void openFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }


    BottomNavigationView.OnNavigationItemSelectedListener navigationItemSelectedListener =
            new BottomNavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                    switch (item.getItemId()) {
                        case R.id.navigation_home:
                            openFragment(new HomeFragment());
                            return true;
                        case R.id.navigation_sreach:
                            startActivity(new Intent(HomeActivity.this, SearchActivity.class));

                            return true;
                        case R.id.navigation_medicine:
                            if (sessionManager.getBooleanData(login)) {
                                startActivity(new Intent(HomeActivity.this, OrderSubListActivity.class));
                            } else {
                                startActivity(new Intent(HomeActivity.this, LoginActivity.class));


                            }

                            return true;

                        case R.id.navigation_notifications:
                            if (sessionManager.getBooleanData(login)) {
                                startActivity(new Intent(HomeActivity.this, NotificationActivity.class));

                            } else {
                                startActivity(new Intent(HomeActivity.this, LoginActivity.class));


                            }
                            return true;
                        case R.id.navigation_setting:
                            if (sessionManager.getBooleanData(login)) {
                                startActivity(new Intent(HomeActivity.this, AccountActivity.class));

                            } else {
                                startActivity(new Intent(HomeActivity.this, LoginActivity.class));


                            }

                            return true;
                        default:
                            break;
                    }
                    return false;
                }
            };


    BottomSheetDialog mBottomSheetDialog;

    public void selectLocation(Context context, List<MyAddress> list) {
        Activity activity = (Activity) context;
        mBottomSheetDialog = new BottomSheetDialog(activity);
        View sheetView = activity.getLayoutInflater().inflate(R.layout.cust_location_layout, null);
        Button button = sheetView.findViewById(R.id.btn_location);
        TextView txtTitle = sheetView.findViewById(R.id.txt_title);
        RecyclerView rvList = sheetView.findViewById(R.id.rv_list);

        if (!sessionManager.getBooleanData(login)) {
            LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
            rvList.setLayoutManager(layoutManager);
            rvList.setAdapter(new AdepterAddress(this, list));
        } else {
            rvList.setVisibility(View.GONE);
            txtTitle.setVisibility(View.GONE);
        }

        button.setOnClickListener(v -> {

            if (!Utility.hasGPSDevice(HomeActivity.this)) {
                Utility.enableLoc(HomeActivity.this);
                mBottomSheetDialog.cancel();
            }
        });
        mBottomSheetDialog.setContentView(sheetView);
        mBottomSheetDialog.setCancelable(false);
        mBottomSheetDialog.show();


    }

    @OnClick({R.id.lvl_changestore, R.id.img_account, R.id.lvl_actionsearch, R.id.txt_viewcart})
    public void onBindClick(View view) {
        int id = view.getId();
        if (id == R.id.lvl_changestore) {
            startActivity(new Intent(this, DeliveryLocationActivity.class));
        } else if (id == R.id.img_account) {
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, AccountActivity.class));

            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));


            }
        } else if (id == R.id.lvl_actionsearch) {
            startActivity(new Intent(this, SearchActivity.class));
        } else if (id == R.id.txt_viewcart) {
            startActivity(new Intent(this, CartActivity.class));
        } else {
            throw new IllegalStateException("Unexpected value: " + view.getId());
        }
    }


    public class AdepterAddress extends RecyclerView.Adapter<AdepterAddress.BannerHolder> {
        private Context context;
        private List<MyAddress> listItems;

        public AdepterAddress(Context context, List<MyAddress> mBanner) {
            this.context = context;
            this.listItems = mBanner;
        }

        @NonNull
        @Override
        public AdepterAddress.BannerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.addresss_item1, parent, false);
            return new AdepterAddress.BannerHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AdepterAddress.BannerHolder holder, int position) {
            holder.txtType.setText("" + listItems.get(position).getType());
            holder.txtFulladdress.setText("" + listItems.get(position).getAddress());
            Glide.with(context).load(APIClient.baseUrl + "/" + listItems.get(position).getAddressImage()).into(holder.imgBanner);
            holder.lvlHome.setOnClickListener(v -> {
                MyAddress myAddress = listItems.get(position);
                sessionManager.setAddress(myAddress);
                if (mBottomSheetDialog != null)
                    mBottomSheetDialog.cancel();


            });

        }

        @Override
        public int getItemCount() {
            return listItems.size();
        }

        public class BannerHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.img_banner)
            ImageView imgBanner;

            @BindView(R.id.txt_type)
            TextView txtType;
            @BindView(R.id.txt_fulladdress)
            TextView txtFulladdress;

            @BindView(R.id.lvl_home)
            LinearLayout lvlHome;

            public BannerHolder(@NonNull View itemView) {
                super(itemView);
                ButterKnife.bind(this, itemView);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (changeAddress && custPrograssbar != null && sessionManager != null) {
            changeAddress = false;
            myAddress = sessionManager.getAddress();
            if (myAddress.getType() != null) {
                txtType.setVisibility(View.VISIBLE);

                txtType.setText("" + myAddress.getType());
            } else {
                txtType.setVisibility(View.GONE);
            }
            txtLocation.setText("" + myAddress.getAddress());

        }
        if (sessionManager != null) {
            update();
        }
    }


    private void getAddress() {

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().addressList(bodyRequest);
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
                Address address = gson.fromJson(result.toString(), Address.class);
                if (address.getResult().equalsIgnoreCase("true")) {
                    selectLocation(HomeActivity.this, address.getAddressList());

                }
            }
        } catch (Exception e) {
            e.toString();

        }
    }

    public void update() {
        List<MenuitemDataItem> itemList;
        itemList = myHelper.getCData();
        if (itemList.size() == 0) {
            lvlViewcart.setVisibility(View.GONE);
        } else {
            lvlViewcart.setVisibility(View.VISIBLE);
            double total = 0;
            double aprice = 0;
            for (int i = 0; i < itemList.size(); i++) {
                MenuitemDataItem item = itemList.get(i);
                aprice = 0;
                if (item.getAddonPrice() != null) {
                    String[] separated = item.getAddonPrice().split(",");
                    for (String price : separated) {
                        aprice = aprice + Integer.parseInt(price);
                    }
                }
                double temptotal = aprice + item.getPrice();
                total = total + (temptotal * item.getQty());
            }

            txtTotal.setText(sessionManager.getStringData(SessionManager.currency) + total);
            txtItem.setText(itemList.size() + " Item ");
        }

    }

    int index;


    class SimpleAnimationListener implements AnimationListener {


        public SimpleAnimationListener() {
        }

        @Override
        public void onAnimationEnd(HTextView hTextView) {

            if (hTextView instanceof HTextView) {
                if (index + 1 >= sentences.length) {
                    index = 0;
                }
                ((HTextView) hTextView).animateText(sentences[index++]);
            }
        }
    }

}