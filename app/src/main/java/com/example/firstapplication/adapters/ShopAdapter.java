package com.example.firstapplication.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firstapplication.R;
import com.example.firstapplication.controllers.XpController;
import com.example.firstapplication.models.ShopItem;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Binds ShopItem entries to item_shop_card. Greys out the Redeem button when
 * the player can't afford it, and spends XP via XpController on click.
 */
public class ShopAdapter extends RecyclerView.Adapter<ShopAdapter.ShopViewHolder> {

    public interface OnRedeemListener {
        void onRedeemResult(ShopItem item, boolean success);
    }

    private final List<ShopItem> items = new ArrayList<>();
    private final XpController xpController;
    private final OnRedeemListener redeemListener;

    public ShopAdapter(XpController xpController, OnRedeemListener redeemListener) {
        this.xpController = xpController;
        this.redeemListener = redeemListener;
    }

    public void setItems(List<ShopItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ShopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shop_card, parent, false);
        return new ShopViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ShopViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ShopViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvIcon;
        private final TextView tvName;
        private final TextView tvCost;
        private final MaterialButton btnRedeem;

        ShopViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tv_shop_item_icon);
            tvName = itemView.findViewById(R.id.tv_shop_item_name);
            tvCost = itemView.findViewById(R.id.tv_shop_item_cost);
            btnRedeem = itemView.findViewById(R.id.btn_redeem);
        }

        void bind(ShopItem item) {
            tvIcon.setText(item.getIcon());
            tvName.setText(item.getName());
            tvCost.setText(itemView.getContext().getString(R.string.shop_xp_cost, item.getXpCost()));

            boolean canAfford = xpController.getCurrentXp() >= item.getXpCost();
            btnRedeem.setEnabled(canAfford);
            btnRedeem.setAlpha(canAfford ? 1f : 0.5f);

            btnRedeem.setOnClickListener(v -> {
                boolean success = xpController.spendXp(item.getXpCost());
                if (redeemListener != null) {
                    redeemListener.onRedeemResult(item, success);
                }
                notifyDataSetChanged();
            });
        }
    }
}
