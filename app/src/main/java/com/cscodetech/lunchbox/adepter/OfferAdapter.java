package com.cscodetech.lunchbox.adepter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.CouponItem;
import com.cscodetech.lunchbox.retrofit.APIClient;

import java.util.List;

public class OfferAdapter extends RecyclerView.Adapter<OfferAdapter.MyViewHolder> {
    private Context mContext;
    private List<CouponItem> mCatlist;

    public interface RecyclerTouchListener {
        public void onClickOfferItem(String titel, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title;
        public ImageView imageView;
        public TextView txtDsct;

        public LinearLayout lvlclick;

        public MyViewHolder(View view) {
            super(view);
            imageView = view.findViewById(R.id.imageView);
            title = view.findViewById(R.id.txt_title);
            txtDsct = view.findViewById(R.id.txt_dsct);

            lvlclick = view.findViewById(R.id.lvl_itemclick);

        }
    }

    public OfferAdapter(Context mContext, List<CouponItem> mCatlist) {
        this.mContext = mContext;
        this.mCatlist = mCatlist;


    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView;

        itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_offer, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, @SuppressLint("RecyclerView") int position) {

        Glide.with(mContext).load(APIClient.baseUrl + "/" + mCatlist.get(position).getCImg()).thumbnail(Glide.with(mContext).load(R.drawable.animationbg)).into(holder.imageView);
        holder.title.setText("" + mCatlist.get(position).getCouponTitle());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            holder.txtDsct.setText(Html.fromHtml( mCatlist.get(position).getSubtitle(),Html.FROM_HTML_MODE_COMPACT));
        } else {
            holder.txtDsct.setText(Html.fromHtml( mCatlist.get(position).getSubtitle()));
        }
        holder.lvlclick.setOnClickListener(v -> {

        });
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }
}