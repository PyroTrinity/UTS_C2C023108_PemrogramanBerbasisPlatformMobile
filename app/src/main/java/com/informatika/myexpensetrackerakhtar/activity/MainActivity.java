package com.informatika.myexpensetrackerakhtar.activity;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.informatika.myexpensetrackerakhtar.R;
import com.informatika.myexpensetrackerakhtar.adapter.TransactionAdapter;
import com.informatika.myexpensetrackerakhtar.helper.SharedPreferencesHelper;
import com.informatika.myexpensetrackerakhtar.model.Transaction;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;
    private ArrayList<Transaction> transactionList;
    private SharedPreferencesHelper sharedPreferencesHelper;
    private TextView tvTotalExpense, tvEmptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        sharedPreferencesHelper = new SharedPreferencesHelper(this);
        rvTransactions = findViewById(R.id.rv_transactions);
        tvTotalExpense = findViewById(R.id.tv_total_expense);
        tvEmptyView = findViewById(R.id.tv_empty_view);

        FloatingActionButton fab = findViewById(R.id.fab_add_transaction);
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, AddEditTransactionActivity.class);
            startActivity(intent);
        });

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void setupRecyclerView() {
        transactionList = new ArrayList<>();
        adapter = new TransactionAdapter(transactionList, new TransactionAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(int position) {
                Transaction transaction = transactionList.get(position);
                Intent intent = new Intent(MainActivity.this, AddEditTransactionActivity.class);
                intent.putExtra("TRANSACTION_DATA", transaction);
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(int position) {
                showDeleteConfirmationDialog(position);
            }
        });
        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        rvTransactions.setAdapter(adapter);
    }

    private void loadData() {
        transactionList.clear();
        transactionList.addAll(sharedPreferencesHelper.getTransactions());
        // Sort by ID (timestamp) descending to show newest first
        Collections.sort(transactionList, (t1, t2) -> Long.compare(t2.getId(), t1.getId()));
        adapter.notifyDataSetChanged();

        updateTotalExpense();
        checkIfEmpty();
    }

    private void updateTotalExpense() {
        double total = 0;
        for (Transaction t : transactionList) {
            total += t.getAmount();
        }

        Locale localeID = new Locale("in", "ID");
        NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(localeID);
        tvTotalExpense.setText(currencyFormatter.format(total));
    }

    private void checkIfEmpty() {
        if (transactionList.isEmpty()) {
            rvTransactions.setVisibility(View.GONE);
            tvEmptyView.setVisibility(View.VISIBLE);
        } else {
            rvTransactions.setVisibility(View.VISIBLE);
            tvEmptyView.setVisibility(View.GONE);
        }
    }

    private void showDeleteConfirmationDialog(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Transaksi")
                .setMessage("Apakah Anda yakin ingin menghapus transaksi ini?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    deleteTransaction(position);
                })
                .setNegativeButton("Tidak", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void deleteTransaction(int position) {
        transactionList.remove(position);
        sharedPreferencesHelper.saveTransactions(transactionList);
        loadData(); // Reload data to re-render UI
        Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show();
    }
}