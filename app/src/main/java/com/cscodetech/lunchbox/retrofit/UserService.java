package com.cscodetech.lunchbox.retrofit;


import com.google.gson.JsonObject;

import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface UserService {

    @POST(APIClient.APPEND_URL + "m_reg_user.php")
    Call<JsonObject> createUser(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_login_user.php")
    Call<JsonObject> loginUser(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_address_user.php")
    Call<JsonObject> addressAdd(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_address_list.php")
    Call<JsonObject> addressList(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_home_data.php")
    Call<JsonObject> getHome(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_cart_data.php")
    Call<JsonObject> getcartData(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_cat_data.php")
    Call<JsonObject> getCarData(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_rest_data.php")
    Call<JsonObject> getRestorent(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_package_data.php")
    Call<JsonObject> getPackege(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_cat_arr.php")
    Call<JsonObject> getMcatArr(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_subscribe.php")
    Call<JsonObject> sendSubscribe(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_fav.php")
    Call<JsonObject> getRestorentFavrit(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_rate_data.php")
    Call<JsonObject> getRestorentRest(@Body RequestBody requestBody);

        @POST(APIClient.APPEND_URL + "m_country_code.php")
        Call<JsonObject> getCodelist(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_check_coupon.php")
    Call<JsonObject> checkCoupon(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_couponlist.php")
    Call<JsonObject> getCouponList(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_order_now.php")
    Call<JsonObject> getOrderNow(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_order_history.php")
    Call<JsonObject> getOrderHistry(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_subscribe_history.php")
    Call<JsonObject> getOrderSubHistry(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_order_information.php")
    Call<JsonObject> getOrderDetalis(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_subscribe_information.php")
    Call<JsonObject> getSubOrderDetalis(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_map_info.php")
    Call<JsonObject> getOrderMaps(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_fav_list.php")
    Call<JsonObject> getFavrits(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_offerlist.php")
    Call<JsonObject> getOffers(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_faq.php")
    Call<JsonObject> getFaq(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_rate_update.php")
    Call<JsonObject> getSendRates(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_rest_product_search.php")
    Call<JsonObject> getSearchProduct(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_rest_search.php")
    Call<JsonObject> getSearchRestorent(@Body RequestBody requestBody);

    @POST(APIClient.APPEND_URL + "m_forget_password.php")
    Call<JsonObject> getForgot(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_mobile_check.php")
    Call<JsonObject> getMobileCheck(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_pagelist.php")
    Call<JsonObject> getEpagelist(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_add_delete.php")
    Call<JsonObject> removeAddress(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_order_cancle.php")
    Call<JsonObject> orderCancel(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_sorder_cancle.php")
    Call<JsonObject> suborderCancel(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_profile_edit.php")
    Call<JsonObject> updateProfile(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_wallet_activate.php")
    Call<JsonObject> walletActivate(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_wallet_report.php")
    Call<JsonObject> walletReport(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_wallet_up.php")
    Call<JsonObject> walletUpdate(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_paymentgateway.php")
    Call<JsonObject> paymentlist(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_getdata.php")
    Call<JsonObject> getRefercode(@Body RequestBody object);

    @POST(APIClient.APPEND_URL + "m_notification_list.php")
    Call<JsonObject> getNote(@Body RequestBody object);


}
