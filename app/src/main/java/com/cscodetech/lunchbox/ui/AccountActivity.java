package com.cscodetech.lunchbox.ui;

import static com.cscodetech.lunchbox.utility.SessionManager.languages;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.Login;
import com.cscodetech.lunchbox.model.User;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class AccountActivity extends BaseActivity implements GetResult.MyListener {


    @BindView(R.id.img_back)
    public ImageView imgBack;
    @BindView(R.id.txt_name)
    public TextView txtName;
    @BindView(R.id.txt_mobile)
    public TextView txtMobile;
    @BindView(R.id.txt_noandemail)
    public TextView txtNoandemail;
    @BindView(R.id.txt_edit)
    public TextView txtEdit;
    @BindView(R.id.lvl_submyorder)
    public LinearLayout lvlSubmyorder;
    @BindView(R.id.lvl_myorder)
    public LinearLayout lvlMyorder;
    @BindView(R.id.lvl_address)
    public LinearLayout lvlAddress;
    @BindView(R.id.lvl_wallet)
    public LinearLayout lvlWallet;
    @BindView(R.id.lvl_favrit)
    public LinearLayout lvlFavrit;
    @BindView(R.id.lvl_offers)
    public LinearLayout lvlOffers;
    @BindView(R.id.lvl_faq)
    public LinearLayout lvlFaq;
    @BindView(R.id.switchrtl)
    public Switch switchrtl;
    @BindView(R.id.lvl_logout)
    public LinearLayout lvlLogout;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);
        ButterKnife.bind(this);

        sessionManager = new SessionManager(this);
        custPrograssbar = new CustPrograssbar();
        user = sessionManager.getUserDetails();

        txtName.setText("" + user.getFname() + " " + user.getLname());
        txtMobile.setText("" + user.getCcode() + " " + user.getMobile());
        txtNoandemail.setText("" + user.getEmail());

        if(sessionManager.getBooleanData("rtl")){
            switchrtl.setChecked(true);
        }else {
            switchrtl.setChecked(false);

        }
    }


    public void editProfile(Context context) {


        Activity activity = (Activity) context;
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(activity);
        View rootView = activity.getLayoutInflater().inflate(R.layout.editeacount_layout, null);
        mBottomSheetDialog.setContentView(rootView);
        EditText edName = rootView.findViewById(R.id.ed_name);
        EditText edLName = rootView.findViewById(R.id.ed_lname);
        TextView txtClick = rootView.findViewById(R.id.btn_create);
        TextInputEditText edPassword = rootView.findViewById(R.id.ed_password);

        edName.setText("" + user.getFname());
        edLName.setText("" + user.getLname());
        edPassword.setText("" + user.getPassword());
        txtClick.setOnClickListener(v -> {

            if (TextUtils.isEmpty(edName.getText().toString())) {
                edName.setError(getString(R.string.fistname));

            } else if (TextUtils.isEmpty(edLName.getText().toString())) {
                edLName.setError(getString(R.string.lastname));

            } else if (TextUtils.isEmpty(edPassword.getText().toString())) {
                edPassword.setError(getString(R.string.enterpassword));

            } else {
                mBottomSheetDialog.cancel();
                orderCancle(edName.getText().toString(), edLName.getText().toString(), edPassword.getText().toString());
            }


        });
        mBottomSheetDialog.show();


    }

    private void orderCancle(String name, String lname, String password) {


        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("fname", name);
            jsonObject.put("lname", lname);
            jsonObject.put("password", password);

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().updateProfile(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");

    }

    public void bottonPaymentList() {
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.custome_launguage, null);
        LinearLayout lvlenglish = sheetView.findViewById(R.id.lvl_english);
        LinearLayout lvlGujrati = sheetView.findViewById(R.id.lvl_gujrati);
        LinearLayout lvlarb = sheetView.findViewById(R.id.lvl_arb);
        LinearLayout lvlhind = sheetView.findViewById(R.id.lvl_hind);

        lvlenglish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                sessionManager.setStringData(languages, "en");
                startActivity(new Intent(AccountActivity.this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();
            }
        });

        lvlGujrati.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                sessionManager.setStringData(languages, "gu");
                startActivity(new Intent(AccountActivity.this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();


            }
        });

        lvlarb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                sessionManager.setStringData(languages, "ar");
                startActivity(new Intent(AccountActivity.this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();


            }
        });

        lvlhind.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                sessionManager.setStringData(languages, "hi");
                startActivity(new Intent(AccountActivity.this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();


            }
        });


        mBottomSheetDialog.setContentView(sheetView);
        mBottomSheetDialog.show();
    }



    @OnClick({R.id.img_back,R.id.lvl_lan, R.id.switchrtl, R.id.lvl_refer, R.id.txt_edit, R.id.lvl_submyorder, R.id.lvl_myorder, R.id.lvl_address, R.id.lvl_wallet, R.id.lvl_favrit, R.id.lvl_offers, R.id.lvl_halp, R.id.lvl_faq, R.id.lvl_logout})
    public void onBindClick(View view) {
        switch (view.getId()) {
            case R.id.img_back:
                finish();
                break;
                case R.id.lvl_lan:
                    bottonPaymentList();
                break;
            case R.id.switchrtl:
                AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
                if(sessionManager.getBooleanData("rtl")){
                    alertDialog.setTitle(R.string.confirm);
                    alertDialog.setMessage(R.string.areyoultr);
                }else {
                    alertDialog.setTitle(R.string.confirm);
                    alertDialog.setMessage(R.string.areyourtl);
                }
                alertDialog.setPositiveButton("OK",
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                if(sessionManager.getBooleanData("rtl")){
                                    sessionManager.setBooleanData("rtl", false);
                                }else {
                                    sessionManager.setBooleanData("rtl", true);

                                }
                                startActivity(new Intent(AccountActivity.this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));

                            }
                        });
                alertDialog.setNegativeButton(R.string.cansel,
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                if(sessionManager.getBooleanData("rtl")){
                                    switchrtl.setChecked(true);
                                }else {
                                    switchrtl.setChecked(false);
                                }
                                dialog.dismiss();
                            }
                        });
                alertDialog.show();


                break;
            case R.id.lvl_refer:
                startActivity(new Intent(this, ReferlActivity.class));
                break;
                case R.id.txt_edit:
                editProfile(this);
                break;
            case R.id.lvl_submyorder:
                startActivity(new Intent(this, OrderSubListActivity.class));
                break;
            case R.id.lvl_myorder:
                startActivity(new Intent(this, OrderListActivity.class));
                break;
            case R.id.lvl_address:
                startActivity(new Intent(this, AddressListActivity.class));
                break;
            case R.id.lvl_wallet:
                startActivity(new Intent(this, WalletActivity.class));
                break;
            case R.id.lvl_favrit:
                startActivity(new Intent(this, FavritsActivity.class));
                break;
            case R.id.lvl_offers:
                break;
            case R.id.lvl_halp:
                startActivity(new Intent(this, HelpActivity.class));
                break;
            case R.id.lvl_faq:
                startActivity(new Intent(this, FaqActivity.class));
                break;
            case R.id.lvl_logout:
                sessionManager.logoutUser();
                startActivity(new Intent(AccountActivity.this, LoginActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + view.getId());
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        custPrograssbar.closePrograssBar();
        if (callNo.equalsIgnoreCase("2")) {
            Gson gson = new Gson();

            Login loginUser = gson.fromJson(result.toString(), Login.class);

            if (loginUser.getResult().equalsIgnoreCase("true")) {
                sessionManager.setUserDetails(loginUser.getUserLogin());
                recreate();
            } else {
                Toast.makeText(this, loginUser.getResponseMsg(), Toast.LENGTH_LONG).show();
            }
        }
    }
}