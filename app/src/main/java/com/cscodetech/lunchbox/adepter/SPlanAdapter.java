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

import com.cscodetech.lunchbox.R;
import com.cscodetech.lunchbox.model.PackagelistItem;
import com.cscodetech.lunchbox.utility.SessionManager;

import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SPlanAdapter extends RecyclerView.Adapter<SPlanAdapter.MyViewHolder> {

    private Context mContext;
    private List<PackagelistItem> mCatlist;
    private RecyclerTouchListener listener;
    int selectedPosition = -1;
    SessionManager sessionManager;

    public interface RecyclerTouchListener {
        public void onClickSPlanItem(PackagelistItem titel, int position);
        public void onClickSPlanDItem(String dscp);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        @BindView(R.id.txt_title)
        public TextView txtTitle;
        @BindView(R.id.txt_dsct)
        public TextView txtDsct;
        @BindView(R.id.txt_more)
        public TextView txtMore;
        @BindView(R.id.lvl_itemclick)
        public LinearLayout lvlItemclick;
        @BindView(R.id.txt_prize)
        public TextView txtPrize;
        @BindView(R.id.img_select)
        public ImageView imgSelect;

        public MyViewHolder(View view) {
            super(view);
            ButterKnife.bind(this, view);

        }
    }

    public SPlanAdapter(Context mContext, List<PackagelistItem> mCatlist, final RecyclerTouchListener listener) {
        this.mContext = mContext;
        this.mCatlist = mCatlist;
        this.listener = listener;
        sessionManager = new SessionManager(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView;

        itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_splan, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, @SuppressLint("RecyclerView") int position) {
        PackagelistItem item = mCatlist.get(position);
        holder.txtTitle.setText("" + item.getTitle());
        holder.txtPrize.setText(sessionManager.getStringData(SessionManager.currency) + item.getPrice());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            holder.txtDsct.setText(Html.fromHtml( mCatlist.get(position).getCdesc(),Html.FROM_HTML_MODE_COMPACT));
        } else {
            holder.txtDsct.setText(Html.fromHtml( mCatlist.get(position).getCdesc()));
        }
        if (selectedPosition == position) {
            holder.lvlItemclick.setBackground(mContext.getDrawable(R.drawable.round_sub_select));
            holder.imgSelect.setImageResource(R.drawable.ic_plan_sub);
        } else {
            holder.lvlItemclick.setBackground(mContext.getDrawable(R.drawable.round_sub_unselect));
            holder.imgSelect.setImageResource(R.drawable.ic_plan_unsub);
        }
        holder.txtMore.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                listener.onClickSPlanDItem(item.getCdesc());

            }
        });
        holder.lvlItemclick.setOnClickListener(v -> {
            selectedPosition = position;
            notifyDataSetChanged();
            listener.onClickSPlanItem(item, 0);
        });
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }
}