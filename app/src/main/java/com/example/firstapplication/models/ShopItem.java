package com.example.firstapplication.models;

/**
 * POJO representing a single redeemable shop reward.
 */
public class ShopItem {

    private final int id;
    private final String name;
    private final String icon;
    private final int xpCost;

    public ShopItem(int id, String name, String icon, int xpCost) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.xpCost = xpCost;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public int getXpCost() {
        return xpCost;
    }
}
