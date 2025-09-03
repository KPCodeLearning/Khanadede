package com.cscodetech.lunchbox.ui;

import static com.cscodetech.lunchbox.utility.SessionManager.currency;
import static com.cscodetech.lunchbox.utility.SessionManager.login;
import static com.cscodetech.lunchbox.utility.Utility.datelimit;
import static com.cscodetech.lunchbox.utility.Utility.newAddress;
import static com.cscodetech.lunchbox.utility.Utility.paymentId;
import static com.cscodetech.lunchbox.utility.Utility.paymentsucsses;
import static com.cscodetech.lunchbox.utility.Utility.tragectionID;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.adepter.DayselectMainAdapter;
import com.cscodetech.lunchbox.datapiker.CalendarPickerView;
import com.cscodetech.lunchbox.model.Address;
import com.cscodetech.lunchbox.model.Cart;
import com.cscodetech.lunchbox.model.DayListItem;
import com.cscodetech.lunchbox.model.MyAddress;
import com.cscodetech.lunchbox.model.PackagelistItem;
import com.cscodetech.lunchbox.model.PaymentItem;
import com.cscodetech.lunchbox.model.RestResponse;
import com.cscodetech.lunchbox.model.RestuarantDataItem;
import com.cscodetech.lunchbox.model.Subscribe;
import com.cscodetech.lunchbox.model.SubscribecatlistItem;
import com.cscodetech.lunchbox.model.User;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.TimeZone;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;


public class SubcriptionActivity extends BaseActivity implements DayselectMainAdapter.RecyclerTouchListener, GetResult.MyListener {

