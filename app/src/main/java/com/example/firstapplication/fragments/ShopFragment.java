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

public class ShopFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shop, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // XP balance display (populated by XP manager in future sprint)
        TextView tvXpBalance = view.findViewById(R.id.tv_xp_balance);
        tvXpBalance.setText("0");

        // 2-column grid RecyclerView
        RecyclerView rvShopItems = view.findViewById(R.id.rv_shop_items);
        rvShopItems.setLayoutManager(new GridLayoutManager(getContext(), 2));
        // Adapter injected by a future ShopManager
    }
}
