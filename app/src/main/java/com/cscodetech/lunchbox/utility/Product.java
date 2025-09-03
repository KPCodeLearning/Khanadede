package com.cscodetech.lunchbox.utility;


import static com.cscodetech.lunchbox.utility.SessionManager.coupon;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.MenuitemDataItem;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.ui.CartActivity;
import com.cscodetech.lunchbox.ui.KitchenDetailsActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class Product {

    public static void bottonProductDetails(Context context, MenuitemDataItem dataItem) {
        SessionManager sessionManager = new SessionManager(context);

        Activity activity = (Activity) context;
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(activity);
        View rootView = activity.getLayoutInflater().inflate(R.layout.product_layout, null);
        mBottomSheetDialog.setContentView(rootView);

        ImageView imageView = rootView.findViewById(R.id.imageView);
        ImageView imgTypevag = rootView.findViewById(R.id.img_typevag);
        TextView txtPrize = rootView.findViewById(R.id.txt_prize);
        TextView txtTitle = rootView.findViewById(R.id.txt_title);
        TextView txtDesc = rootView.findViewById(R.id.txt_desc);
        LinearLayout lvlCart = rootView.findViewById(R.id.lvl_cart);
        TextView txtCustamize = rootView.findViewById(R.id.txt_custamize);

        Glide.with(context).load(APIClient.baseUrl + "/" + dataItem.getItemImg()).thumbnail(Glide.with(context).load(R.drawable.animationbg)).into(imageView);
        txtPrize.setText(sessionManager.getStringData(SessionManager.currency) + dataItem.getPrice());
        txtDesc.setText(dataItem.getCdesc());
        txtTitle.setText(dataItem.getTitle());

        if (dataItem.getIsCustomize() == 1) {
            txtCustamize.setVisibility(View.VISIBLE);
        } else {
            txtCustamize.setVisibility(View.GONE);
        }
        if (dataItem.getIsVeg() == 0) {
            imgTypevag.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_nonveg));
        } else if (dataItem.getIsVeg() == 1) {

            imgTypevag.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_veg));

        } else if (dataItem.getIsVeg() == 2) {
            imgTypevag.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_egg));
        }
        lvlCart.setOnClickListener(v -> mBottomSheetDialog.cancel());
        mBottomSheetDialog.show();
        setJoinPlayrList(lvlCart, dataItem, activity);

    }


    public static void setJoinPlayrList(LinearLayout lnrView, MenuitemDataItem dataItem, Context mContext) {
        lnrView.removeAllViews();
        SessionManager sessionManager = new SessionManager(mContext);

        MyHelper helper = new MyHelper(mContext);
        final int[] count = {0};
        LayoutInflater inflater = LayoutInflater.from(mContext);
        View view = inflater.inflate(R.layout.custome_cartadd, null);
        TextView txtcount = view.findViewById(R.id.txtcount);

        LinearLayout lvlAddremove = view.findViewById(R.id.lvl_addremove);
        LinearLayout lvlAddcart = view.findViewById(R.id.lvl_addcart);
        LinearLayout imgMins = view.findViewById(R.id.img_mins);
        LinearLayout imgPlus = view.findViewById(R.id.img_plus);
        if (dataItem.getRid() == null) {
            dataItem.setRid(sessionManager.getStringData(SessionManager.restid));
        }
        int qrt = helper.getCard(dataItem.getId());
        if (qrt >= 0) {
            count[0] = qrt;
            txtcount.setText("" + count[0]);
            lvlAddremove.setVisibility(View.VISIBLE);
            lvlAddcart.setVisibility(View.GONE);
        } else {
            lvlAddremove.setVisibility(View.GONE);
            lvlAddcart.setVisibility(View.VISIBLE);
        }

        imgMins.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] - 1;
            txtcount.setText("" + count[0]);
            sessionManager.setIntData(coupon, 0);
            if (count[0] <= 0) {
                txtcount.setText("" + count[0]);
                lvlAddremove.setVisibility(View.GONE);
                lvlAddcart.setVisibility(View.VISIBLE);
                helper.deleteRData(dataItem.getId());
                if (CartActivity.getInstance() != null)
                    CartActivity.getInstance().updateCount();

            } else {
                txtcount.setVisibility(View.VISIBLE);
                txtcount.setText("" + count[0]);
                dataItem.setQty(count[0]);
                helper.insertData(dataItem);
            }


            if (KitchenDetailsActivity.getInstance() != null) {
                KitchenDetailsActivity.getInstance().update();
            }
            if (CartActivity.getInstance() != null)
                CartActivity.getInstance().updateCount();

        });
        imgPlus.setOnClickListener(v -> {

            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] + 1;
            dataItem.setQty(count[0]);
            helper.insertData(dataItem);
            txtcount.setText("" + count[0]);
            if (KitchenDetailsActivity.getInstance() != null) {
                KitchenDetailsActivity.getInstance().update();
            }
            if (CartActivity.getInstance() != null)
                CartActivity.getInstance().updateCount();


        });
        lvlAddcart.setOnClickListener(v -> {


            count[0] = 0;
            count[0] = count[0] + 1;
            txtcount.setText("" + count[0]);

            dataItem.setQty(count[0]);
            dataItem.setAddonID("0");
            if (helper.insertData(dataItem)) {
                txtcount.setText("" + count[0]);
                lvlAddcart.setVisibility(View.GONE);
                lvlAddremove.setVisibility(View.VISIBLE);
            }

            if (KitchenDetailsActivity.getInstance() != null) {
                KitchenDetailsActivity.getInstance().update();
            }

        });
        lnrView.addView(view);
    }





}
