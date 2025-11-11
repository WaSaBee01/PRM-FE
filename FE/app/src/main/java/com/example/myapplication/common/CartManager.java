package com.example.myapplication.common;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.myapplication.models.CartItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.*;

public class CartManager {
    private static final String PREF = "cart_pref";
    private static final String KEY_CART = "cart_items";

    private static CartManager INSTANCE;
    private final SharedPreferences sp;
    private final Gson gson = new Gson();
    private final Type listType = new TypeToken<ArrayList<CartItem>>(){}.getType();

    private CartManager(Context ctx) {
        sp = ctx.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public static synchronized CartManager get(Context ctx){
        if (INSTANCE == null) INSTANCE = new CartManager(ctx);
        return INSTANCE;
    }

    public List<CartItem> getItems() {
        String json = sp.getString(KEY_CART, "[]");
        List<CartItem> items = gson.fromJson(json, listType);
        return (items != null) ? items : new ArrayList<>();
    }

    private void save(List<CartItem> items){
        sp.edit().putString(KEY_CART, gson.toJson(items)).apply();
    }

    public void add(String productId, String name, String imageUrl, double price, int qty){
        List<CartItem> items = getItems();
        for (CartItem it : items){
            if (it.getProductId().equals(productId)){
                it.setQty(it.getQty() + qty);
                save(items);
                return;
            }
        }
        items.add(new CartItem(productId, name, imageUrl, price, qty));
        save(items);
    }

    public void updateQty(String productId, int newQty){
        List<CartItem> items = getItems();
        for (CartItem it : items){
            if (it.getProductId().equals(productId)){
                it.setQty(newQty);
                break;
            }
        }
        save(items);
    }

    public void remove(String productId){
        List<CartItem> items = getItems();
        items.removeIf(it -> it.getProductId().equals(productId));
        save(items);
    }

    public void clear(){
        save(new ArrayList<>());
    }

    public double getItemsPrice(){
        double sum = 0;
        for (CartItem it : getItems()) sum += it.getLineTotal();
        return sum;
    }
}