    @BindView(R.id.img_back)
    public ImageView imgBack;
    @BindView(R.id.img_rest)
    public ImageView imgRest;
    @BindView(R.id.txt_title)
    public TextView txtTitle;
    @BindView(R.id.txt_rating)
    public TextView txtRating;
    @BindView(R.id.txt_location)
    public TextView txtLocation;
    @BindView(R.id.txt_sdate)
    public TextView txtSdate;
    @BindView(R.id.crd_sdate)
    public LinearLayout crdSdate;
    @BindView(R.id.txt_edate)
    public TextView txtEdate;
    @BindView(R.id.crd_edate)
    public LinearLayout crdEdate;
    @BindView(R.id.txt_planprize)
    public TextView txtPlanprize;
    @BindView(R.id.lvl_address)
    public LinearLayout lvlAddress;
    @BindView(R.id.lvl_not_addaadres)
    public LinearLayout lvlNotAddaadres;
    @BindView(R.id.lvl_notlogin)
    public LinearLayout lvlNotlogin;
    @BindView(R.id.txt_type)
    TextView txtType;
    @BindView(R.id.txt_address)
    TextView txtAddress;
    @BindView(R.id.txt_subnow)
    TextView txtSubnow;
    @BindView(R.id.txt_subdatetitel)
    TextView txtSubdatetitel;
    @BindView(R.id.recycler_category)
    public RecyclerView recyclerCategory;
    List<SubscribecatlistItem> daysTitles = new ArrayList<>();
    DayselectMainAdapter adapter;
    RestuarantDataItem item;
    PackagelistItem packagelistItem;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    User user;
    MyAddress myAddress;
    Cart cart;
    List<PaymentItem> paymentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subcription);
        ButterKnife.bind(this);
        sessionManager = new SessionManager(this);
        custPrograssbar = new CustPrograssbar();
        user = sessionManager.getUserDetails();
        myAddress = sessionManager.getAddress();

        item = getIntent().getParcelableExtra("myclass");
        packagelistItem = getIntent().getParcelableExtra("subclass");
        datelimit = Integer.parseInt(packagelistItem.getDayLimit());
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(LinearLayoutManager.VERTICAL);
        recyclerCategory.setLayoutManager(layoutManager);
        recyclerCategory.setItemAnimator(new DefaultItemAnimator());
        txtTitle.setText("" + item.getRestTitle());
        txtLocation.setText("" + item.getRestLandmark());
        txtRating.setText("" + item.getRestRating());
        txtPlanprize.setText(sessionManager.getStringData(SessionManager.currency) + packagelistItem.getPrice());

        Glide.with(this).load(APIClient.baseUrl + "/" + item.getRestImg()).thumbnail(Glide.with(this).load(R.drawable.animationbg)).centerCrop().into(imgRest);

        getCategoryList();


    }

    private void getCategoryList() {

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("rid", item.getRestId());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getMcatArr(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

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
        getResult.callForLogin(call, "3");
    }

    private void getcheckAddress(String rid) {
        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("rid", rid);
            jsonObject.put("lats", myAddress.getLatMap());
            jsonObject.put("longs", myAddress.getLongMap());
        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getcartData(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");

    }

    private void getSendSubcription() {
        JSONArray jsonArray = new JSONArray(dateList);

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("p_method_id", paymentId);
            jsonObject.put("full_address", myAddress.getHno() + " " + myAddress.getLandmark() + " " + myAddress.getAddress());
            jsonObject.put("rest_id", item.getRestId());
            jsonObject.put("uid", user.getId());
            jsonObject.put("transaction_id", tragectionID);
            jsonObject.put("start_date", txtSdate.getText().toString());
            jsonObject.put("end_date", txtEdate.getText().toString());
            jsonObject.put("total_days", datelimit);
            jsonObject.put("price", packagelistItem.getPrice());
            jsonObject.put("pid", packagelistItem.getId());
            jsonObject.put("lats", myAddress.getLatMap());
            jsonObject.put("longs", myAddress.getLongMap());
            jsonObject.put("atype", myAddress.getType());
            jsonObject.put("ItemData", jsonArray);
            jsonObject.put("dzone", cart.getRestuarantData().get(0).getRestDzoneId());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().sendSubscribe(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "4");

    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Subscribe subscribe = gson.fromJson(result.toString(), Subscribe.class);
                if (subscribe.getResult().equalsIgnoreCase("true")) {
                    daysTitles = subscribe.getSubscribecatlist();
                }
                if (myAddress.getType() != null) {
                    txtType.setText("" + myAddress.getType());
                    txtAddress.setText("" + myAddress.getHno() + "," + myAddress.getLandmark() + "," + myAddress.getAddress());
                    getcheckAddress(item.getRestId());
                } else {
                    if (sessionManager.getBooleanData(login)) {
                        getAddress();
                    } else {
                        lvlAddress.setVisibility(View.GONE);
                        lvlNotlogin.setVisibility(View.VISIBLE);

                    }
                }
            } else if (callNo.equalsIgnoreCase("3")) {
                Gson gson = new Gson();
                Address address = gson.fromJson(result.toString(), Address.class);
                if (address.getResult().equalsIgnoreCase("true")) {
                    lvlNotAddaadres.setVisibility(View.GONE);
                    lvlAddress.setVisibility(View.VISIBLE);

                    selectLocation(this, address.getAddressList());
                } else {
                    lvlAddress.setVisibility(View.GONE);
                    lvlNotAddaadres.setVisibility(View.VISIBLE);
                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                cart = gson.fromJson(result.toString(), Cart.class);
                if (cart.getResult().equalsIgnoreCase("true")) {

                    paymentList = new ArrayList<>();
                    for (int i = 0; i < cart.getPaymentItems().size(); i++) {
                        if (cart.getPaymentItems().get(i).getpShow().equalsIgnoreCase("1")) {
                            paymentList.add(cart.getPaymentItems().get(i));
                        }
                    }

                    if (cart.getRestuarantData().get(0).getRestIsopen() == 0) {
                        txtSubnow.setVisibility(View.GONE);
                    }
                }
            } else if (callNo.equalsIgnoreCase("4")) {
                Gson gson = new Gson();
                RestResponse restResponse = gson.fromJson(result.toString(), RestResponse.class);
                if (restResponse.getResult().equalsIgnoreCase("true")) {
                    Dialog dialog = new Dialog(this);
                    dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    dialog.setContentView(R.layout.congratulation);
                    dialog.setCancelable(false);
                    TextView txtContinue = dialog.findViewById(R.id.txt_continus);
                    txtContinue.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            dialog.cancel();
                            startActivity(new Intent(SubcriptionActivity.this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                        }
                    });
                    dialog.show();

                }
            }
        } catch (Exception e) {
e.printStackTrace();
        }

    }

    @OnClick({R.id.crd_sdate, R.id.txt_edate, R.id.img_back, R.id.txt_subnow, R.id.txt_change, R.id.btn_login, R.id.lvl_not_addaadres})
    public void onBindClick(View view) {
        switch (view.getId()) {
            case R.id.crd_sdate:
                selectdate(this);
                break;
            case R.id.img_back:
                finish();
                break;
            case R.id.txt_edate:


                break;
            case R.id.txt_change:
                getAddress();
                break;
            case R.id.btn_login:
                startActivity(new Intent(SubcriptionActivity.this, LoginActivity.class));
                break;
                case R.id.lvl_not_addaadres:
                    newAddress = 1;
                    startActivity(new Intent(this, MapActivity.class));
                break;
            case R.id.txt_subnow:
                int count = 0;
                for (int i = 0; i < daysTitles.size(); i++) {
                    for (int j = 0; j < daysTitles.get(i).getDayList().size(); j++) {
                        if (daysTitles.get(i).getDayList().get(j).isSelectable()) {
                            count++;
                        }
                    }

                }
                if (daysTitles.size() != 0 && count == daysTitles.get(0).getDayList().size()) {
//                    dateList
                    for (int i = 0; i < daysTitles.size(); i++) {
                        for (int j = 0; j < daysTitles.get(i).getDayList().size(); j++) {
                            if (daysTitles.get(i).getDayList().get(j).isSelectable()) {
                                for (int k = 0; k < dateList.size(); k++) {
                                    if (dateList.get(k).substring(dateList.get(k).length() - 3).equalsIgnoreCase(daysTitles.get(i).getDayList().get(j).getDname())) {
                                        dateList.set(k, dateList.get(k) + " " + daysTitles.get(i).getSubName());
                                    }
                                }
                            }

                        }
                    }
                    Log.e("List", "-->" + dateList.toString());
                    bottonPaymentList();
                } else {
                    Toast.makeText(this, "Select All days ", Toast.LENGTH_LONG).show();
                }
                Log.e("Count", "-->" + count);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + view.getId());
        }
    }

    BottomSheetDialog mBottomSheetDialog;

    public void selectLocation(Context context, List<MyAddress> list) {
        Activity activity = (Activity) context;
        mBottomSheetDialog = new BottomSheetDialog(activity);
        View sheetView = activity.getLayoutInflater().inflate(R.layout.cust_address_select, null);

        RecyclerView rvList = sheetView.findViewById(R.id.rv_list);
        TextView txtAddaddress = sheetView.findViewById(R.id.txt_addaddress);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        rvList.setLayoutManager(layoutManager);
        rvList.setAdapter(new AdepterAddress(this, list));
        txtAddaddress.setOnClickListener(v -> {
            newAddress = 1;
            mBottomSheetDialog.cancel();
            startActivity(new Intent(this, MapActivity.class));
        });
        mBottomSheetDialog.setContentView(sheetView);
        mBottomSheetDialog.setCancelable(false);
        mBottomSheetDialog.show();


    }


    public void bottonPaymentList() {
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.custome_payment, null);
        LinearLayout listView = sheetView.findViewById(R.id.lvl_list);
        TextView txtTotal = sheetView.findViewById(R.id.txt_total);
        txtTotal.setText("item total " + sessionManager.getStringData(currency) + packagelistItem.getPrice());
        for (int i = 0; i < paymentList.size(); i++) {
            LayoutInflater inflater = LayoutInflater.from(this);
            PaymentItem paymentItem = paymentList.get(i);
            View view = inflater.inflate(R.layout.custome_paymentitem, null);
            ImageView imageView = view.findViewById(R.id.img_icon);
            TextView txtTitle = view.findViewById(R.id.txt_title);
            TextView txtSubtitel = view.findViewById(R.id.txt_subtitel);
            txtTitle.setText("" + paymentList.get(i).getmTitle());
            txtSubtitel.setText("" + paymentList.get(i).getSubtitle());
            Glide.with(this).load(APIClient.baseUrl + "/" + paymentList.get(i).getmImg()).thumbnail(Glide.with(this).load(R.drawable.animationbg)).into(imageView);
            int finalI = i;
            view.setOnClickListener(v -> {
                paymentId = paymentList.get(finalI).getmId();
                try {
                    switch (paymentList.get(finalI).getmTitle()) {
                        case "Razorpay":
                            int temtoal = (int) Math.round(Integer.parseInt(packagelistItem.getPrice()));
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(SubcriptionActivity.this, RazerpayActivity.class).putExtra("amount", temtoal).putExtra("detail", paymentItem));
                            break;
                        case "Cash On Delivery":
                            getSendSubcription();
                            mBottomSheetDialog.cancel();
                            break;
                        case "Paypal":
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(SubcriptionActivity.this, PaypalActivity.class).putExtra("amount", Double.parseDouble(packagelistItem.getPrice())).putExtra("detail", paymentItem));
                            break;
                        case "Stripe":
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(SubcriptionActivity.this, StripPaymentActivity.class).putExtra("amount", Double.parseDouble(packagelistItem.getPrice())).putExtra("detail", paymentItem));
                            break;

                        case "FlutterWave":
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(SubcriptionActivity.this, FlutterwaveActivity.class).putExtra("amount", Double.parseDouble(packagelistItem.getPrice())));
                            break;
                        case "Paytm":
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(SubcriptionActivity.this, PaytmActivity.class).putExtra("amount", Double.parseDouble(packagelistItem.getPrice())));
                            break;
                        case "SenangPay":
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(SubcriptionActivity.this, SenangpayActivity.class).putExtra("amount", Double.parseDouble(packagelistItem.getPrice())).putExtra("detail", paymentItem));
                            break;
                        case "PayStack":
                            int temtoal1 = (int) Math.round(Double.parseDouble(packagelistItem.getPrice()));
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(SubcriptionActivity.this, PaystackActivity.class).putExtra("amount", temtoal1).putExtra("detail", paymentItem));
                            break;
                        default:
                            break;
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            listView.addView(view);
        }
        mBottomSheetDialog.setContentView(sheetView);
        mBottomSheetDialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (paymentsucsses == 1) {
            paymentsucsses = 0;
            getSendSubcription();

        }
        if (newAddress == 1) {
            newAddress = 0;
            getCategoryList();

        }

    }

    List<String> dateList;

    public void selectdate(Context context) {
        List<String> daynames;
        daynames = new ArrayList<>();
        Activity activity = (Activity) context;
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(activity);
        View sheetView = activity.getLayoutInflater().inflate(R.layout.calender_layout, null);
        mBottomSheetDialog.setCancelable(false);
        Calendar nextYear = Calendar.getInstance();
        int temp=datelimit/30;
        if(temp<=1){
            temp=2;
        }else{
            temp=temp+1;
        }
        nextYear.add(Calendar.MONTH,temp);

        CalendarPickerView calendar = sheetView.findViewById(R.id.calendar_view);
        TextView txtConfom = sheetView.findViewById(R.id.txt_confom);
        Date today = new Date();
        calendar.init(today, nextYear.getTime())
                .inMode(CalendarPickerView.SelectionMode.MULTIPLE)
                .withSelectedDate(today);
        txtConfom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (datelimit == calendar.getSelectedDates().size()) {
                    dateList = new ArrayList<>();
                    Log.e("onDateSelected", calendar.getSelectedDates() + "");
                    for (int i = 0; i < calendar.getSelectedDates().size(); i++) {
                        String dayname = formatDateToString(calendar.getSelectedDates().get(i), "E", null);
                        String date = formatDateToString(calendar.getSelectedDates().get(i), "dd-MM-yyyy E", null);
                        dateList.add(date);
                        daynames.add(dayname);
                    }
                    crdEdate.setVisibility(View.VISIBLE);
                    txtSdate.setText("" + dateList.get(0));
                    txtEdate.setText("" + dateList.get(dateList.size() - 1));
                    mBottomSheetDialog.cancel();

                    HashSet hs = new HashSet();
                    hs.addAll(daynames); // demoArrayList= name of arrayList from which u want to remove duplicates
                    daynames.clear();
                    daynames.addAll(hs);


                    for (int i = 0; i < daysTitles.size(); i++) {

                        List<DayListItem> dayListItems = new ArrayList<>();
                        for (int j = 0; j < daynames.size(); j++) {
                            DayListItem days = new DayListItem();
                            days.setDname(daynames.get(j));
                            days.setSelectable(false);
                            dayListItems.add(days);
                        }

                        SubscribecatlistItem item = daysTitles.get(i);
                        item.setDayList(dayListItems);
                        daysTitles.set(i, item);

                    }
                    txtSubdatetitel.setVisibility(View.VISIBLE);
                    adapter = new DayselectMainAdapter(SubcriptionActivity.this, daysTitles, SubcriptionActivity.this);
                    recyclerCategory.setAdapter(adapter);
                } else {
                    Toast.makeText(SubcriptionActivity.this, "Select day " + datelimit, Toast.LENGTH_LONG).show();

                }


            }
        });


        mBottomSheetDialog.setContentView(sheetView);
        mBottomSheetDialog.setCancelable(true);
        mBottomSheetDialog.show();


    }

    public static String formatDateToString(Date date, String format,
                                            String timeZone) {
        // null check
        if (date == null) return null;
        // create SimpleDateFormat object with input format
        SimpleDateFormat sdf = new SimpleDateFormat(format);
        // default system timezone if passed null or empty
        if (timeZone == null || "".equalsIgnoreCase(timeZone.trim())) {
            timeZone = Calendar.getInstance().getTimeZone().getID();
        }
        // set timezone to SimpleDateFormat
        sdf.setTimeZone(TimeZone.getTimeZone(timeZone));
        // return Date in required format with timezone as String
        return sdf.format(date);
    }

    @Override
    public void onClickCategoryItem(int position, int pos) {

        SubscribecatlistItem daysTitle = daysTitles.get(pos);
        DayListItem days = daysTitle.getDayList().get(position);
        if (days.isSelectable()) {
            days.setSelectable(false);
            daysTitle.getDayList().set(position, days);
            daysTitles.set(pos, daysTitle);
            adapter.notifyDataSetChanged();
        } else {
            for (int i = 0; i < daysTitles.size(); i++) {
                if (daysTitles.get(i).getDayList().get(position).isSelectable()) {
                    return;
                }
            }
            days.setSelectable(true);
            daysTitle.getDayList().set(position, days);
            daysTitles.set(pos, daysTitle);
            adapter.notifyDataSetChanged();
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
            holder.txtFulladdress.setText("" + listItems.get(position).getHno() + "," + listItems.get(position).getLandmark() + "," + listItems.get(position).getAddress());
            Glide.with(context).load(APIClient.baseUrl + "/" + listItems.get(position).getAddressImage()).into(holder.imgBanner);
            holder.lvlHome.setOnClickListener(v -> {
                MyAddress myAddressa = listItems.get(position);
                sessionManager.setAddress(myAddressa);
                myAddress = myAddressa;
                if (myAddress.getType() != null) {
                    txtType.setText("" + myAddress.getType());
                    txtAddress.setText("" + myAddress.getHno() + "," + myAddress.getLandmark() + "," + myAddress.getAddress());

                }
                if (mBottomSheetDialog != null)
                    mBottomSheetDialog.cancel();
                getcheckAddress(item.getRestId());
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


}