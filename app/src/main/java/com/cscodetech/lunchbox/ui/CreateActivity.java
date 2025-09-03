package com.cscodetech.lunchbox.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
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
import com.cscodetech.lunchbox.model.RestResponse;
import com.cscodetech.lunchbox.model.User;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.retrofit.GetResult;
import com.cscodetech.lunchbox.utility.CustPrograssbar;
import com.cscodetech.lunchbox.utility.SessionManager;
import com.cscodetech.lunchbox.utility.Utility;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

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

public class CreateActivity extends BaseActivity implements GetResult.MyListener {

    @BindView(R.id.ed_firstname)
    public EditText edFirstname;
    @BindView(R.id.ed_lastname)
    public EditText edLastname;
    @BindView(R.id.ed_eamil)
    public EditText edEamil;
    @BindView(R.id.ed_phone)
    public EditText edPhone;
    @BindView(R.id.ed_password)
    public EditText edPassword;
    @BindView(R.id.show_pass_btn)
    public ImageView showPassBtn;
    @BindView(R.id.ed_referal)
    public EditText edReferal;

    @BindView(R.id.btn_create)
    public TextView btnCreate;
    @BindView(R.id.btn_login)
    public TextView btnLogin;
    @BindView(R.id.spinner)
    public Spinner spinner;
    List<CountryCodeItem> cCodes = new ArrayList<>();
    String codeSelect;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create);
        ButterKnife.bind(this);
        custPrograssbar=new CustPrograssbar();
        sessionManager = new SessionManager(this);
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
    private void forgotPassword() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", edPhone.getText().toString());
            jsonObject.put("ccode", codeSelect);

            RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
            Call<JsonObject> call = APIClient.getInterface().getMobileCheck(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "2");
            custPrograssbar.prograssCreate(CreateActivity.this);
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
            }
           else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                if (response.getResult().equals("true")) {
                    Utility.isvarification = 1;
                    User user = new User();
                    user.setCcode(codeSelect);
                    user.setFname("" + edFirstname.getText().toString());
                    user.setLname("" + edLastname.getText().toString());
                    user.setEmail("" + edEamil.getText().toString());
                    user.setMobile("" + edPhone.getText().toString());
                    user.setPassword("" + edPassword.getText().toString());
                    user.setRefercode("" + edReferal.getText().toString());
                    sessionManager.setUserDetails( user);
                    Utility.isvarification = 1;
                    startActivity(new Intent(this, SendOTPActivity.class));
                } else {
                    Toast.makeText(CreateActivity.this,response.getResponseMsg() , Toast.LENGTH_LONG).show();
                }
            }


        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    @OnClick({R.id.btn_create, R.id.btn_login, R.id.txt_teram})
    public void onBindClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_create) {
            if (validationCreate()) {
                forgotPassword();

            }
        } else if (id == R.id.btn_login) {
            finish();
        } else if (id == R.id.txt_teram) {
            startActivity(new Intent(this, HelpActivity.class));
        }
    }


    public boolean validationCreate() {
        if (TextUtils.isEmpty(edFirstname.getText().toString())) {
            edFirstname.setError(getResources().getString(R.string.fistname));
            return false;
        }
        if (TextUtils.isEmpty(edLastname.getText().toString())) {
            edLastname.setError(getResources().getString(R.string.lastname));
            return false;
        }

        if (TextUtils.isEmpty(edEamil.getText().toString())) {
            edEamil.setError(getResources().getString(R.string.enterpassword));
            return false;
        }
        if (TextUtils.isEmpty(edPassword.getText().toString())) {
            edPassword.setError(getResources().getString(R.string.enterpassword));
            return false;
        }

        return true;
    }

    public void ShowHidePass(View view) {

        if (view.getId() == R.id.show_pass_btn) {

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


}