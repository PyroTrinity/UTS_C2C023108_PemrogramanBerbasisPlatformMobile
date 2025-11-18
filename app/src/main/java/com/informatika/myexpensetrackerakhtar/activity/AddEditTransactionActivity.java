package com.informatika.myexpensetrackerakhtar.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import com.informatika.myexpensetrackerakhtar.R;
import com.informatika.myexpensetrackerakhtar.helper.SharedPreferencesHelper;
import com.informatika.myexpensetrackerakhtar.model.Transaction;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class AddEditTransactionActivity extends AppCompatActivity {

    private TextInputEditText etName, etAmount, etCategory;
    private Button btnDatePicker, btnSave;
    private SharedPreferencesHelper sharedPreferencesHelper;
    private boolean isEditMode = false;
    private Transaction existingTransaction;
    private Calendar myCalendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_transaction);

        Toolbar toolbar = findViewById(R.id.toolbar_add_edit);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        sharedPreferencesHelper = new SharedPreferencesHelper(this);
        etName = findViewById(R.id.et_name);
        etAmount = findViewById(R.id.et_amount);
        etCategory = findViewById(R.id.et_category);
        btnDatePicker = findViewById(R.id.btn_date_picker);
        btnSave = findViewById(R.id.btn_save);
        myCalendar = Calendar.getInstance();

        if (getIntent().hasExtra("TRANSACTION_DATA")) {
            isEditMode = true;
            existingTransaction = (Transaction) getIntent().getSerializableExtra("TRANSACTION_DATA");
            getSupportActionBar().setTitle("Edit Pengeluaran");
            populateFields();
        } else {
            getSupportActionBar().setTitle("Tambah Pengeluaran");
            updateDateLabel(); // Set today's date for new transaction
        }

        DatePickerDialog.OnDateSetListener date = (view, year, monthOfYear, dayOfMonth) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, monthOfYear);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateLabel();
        };

        btnDatePicker.setOnClickListener(v -> new DatePickerDialog(AddEditTransactionActivity.this, date,
                myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                myCalendar.get(Calendar.DAY_OF_MONTH)).show());

        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void populateFields() {
        if (existingTransaction != null) {
            etName.setText(existingTransaction.getName());
            etAmount.setText(String.valueOf(existingTransaction.getAmount()));
            etCategory.setText(existingTransaction.getCategory());
            btnDatePicker.setText(existingTransaction.getDate());
            // Parse date string to set calendar
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
                myCalendar.setTime(sdf.parse(existingTransaction.getDate()));
            } catch (Exception e) {
                // Keep calendar as today if parsing fails
            }
        }
    }

    private void updateDateLabel() {
        String myFormat = "dd-MM-yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        btnDatePicker.setText(sdf.format(myCalendar.getTime()));
    }

    private void saveTransaction() {
        String name = etName.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String date = btnDatePicker.getText().toString();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(amountStr) || TextUtils.isEmpty(category)) {
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Nominal tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<Transaction> transactions = sharedPreferencesHelper.getTransactions();

        if (isEditMode) {
            // Find existing transaction and update it
            for (int i = 0; i < transactions.size(); i++) {
                if (transactions.get(i).getId() == existingTransaction.getId()) {
                    Transaction updatedTransaction = transactions.get(i);
                    updatedTransaction.setName(name);
                    updatedTransaction.setAmount(amount);
                    updatedTransaction.setCategory(category);
                    updatedTransaction.setDate(date);
                    transactions.set(i, updatedTransaction);
                    break;
                }
            }
            Toast.makeText(this, "Data berhasil diperbarui", Toast.LENGTH_SHORT).show();
        } else {
            // Add new transaction
            long id = System.currentTimeMillis(); // Use timestamp as unique ID
            Transaction newTransaction = new Transaction(id, name, amount, category, date);
            transactions.add(newTransaction);
            Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show();
        }

        sharedPreferencesHelper.saveTransactions(transactions);
        finish(); // Go back to MainActivity
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
