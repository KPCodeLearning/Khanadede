package com.cscodetech.lunchbox.fragment;


import static com.cscodetech.lunchbox.utility.Utility.sentences;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.adepter.BannerAdapter;
import com.cscodetech.lunchbox.adepter.CategoryAdapter;
import com.cscodetech.lunchbox.adepter.KitchenAdepter;
import com.cscodetech.lunchbox.adepter.KitchenfullAdepter;
import com.cscodetech.lunchbox.model.Home;
import com.cscodetech.lunchbox.model.MyAddress;
import com.cscodetech.lunchbox.model.User;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.ui.KitchListActivity;
import com.cscodetech.lunchbox.ui.KitchenDetailsActivity;
import com.cscodetech.lunchbox.ui.MapActivity;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.cscodetech.lunchbox.utility.Utility;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;


public class HomeFragment extends Fragment implements CategoryAdapter.RecyclerTouchListener, KitchenAdepter.RecyclerTouchListener, KitchenfullAdepter.RecyclerTouchListener, GetResult.MyListener {
    LinearLayoutManager layoutManager;

    int position;
    Timer timer;
    TimerTask timerTask;

    @BindView(R.id.recycler_category)
    public RecyclerView recyclerCategory;


    @BindView(R.id.recycler_banner)
    public RecyclerView recyclerBanner;

    @BindView(R.id.recycler_nearkitchn)
    public RecyclerView recyclerNearkitchn;


    @BindView(R.id.recycler_mealnear)
    public RecyclerView recyclerMealnear;

    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    MyAddress myAddress;
    User user;


    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        ButterKnife.bind(this, view);
        sessionManager = new SessionManager(getActivity());
        custPrograssbar = new CustPrograssbar();
        user = sessionManager.getUserDetails();
        myAddress = sessionManager.getAddress();
        LinearLayoutManager mLayoutManager1 = new LinearLayoutManager(getActivity());
        mLayoutManager1.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerCategory.setLayoutManager(mLayoutManager1);
        recyclerCategory.setItemAnimator(new DefaultItemAnimator());


        layoutManager = new LinearLayoutManager(getActivity());
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerBanner.setLayoutManager(layoutManager);
        recyclerBanner.setItemAnimator(new DefaultItemAnimator());


        LinearLayoutManager layoutManager = new LinearLayoutManager(getActivity());
        layoutManager.setOrientation(LinearLayoutManager.HORIZONTAL);
        recyclerNearkitchn.setLayoutManager(layoutManager);
        recyclerNearkitchn.setItemAnimator(new DefaultItemAnimator());


        LinearLayoutManager mLayoutManager3 = new LinearLayoutManager(getActivity());
        mLayoutManager3.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerMealnear.setLayoutManager(mLayoutManager3);
        recyclerMealnear.setItemAnimator(new DefaultItemAnimator());


        recyclerBanner.addOnScrollListener(new RecyclerView.OnScrollListener() {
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


        getHome();
        runAutoScrollBanner();
        return view;
    }

    private void getHome() {
        myAddress = sessionManager.getAddress();


        if (myAddress == null || myAddress.getLatMap() == null || myAddress.getLongMap() == null) {

            if (Utility.hasGPSDevice(getActivity())) {
                startActivity(new Intent(getActivity(), MapActivity.class));
            } else {
                Utility.enableLoc(getActivity());
            }

        } else {
            custPrograssbar.prograssCreate(getActivity());
            JSONObject jsonObject = new JSONObject();
            try {

                jsonObject.put("uid", user.getId());
                jsonObject.put("lats", myAddress.getLatMap());
                jsonObject.put("longs", myAddress.getLongMap());

            } catch (Exception e) {
                e.printStackTrace();
            }
            RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
            Call<JsonObject> call = APIClient.getInterface().getHome(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
        }


    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            Gson gson = new Gson();
            Home home = gson.fromJson(result.toString(), Home.class);
            if (home.getResult().equalsIgnoreCase("true")) {

                sessionManager.setStringData(SessionManager.currency, home.getResultData().getMainData().getCurrency());

                CategoryAdapter categoryAdapter = new CategoryAdapter(getActivity(), home.getResultData().getCatlist(), this);
                recyclerCategory.setAdapter(categoryAdapter);

                BannerAdapter adapter = new BannerAdapter(getActivity(), home.getResultData().getBanner());
                recyclerBanner.setAdapter(adapter);


                KitchenAdepter kitchenAdepter = new KitchenAdepter(getActivity(), home.getResultData().getRestuarantData(), this);
                recyclerNearkitchn.setAdapter(kitchenAdepter);
                sentences = new String[home.getResultData().getRestuarantData().size()];
                for (int i = 0; i < home.getResultData().getRestuarantData().size(); i++) {
                    sentences[i] = home.getResultData().getRestuarantData().get(i).getRestTitle();
                }

                KitchenfullAdepter adapter2 = new KitchenfullAdepter(getActivity(), home.getResultData().getPopularRestuarant(), this);
                recyclerMealnear.setAdapter(adapter2);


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
                        if (position == recyclerBanner.getAdapter().getItemCount() - 1) {
                            position = 0;
                            recyclerBanner.smoothScrollBy(5, 0);
                            recyclerBanner.smoothScrollToPosition(position);
                        } else {
                            position++;
                            recyclerBanner.smoothScrollToPosition(position);
                        }
                        Log.e("Pop--->", "-> " + position);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }


                }

            };
            timer.schedule(timerTask, 4000, 4000);
        }

    }

    @Override
    public void onClickCategoryItem(String image, String cid, String title) {
        startActivity(new Intent(getActivity(), KitchListActivity.class).putExtra("cid", cid).putExtra("image", image).putExtra("title", title));

    }

    @Override
    public void onKitchensItem(String rid, int position) {
        startActivity(new Intent(getActivity(), KitchenDetailsActivity.class).putExtra("rid", rid));
    }

  

    @Override
    public void onKitchensfullItem(String rid, int position) {
        startActivity(new Intent(getActivity(), KitchenDetailsActivity.class).putExtra("rid", rid));

    }


}