package com.cscodetech.lunchbox.adepter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.OrderHistoryItem;
import com.cscodetech.lunchbox.retrofit.APIClient;
import com.cscodetech.lunchbox.ui.RatesActivity;
import com.cscodetech.lunchbox.utility.SessionManager;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class OrderAdp extends RecyclerView.Adapter<OrderAdp.MyViewHolder> {
    private Context mContext;

    private List<OrderHistoryItem> itemList;
    private RecyclerTouchListener listener;
    SessionManager sessionManager;

    public interface RecyclerTouchListener {
        public void onOrderItem(String oid);

        public void onOrderItemCancel(String oid);


    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.txt_rtitle)
        TextView txtRtitle;
        @BindView(R.id.txt_delivery)
        TextView txtDelivery;
        @BindView(R.id.txt_location)
        TextView txtLocation;
        @BindView(R.id.txt_totoal)
        TextView txtTotoal;
        @BindView(R.id.txt_ptitle)
        TextView txtPtitle;
        @BindView(R.id.txt_dates)
        TextView txtDates;
        @BindView(R.id.txt_trackorder)
        TextView txtTrackorder;
        @BindView(R.id.txt_orderrates)
        TextView txtOrderrates;
        @BindView(R.id.lvl_itemclick)
        LinearLayout lvlItemclick;
        @BindView(R.id.txt_rrtitle)
        TextView txtRrtitle;
        @BindView(R.id.txt_rrates)
        TextView txtRrates;
        @BindView(R.id.txt_totoalitme)
        TextView txtTotoalitme;
        @BindView(R.id.txt_ordernum)
        TextView txtOrdernum;
        @BindView(R.id.txt_cancelorder)
        TextView txtCancelorder;
        @BindView(R.id.img_icon)
        ImageView imgIcon;

        public MyViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);

        }
    }

    public OrderAdp(Context mContext, List<OrderHistoryItem> categoryList, final RecyclerTouchListener listener) {
        this.mContext = mContext;
        this.itemList = categoryList;
        this.listener = listener;
        sessionManager = new SessionManager(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {
        OrderHistoryItem item = itemList.get(position);
        holder.txtRtitle.setText("" + item.getRestName());
        holder.txtLocation.setText("" + item.getRestLandmark());
        holder.txtTotoal.setText(sessionManager.getStringData(SessionManager.currency) + item.getOrderTotal());
        holder.txtPtitle.setText("" + item.getRestSdesc());
        holder.txtDates.setText("" + item.getOrderCompleteDate());
        holder.txtTotoalitme.setText(mContext.getString(R.string.item)+" " + item.getTotalOrderItem());
        holder.txtOrdernum.setText(mContext.getString(R.string.orders) + item.getOrderId());
        holder.txtTrackorder.setText(item.getOStatus());
        Glide.with(mContext).load(APIClient.baseUrl + "/" + item.getRestImg()).thumbnail(Glide.with(mContext).load(R.drawable.animationbg)).centerCrop().into(holder.imgIcon);

        if (item.getOStatus().equalsIgnoreCase("Pending")) {
            holder.txtCancelorder.setVisibility(View.VISIBLE);
            holder.txtCancelorder.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    listener.onOrderItemCancel(item.getOrderId());
                }
            });
        }
        if (item.getOStatus().equalsIgnoreCase("Pending") || item.getOStatus().equalsIgnoreCase("Processing") || item.getOStatus().equalsIgnoreCase("On Route")|| item.getOStatus().equalsIgnoreCase("Cancelled")) {
            holder.txtTrackorder.setVisibility(View.VISIBLE);
            holder.txtDelivery.setVisibility(View.GONE);
            holder.txtOrderrates.setVisibility(View.GONE);
        } else {
            holder.txtTrackorder.setVisibility(View.GONE);
            holder.txtDelivery.setVisibility(View.VISIBLE);

            holder.txtRrtitle.setVisibility(View.VISIBLE);

            if (item.getRestRate() == 0) {
                holder.txtOrderrates.setVisibility(View.VISIBLE);
                holder.txtRrates.setVisibility(View.GONE);
                holder.txtRrtitle.setText(R.string.youhavet);

            } else {
                holder.txtRrates.setVisibility(View.VISIBLE);
                holder.txtRrates.setText("" + item.getRestRate() + "    |    " + item.getRestText());
                holder.txtRrtitle.setText(R.string.yourfood);
            }
        }

        holder.lvlItemclick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onOrderItem(item.getOrderId());

            }
        });
        holder.txtTrackorder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
        holder.txtOrderrates.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mContext.startActivity(new Intent(mContext, RatesActivity.class).putExtra("oid", item.getOrderId()));

            }
        });


    }

    @Override
    public int getItemCount() {
        return itemList.size();

    }

}