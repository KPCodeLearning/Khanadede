package com.cscodetech.lunchbox.adepter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.Days;
import com.cscodetech.lunchbox.model.SubscribecatlistItem;

import java.util.List;

public class DayselectMainAdapter extends RecyclerView.Adapter<DayselectMainAdapter.MyViewHolder> implements DayAdp.RecyclerTouchListener {
    private Context mContext;
    private List<SubscribecatlistItem> mCatlist;
    private RecyclerTouchListener listener;

    @Override
    public void onDayItem(Days da, int position, int pos) {

        listener.onClickCategoryItem(position,pos);

    }


    public interface RecyclerTouchListener {
        public void onClickCategoryItem(int position, int pos);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title;
        public LinearLayout lvlItmeclik;
        public ImageView imgAddremov;
        public RecyclerView recyclerView;

        public MyViewHolder(View view) {
            super(view);
            title = view.findViewById(R.id.txt_title);
            lvlItmeclik = view.findViewById(R.id.lvl_itmeclik);
            imgAddremov = view.findViewById(R.id.img_addremov);
            recyclerView = view.findViewById(R.id.recycler_days);


        }
    }

    public DayselectMainAdapter(Context mContext, List<SubscribecatlistItem> mCatlista, RecyclerTouchListener listener) {
        this.mContext = mContext;
        this.mCatlist = mCatlista;
        this.listener=listener;


    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView;
        itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.dayselect_layout, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int i) {

        setFadeAnimation(holder.itemView);
        GridLayoutManager mLayoutManager1 = new GridLayoutManager(mContext, 1);
        mLayoutManager1.setOrientation(LinearLayoutManager.HORIZONTAL);
        holder.recyclerView.setLayoutManager(mLayoutManager1);
        holder.recyclerView.setAdapter(new DayAdp(mCatlist.get(i).getDayList(), this,i));
        holder.title.setText(""+mCatlist.get(i).getSubName());


    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }

    public void setFadeAnimation(View view) {
        AlphaAnimation anim = new AlphaAnimation(0.0f, 1.0f);
        anim.setDuration(500);
        view.startAnimation(anim);
    }



}