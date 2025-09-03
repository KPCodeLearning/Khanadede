package com.cscodetech.lunchbox.adepter;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.CatDatum;

import java.util.List;

public class FiltterAdapter extends RecyclerView.Adapter<FiltterAdapter.MyViewHolder> {
    private List<CatDatum> mCatlist;
    private RecyclerTouchListener listener;
    private int selectedItem;

    public interface RecyclerTouchListener {
        public void onClickFilterItem(String id, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title;
        public TextView txtDsct;
        public View viewunderline;
        public LinearLayout lvlclick;

        public MyViewHolder(View view) {
            super(view);
            title = view.findViewById(R.id.txt_title);
            txtDsct = view.findViewById(R.id.txt_dsct);
            viewunderline = view.findViewById(R.id.viewunderline);

            lvlclick = view.findViewById(R.id.lvl_itemclick);

        }
    }

    public FiltterAdapter(List<CatDatum> mCatlist, final RecyclerTouchListener listener) {

        this.mCatlist = mCatlist;
        this.listener = listener;

    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView;

        itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_filtter, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, @SuppressLint("RecyclerView") int position) {


        if (selectedItem == position) {
            holder.viewunderline.setVisibility(View.VISIBLE);
        } else {
            holder.viewunderline.setVisibility(View.GONE);
        }
        holder.title.setText(""+mCatlist.get(position).getCatTitle());
        holder.lvlclick.setOnClickListener(v -> {
            int previousItem = selectedItem;
            selectedItem = position;
            listener.onClickFilterItem(mCatlist.get(position).getId(),position);

            notifyItemChanged(previousItem);
            notifyItemChanged(position);
        });

    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }
}