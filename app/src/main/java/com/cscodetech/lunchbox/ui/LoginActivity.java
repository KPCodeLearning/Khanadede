package com.cscodetech.lunchbox.ui;

import static com.cscodetech.lunchbox.utility.SessionManager.login;
import static com.cscodetech.lunchbox.utility.SessionManager.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.Contry;
import com.cscodetech.lunchbox.model.CountryCodeItem;
import com.cscodetech.lunchbox.model.Login;
import com.cscodetech.lunchbox.model.RestResponse;
import com.cscodetech.lunchbox.model.User;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.cscodetech.lunchbox.utility.Utility;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.onesignal.OneSignal;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class LoginActivity extends BaseActivity implements GetResult.MyListener {

    @BindView(R.id.ed_username)
    public EditText edUsername;
    @BindView(R.id.ed_password)
    public EditText edPassword;
    @BindView(R.id.btn_login)
    public TextView btnLogin;
    @BindView(R.id.btn_create)
    public TextView btnCreate;
    @BindView(R.id.txt_teram)
    public TextView txtTeram;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    @BindView(R.id.spinner)
    public Spinner spinner;
    List<CountryCodeItem> cCodes = new ArrayList<>();
    String codeSelect;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        ButterKnife.bind(this);
        sessionManager = new SessionManager(this);
        custPrograssbar = new CustPrograssbar();

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                codeSelect = cCodes.get(position).getCcode();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        getCode();

    }

    private void getCode() {
        JSONObject jsonObject = new JSONObject();

        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getCodelist(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");
    }

    private void loginuser() {

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("mobile", edUsername.getText().toString());
            jsonObject.put("password", edPassword.getText().toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().loginUser(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");

    }
    private void forgotPassword(String mobile,String ccode) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", mobile);
            jsonObject.put("ccode", ccode);

            RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
            Call<JsonObject> call = APIClient.getInterface().getMobileCheck(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "3");
            custPrograssbar.prograssCreate(this);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Contry contry = gson.fromJson(result.toString(), Contry.class);
                cCodes = contry.getCountryCode();
                List<String> arealist = new ArrayList<>();
                for (int i = 0; i < cCodes.size(); i++) {
                    if (cCodes.get(i).getStatus().equalsIgnoreCase("1")) {
                        arealist.add(cCodes.get(i).getCcode());
                    }
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, R.layout.spinnercode_layout, arealist);
                dataAdapter.setDropDownViewResource(R.layout.spinnercode_layout);
                spinner.setAdapter(dataAdapter);
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                Login loginUser = gson.fromJson(result.toString(), Login.class);
                Toast.makeText(this, loginUser.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (loginUser.getResult().equalsIgnoreCase("true")) {
                    sessionManager.setUserDetails(loginUser.getUserLogin());
                    sessionManager.setIntData(wallet, Integer.parseInt(loginUser.getUserLogin().getWallet()));

                    sessionManager.setBooleanData(login, true);
                    OneSignal.sendTag("userid", loginUser.getUserLogin().getId());
                    startActivity(new Intent(this, MapActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                }
            }else if(callNo.equalsIgnoreCase("3")){
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                if (response.getResult().equals("true")) {
                    Toast.makeText(this, getResources().getString(R.string.please_check_your_number), Toast.LENGTH_LONG).show();
                } else {
                    Utility.isvarification = 0;
                    User user = new User();
                    user.setCcode(codeSelect);
                    user.setMobile("" +mobil);
                    sessionManager.setUserDetails(user);
                    startActivity(new Intent(this, SendOTPActivity.class));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnClick({R.id.btn_login, R.id.btn_create, R.id.txt_teram, R.id.txt_forgotpassword, R.id.txt_skip})
    public void onBindClick(View view) {
        switch (view.getId()) {
            case R.id.btn_login:
                if (validationCreate()) {
                    loginuser();
                }

                break;
            case R.id.btn_create:
                startActivity(new Intent(this, CreateActivity.class));
                break;
            case R.id.txt_teram:
                startActivity(new Intent(this, HelpActivity.class));

                break;
            case R.id.txt_forgotpassword:
                bottonVelidation();
                break;
            case R.id.txt_skip:
                User user = new User();
                user.setId("0");
                sessionManager.setUserDetails(user);
                if (Utility.hasGPSDevice(this)) {
                    startActivity(new Intent(this, MapActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));

                } else {
                    Utility.enableLoc(this);
                }

                break;
            default:
                throw new IllegalStateException("Unexpected value: " + view.getId());
        }
    }


    String mobil;
    public void bottonVelidation() {
        List<String> arealist = new ArrayList<>();
        for (int i = 0; i < cCodes.size(); i++) {
            if (cCodes.get(i).getStatus().equalsIgnoreCase("1")) {
                arealist.add(cCodes.get(i).getCcode());
            }
        }

        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.custome_forgotpassword, null);
        Spinner spinnerD = sheetView.findViewById(R.id.spinner);
        EditText edMobiles = sheetView.findViewById(R.id.ed_mobile);
        TextView txtSubmit = sheetView.findViewById(R.id.btn_submit);



        ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, R.layout.spinner_layout, arealist);
        dataAdapter.setDropDownViewResource(R.layout.spinner_layout);
        spinnerD.setAdapter(dataAdapter);
        mBottomSheetDialog.setContentView(sheetView);
        mBottomSheetDialog.show();

        spinnerD.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                codeSelect = cCodes.get(position).getCcode();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.i("Test", "part");

            }
        });
        txtSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!edMobiles.getText().toString().isEmpty()) {
                    mobil=edMobiles.getText().toString();
                    forgotPassword(mobil,codeSelect);
                } else {
                    edMobiles.setError(getResources().getString(R.string.mobile));
                }
            }
        });

    }

    public void ShowHidePass(View view) {

        if (view.getId() == R.id.show_pass_btn1) {

            if (edPassword.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                ((ImageView) (view)).setImageResource(R.drawable.hidden);

                //Show Password
                edPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                ((ImageView) (view)).setImageResource(R.drawable.eye);

                //Hide Password
                edPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());

            }
        }


    }

    public boolean validationCreate() {
        if (TextUtils.isEmpty(edUsername.getText().toString())) {
            edUsername.setError(getResources().getString(R.string.mobile));
            return false;
        }
        if (TextUtils.isEmpty(edPassword.getText().toString())) {
            edPassword.setError(getResources().getString(R.string.enterpassword));
            return false;
        }


        return true;
    }

}