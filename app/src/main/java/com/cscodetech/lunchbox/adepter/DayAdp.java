package com.cscodetech.lunchbox.adepter;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.cscodetech.lunchbox.MyApplication;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.DayListItem;
import com.cscodetech.lunchbox.model.Days;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class DayAdp extends RecyclerView.Adapter<DayAdp.MyViewHolder> {
    private List<DayListItem> list;
    private RecyclerTouchListener listener;
    private int pos;
    public interface RecyclerTouchListener {
        public void onDayItem(Days titel, int position,int pos);

    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.txt_title)
        TextView txtTitle;
        public MyViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);

        }
    }

    public DayAdp(List<DayListItem> daysList, final RecyclerTouchListener listener, int position) {
        this.list = daysList;
        this.listener = listener;
        this.pos=position;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_days, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, @SuppressLint("RecyclerView") int position) {

        holder.txtTitle.setText(list.get(position).getDname());
        if(list.get(position).isSelectable()){
            holder.txtTitle.setBackground(MyApplication.mContext.getResources().getDrawable(R.drawable.circale_1));
            holder.txtTitle.setTextColor(MyApplication.mContext.getResources().getColor(R.color.white));
        }else {
            holder.txtTitle.setBackground(MyApplication.mContext.getResources().getDrawable(R.drawable.circale_2));
            holder.txtTitle.setTextColor(MyApplication.mContext.getResources().getColor(R.color.purple_700));

        }
        holder.txtTitle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                listener.onDayItem(null,position,pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();

    }
}