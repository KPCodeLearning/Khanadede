package com.cscodetech.lunchbox.adepter;


import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.RestuarantDataItem;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.utility.SessionManager;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class KitchenAdepter extends RecyclerView.Adapter<KitchenAdepter.MyViewHolder> {
    private Context mContext;
    private List<RestuarantDataItem> itelList;
    private RecyclerTouchListener listener;
    SessionManager sessionManager;

    public interface RecyclerTouchListener {
        public void onKitchensItem(String rid, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.imageView)
        public ImageView imageView;
        @BindView(R.id.txt_title)
        TextView txtTitle;


        @BindView(R.id.txt_time)
        TextView txtTime;

        @BindView(R.id.txt_offers)
        TextView txtOffers;
        @BindView(R.id.txt_star)
        TextView txtStar;

        @BindView(R.id.lvl_itmeclik)
        LinearLayout lvlItmeclik;

        public MyViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);
        }
    }

    public KitchenAdepter(Context mContext, List<RestuarantDataItem> categoryList, final RecyclerTouchListener listener) {
        this.mContext = mContext;
        this.itelList = categoryList;
        this.listener = listener;
        sessionManager = new SessionManager(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_kitchn, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, @SuppressLint("RecyclerView") int position) {

        RestuarantDataItem item = itelList.get(position);
        holder.txtTitle.setText(item.getRestTitle());
        holder.txtStar.setText(item.getRestRating());
        holder.txtOffers.setText(item.getCouTitle());
        holder.txtTime.setText(item.getRestDeliverytime() +" "+ mContext.getString(R.string.mints));
        Glide.with(mContext).load(APIClient.baseUrl + "/" + item.getRestImg()).thumbnail(Glide.with(mContext).load(R.drawable.animationbg)).into(holder.imageView);
        holder.lvlItmeclik.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                listener.onKitchensItem(item.getRestId(), position);
            }
        });


    }

    @Override
    public int getItemCount() {
        return itelList.size();


    }


}