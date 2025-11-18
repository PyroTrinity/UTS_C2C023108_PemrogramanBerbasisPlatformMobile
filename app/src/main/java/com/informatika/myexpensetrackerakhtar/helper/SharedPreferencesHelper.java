package com.informatika.myexpensetrackerakhtar.helper;

import android.content.Context;
import android.content.SharedPreferences;

import com.informatika.myexpensetrackerakhtar.model.Transaction;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SharedPreferencesHelper {

    private static final String PREF_NAME = "MyExpenseTrackerPrefs";
    private static final String KEY_TRANSACTIONS = "transactions";
    private SharedPreferences sharedPreferences;
    private Gson gson;

    public SharedPreferencesHelper(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveTransactions(List<Transaction> transactions) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String json = gson.toJson(transactions);
        editor.putString(KEY_TRANSACTIONS, json);
        editor.apply();
    }

    public ArrayList<Transaction> getTransactions() {
        String json = sharedPreferences.getString(KEY_TRANSACTIONS, null);
        if (json == null) {
            return new ArrayList<>(); // Return empty list if no data
        }
        Type type = new TypeToken<ArrayList<Transaction>>() {}.getType();
        return gson.fromJson(json, type);
    }
}
