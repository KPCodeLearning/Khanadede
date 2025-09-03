package com.cscodetech.lunchbox.adepter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.retrofit.APIClient;

import java.util.List;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.MyViewHolder> {
    private Context mContext;
    private List<String> mCatlist;

    public interface RecyclerTouchListener {
        public void onClickGalleryItem(String titel, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public ImageView imageView;


        public LinearLayout lvlclick;

        public MyViewHolder(View view) {
            super(view);
            imageView = view.findViewById(R.id.imageView);
            lvlclick = view.findViewById(R.id.lvl_itemclick);

        }
    }

    public GalleryAdapter(Context mContext, List<String> mCatlist) {
        this.mContext = mContext;
        this.mCatlist = mCatlist;


    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView;

        itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gallery, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, @SuppressLint("RecyclerView") int position) {

        Glide.with(mContext).load(APIClient.baseUrl + "/" + mCatlist.get(position)).thumbnail(Glide.with(mContext).load(R.drawable.animationbg)).centerCrop().into(holder.imageView);
        holder.lvlclick.setOnClickListener(v -> {


        });
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }
}