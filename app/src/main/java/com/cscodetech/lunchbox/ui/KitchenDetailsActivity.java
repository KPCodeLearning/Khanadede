package com.cscodetech.lunchbox.ui;

import static com.cscodetech.lunchbox.utility.SessionManager.restid;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.adepter.FiltterAdapter;
import com.cscodetech.lunchbox.adepter.GalleryAdapter;
import com.cscodetech.lunchbox.adepter.MealAdepter;
import com.cscodetech.lunchbox.adepter.OfferAdapter;
import com.cscodetech.lunchbox.adepter.ProductMainAdapter;
import com.cscodetech.lunchbox.model.MenuitemDataItem;
import com.cscodetech.lunchbox.model.MyAddress;
import com.cscodetech.lunchbox.model.RestResponse;
import com.cscodetech.lunchbox.model.Restorent;
import com.cscodetech.lunchbox.model.User;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.MyHelper;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class KitchenDetailsActivity extends BaseActivity implements OfferAdapter.RecyclerTouchListener, MealAdepter.RecyclerTouchListener, FiltterAdapter.RecyclerTouchListener, GetResult.MyListener {

    @BindView(R.id.txt_title)
    public TextView txtTitle;
    @BindView(R.id.txt_star)
    public TextView txtStar;
    @BindView(R.id.txt_time)
    public TextView txtTime;
    @BindView(R.id.txt_closetime)
    public TextView txtClosetime;
    @BindView(R.id.txt_type)
    public TextView txtType;
    @BindView(R.id.txt_landmark)
    public TextView txtLandmark;
    @BindView(R.id.txt_subscription)
    public TextView txtSubscription;
    @BindView(R.id.toolbar)
    public Toolbar toolbar;
    @BindView(R.id.lvl_subc)
    public LinearLayout lvlSubc;

    @BindView(R.id.animationView)
    public LottieAnimationView animationView;

    @BindView(R.id.collapsing_toolbar)
    public CollapsingToolbarLayout collapsingToolbar;
    @BindView(R.id.appbar)
    public AppBarLayout appbar;
    @BindView(R.id.main_content)
    public CoordinatorLayout mainContent;
    LinearLayoutManager layoutManager;

    int position;
    Timer timer;
    TimerTask timerTask;

    @BindView(R.id.recycler_offer)
    public RecyclerView recyclerOffer;

    @BindView(R.id.recycler_filter)
    public RecyclerView recyclerFilter;
    @BindView(R.id.recycler_deslist)
    public RecyclerView recyclerDeslist;
    @BindView(R.id.recycler_gallery)
    public RecyclerView recyclerGallery;

    @BindView(R.id.profile_id)
    public ImageView profileId;

    @BindView(R.id.lvl_viewcart)
    public LinearLayout lvlViewcart;
    @BindView(R.id.lvl_offer)
    public LinearLayout lvlOffer;

    @BindView(R.id.txt_item)
    TextView txtItem;
    @BindView(R.id.txt_total)
    TextView txtTotal;
    @BindView(R.id.img_favrit)
    ImageView imgFavrit;


    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    MyAddress myAddress;
    User user;
    String rID;
    Restorent restorent;
    public static KitchenDetailsActivity activity;
    MyHelper myHelper;

    public static KitchenDetailsActivity getInstance() {
        return activity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kitchen_details);
        ButterKnife.bind(this);
        activity = this;
        myHelper = new MyHelper(this);
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(this);
        myAddress = sessionManager.getAddress();
        user = sessionManager.getUserDetails();
        rID = getIntent().getExtras().getString("rid");
        sessionManager.setStringData(restid, rID);

        layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerOffer.setLayoutManager(layoutManager);
        recyclerOffer.setItemAnimator(new DefaultItemAnimator());

        LinearLayoutManager layoutManager1 = new LinearLayoutManager(this);
        layoutManager1.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerFilter.setLayoutManager(layoutManager1);
        recyclerFilter.setItemAnimator(new DefaultItemAnimator());


        LinearLayoutManager layoutManager2 = new LinearLayoutManager(this);
        layoutManager2.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerGallery.setLayoutManager(layoutManager2);
        recyclerGallery.setItemAnimator(new DefaultItemAnimator());

        LinearLayoutManager mLayoutManager2 = new LinearLayoutManager(this);
        mLayoutManager2.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerDeslist.setLayoutManager(mLayoutManager2);
        recyclerDeslist.setItemAnimator(new DefaultItemAnimator());

        Bitmap mbitmap = ((BitmapDrawable) getResources().getDrawable(R.drawable.image16)).getBitmap();
        profileId.setImageBitmap(mbitmap);


        recyclerOffer.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(@NonNull RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);

                if (newState == 1) {
                    stopAutoScrollBanner();
                } else if (newState == 0) {
                    position = layoutManager.findFirstCompletelyVisibleItemPosition();
                    runAutoScrollBanner();
                }

            }
        });
        runAutoScrollBanner();
        getRestorent(rID, "0");
    }

    boolean isclick = false;

    @Override
    public void onClickFilterItem(String id, int position) {
        isclick = true;
        getRestorent(rID, id);
    }

    @Override
    public void onClickOfferItem(String id, int position) {


    }

    @Override
    public void onMealItem(String rid, int position) {

    }

    private void getRestorent(String rid, String cid) {
        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("rid", rid);
            jsonObject.put("cid", cid);
            jsonObject.put("fid", "0");
            jsonObject.put("lats", myAddress.getLatMap());
            jsonObject.put("longs", myAddress.getLongMap());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getRestorent(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    private void getRestorentFevrit(String rid) {

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("rid", rid);

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getRestorentFavrit(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");

    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Handler handler = new Handler();
                handler.postDelayed(() -> custPrograssbar.closePrograssBar(), 1000);
                Gson gson = new Gson();
                restorent = gson.fromJson(result.toString(), Restorent.class);
                if (restorent.getResult().equalsIgnoreCase("true")) {
                    Glide.with(this).load(APIClient.baseUrl + "/" + restorent.getResultData().getRestuarantData().get(0).getRestCoverImg()).thumbnail(Glide.with(this).load(R.drawable.animationbg)).into(profileId);
                    txtTitle.setText("" + restorent.getResultData().getRestuarantData().get(0).getRestTitle());
                    txtStar.setText("" + restorent.getResultData().getRestuarantData().get(0).getRestRating());
                    txtTime.setText("" + restorent.getResultData().getRestuarantData().get(0).getRestDeliverytime() + " min");
                    txtClosetime.setText("" + restorent.getResultData().getRestuarantData().get(0).getRestDistance());
                    txtLandmark.setText("" + restorent.getResultData().getRestuarantData().get(0).getRestLandmark());
                    txtType.setText("" + restorent.getResultData().getRestuarantData().get(0).getRestSdesc());
                    if (restorent.getResultData().getRestuarantData().get(0).getIsfavourite() == 1) {
                        imgFavrit.setImageResource(R.drawable.ic_fav_filled);
                    } else {
                        imgFavrit.setImageResource(R.drawable.ic_fav);

                    }
                    if (restorent.getResultData().getRestuarantData().get(0).getRestSubscribe() == 1) {
                        lvlSubc.setVisibility(View.VISIBLE);
                    } else {
                        lvlSubc.setVisibility(View.GONE);

                    }
                    if (restorent.getResultData().getRestuarantData().get(0).getRestIsopen() == 1) {
                        animationView.setVisibility(View.GONE);
                    } else {
                        animationView.setVisibility(View.VISIBLE);

                    }
                    GalleryAdapter galleryAdapter = new GalleryAdapter(this, restorent.getResultData().getGalleryData());
                    recyclerGallery.setAdapter(galleryAdapter);
                    if(restorent.getResultData().getCoupon().size()!=0){
                        OfferAdapter offerAdapter = new OfferAdapter(this, restorent.getResultData().getCoupon());
                        recyclerOffer.setAdapter(offerAdapter);
                    }else {
                        lvlOffer.setVisibility(View.GONE);
                    }

                    if (!isclick) {
                        FiltterAdapter filterAdapter = new FiltterAdapter( restorent.getResultData().getCatData(), this);
                        recyclerFilter.setAdapter(filterAdapter);
                    }


                    ProductMainAdapter mainAdapter = new ProductMainAdapter(this, restorent.getResultData().getProductData(), restorent.getResultData().getRestuarantData().get(0).getRestIsopen());
                    recyclerDeslist.setAdapter(mainAdapter);
                    update();
                }
            } else if (callNo.equalsIgnoreCase("2")) {

                Gson gson = new Gson();
                RestResponse restResponse = gson.fromJson(result.toString(), RestResponse.class);

                if (restResponse.getResult().equalsIgnoreCase("true")) {
                    if (restorent.getResultData().getRestuarantData().get(0).getIsfavourite() == 1) {
                        restorent.getResultData().getRestuarantData().get(0).setIsfavourite(0);
                    } else {
                        restorent.getResultData().getRestuarantData().get(0).setIsfavourite(1);
                    }
                }
                if (restorent.getResultData().getRestuarantData().get(0).getIsfavourite() == 0) {
                    imgFavrit.setImageResource(R.drawable.ic_fav);
                } else {
                    imgFavrit.setImageResource(R.drawable.ic_fav_filled);

                }
            }
        } catch (Exception e) {
e.printStackTrace();
        }

    }


    private void stopAutoScrollBanner() {
        if (timer != null && timerTask != null) {
            timerTask.cancel();
            timer.cancel();
            timer = null;
            timerTask = null;
            position = layoutManager.findFirstCompletelyVisibleItemPosition();
        }
    }

    private void runAutoScrollBanner() {
        if (timer == null && timerTask == null) {
            timer = new Timer();
            timerTask = new TimerTask() {
                @Override
                public void run() {
                    try {
                        if (position == recyclerOffer.getAdapter().getItemCount() - 1) {
                            position = 0;
                            recyclerOffer.smoothScrollBy(5, 0);
                            recyclerOffer.smoothScrollToPosition(position);
                        } else {
                            position++;
                            recyclerOffer.smoothScrollToPosition(position);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }


                }

            };
            timer.schedule(timerTask, 4000, 4000);
        }

    }


    @OnClick({R.id.txt_subscription, R.id.txt_viewcart, R.id.toolbar, R.id.img_favrit, R.id.img_search})
    public void onBindClick(View view) {
        switch (view.getId()) {
            case R.id.txt_subscription:
                startActivity(new Intent(this, SubscriptionPlanActivity.class).putExtra("mayclass", restorent.getResultData().getRestuarantData().get(0)));
                break;

            case R.id.txt_viewcart:
                startActivity(new Intent(this, CartActivity.class));
                break;
            case R.id.toolbar:
                finish();
                break;
            case R.id.img_favrit:
                getRestorentFevrit(rID);
                break;
            case R.id.img_search:
                startActivity(new Intent(this, SearchActivity.class));

                break;
            default:
                throw new IllegalStateException("Unexpected value: " + view.getId());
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
            txtItem.setText(itemList.size() + " "+getResources().getString(R.string.item)+" ");
        }

    }


}