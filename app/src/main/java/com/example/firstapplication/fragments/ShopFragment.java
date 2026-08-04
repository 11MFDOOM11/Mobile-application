package com.example.firstapplication.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firstapplication.R;
import com.example.firstapplication.adapters.ShopAdapter;
import com.example.firstapplication.controllers.XpController;
import com.example.firstapplication.models.ShopItem;
import com.google.android.material.snackbar.Snackbar;

import java.util.Arrays;
import java.util.List;

public class ShopFragment extends Fragment {

    private XpController xpController;
    private ShopAdapter shopAdapter;
    private TextView tvXpBalance;
    private XpController.OnXpChangeListener xpChangeListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shop, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        xpController = XpController.getInstance(requireContext());

        tvXpBalance = view.findViewById(R.id.tv_xp_balance);
        tvXpBalance.setText(String.valueOf(xpController.getCurrentXp()));

        shopAdapter = new ShopAdapter(xpController, (item, success) -> {
            int messageRes = success ? R.string.shop_redeem_success : R.string.shop_redeem_failure;
            String message = success
                    ? getString(messageRes, item.getName(), item.getXpCost())
                    : getString(messageRes, item.getName());
            Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show();
        });
        shopAdapter.setItems(defaultShopItems());

        RecyclerView rvShopItems = view.findViewById(R.id.rv_shop_items);
        rvShopItems.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvShopItems.setAdapter(shopAdapter);

        xpChangeListener = (currentXp, level, xpForNextLevel) -> {
            tvXpBalance.setText(String.valueOf(currentXp));
            shopAdapter.notifyDataSetChanged();
        };
        xpController.addListener(xpChangeListener);
    }

    private List<ShopItem> defaultShopItems() {
        return Arrays.asList(
                new ShopItem(1, "Extra Screen Time", "📱", 150),
                new ShopItem(2, "Movie Night", "🎬", 300),
                new ShopItem(3, "Favourite Snack", "🍫", 100),
                new ShopItem(4, "Sleep In", "🛌", 250),
                new ShopItem(5, "New Playlist", "🎵", 120),
                new ShopItem(6, "Guilt-Free Day Off", "🌴", 500)
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (xpChangeListener != null) {
            xpController.removeListener(xpChangeListener);
            xpChangeListener = null;
        }
    }
}
