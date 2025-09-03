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

public class KitchenfullAdepter extends RecyclerView.Adapter<KitchenfullAdepter.MyViewHolder> {

    private Context mContext;
    private List<RestuarantDataItem> itelList;
    private RecyclerTouchListener listener;
    SessionManager sessionManager;

    public interface RecyclerTouchListener {
        public void onKitchensfullItem(String rid, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.imageView)
        public ImageView imageView;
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
        @BindView(R.id.lvl_itmeclik)
        public LinearLayout lvlItmeclik;
        @BindView(R.id.txt_offers)
        public TextView txtOffers;

        public MyViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);
        }
    }

    public KitchenfullAdepter(Context mContext, List<RestuarantDataItem> categoryList, final RecyclerTouchListener listener) {
        this.mContext = mContext;
        this.itelList = categoryList;
        this.listener = listener;
        sessionManager = new SessionManager(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fullkitchn, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, @SuppressLint("RecyclerView") int position) {

        RestuarantDataItem item = itelList.get(position);
        holder.txtTitle.setText(item.getRestTitle());
        holder.txtStar.setText(item.getRestRating());
        holder.txtClosetime.setText(item.getRestIsopen()+"");
        holder.txtLandmark.setText(item.getRestFullAddress() + " | " + item.getRestDistance());
        holder.txtTime.setText(item.getRestDeliverytime() + " "+ mContext.getString(R.string.mints));
        holder.txtOffers.setText(item.getCouTitle());
        holder.txtType.setText(item.getRestSdesc());
        Glide.with(mContext).load(APIClient.baseUrl + "/" + item.getRestImg()).thumbnail(Glide.with(mContext).load(R.drawable.animationbg)).into(holder.imageView);
        holder.lvlItmeclik.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                listener.onKitchensfullItem(item.getRestId(), position);
            }
        });


    }

    @Override
    public int getItemCount() {
        return itelList.size();


    }


}