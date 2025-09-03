package com.cscodetech.lunchbox.adepter;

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
import com.cscodetech.lunchbox.model.CatlistItem;
import com.cscodetech.lunchbox.retrofit.APIClient;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.MyViewHolder> {
    private Context mContext;
    private List<CatlistItem> mCatlist;
    private RecyclerTouchListener listener;

    public interface RecyclerTouchListener {
        public void onClickCategoryItem(String image, String cid,String title);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title;
        public ImageView thumbnail;
        public LinearLayout lvlclick;

        public MyViewHolder(View view) {
            super(view);
            title = (TextView) view.findViewById(R.id.txt_title);
            thumbnail = view.findViewById(R.id.imageView);
            lvlclick = view.findViewById(R.id.lvl_itemclick);

        }
    }

    public CategoryAdapter(Context mContext, List<CatlistItem> mCatlist, final RecyclerTouchListener listener) {
        this.mContext = mContext;
        this.mCatlist = mCatlist;
        this.listener = listener;

    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView;

        itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {

        CatlistItem category = mCatlist.get(position);
        holder.title.setText(category.getTitle());
        Glide.with(mContext).load(APIClient.baseUrl + "/" + category.getCatImg()).thumbnail(Glide.with(mContext).load(R.drawable.animationbg)).into(holder.thumbnail);
        holder.lvlclick.setOnClickListener(v -> {

                listener.onClickCategoryItem(category.getCoverImg(), category.getId(),category.getTitle());

        });
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }
}