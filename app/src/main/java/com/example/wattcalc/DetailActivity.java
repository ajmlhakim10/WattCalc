package com.example.wattcalc;

import android.content.Intent;
import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private TextView textDetailMonth;
    private TextView textDetailKwh;
    private TextView textDetailTotal;
    private TextView textDetailRebate;
    private TextView textDetailFinal;

    private DatabaseHelper databaseHelper;
    private long billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        databaseHelper = new DatabaseHelper(this);

        textDetailMonth = findViewById(R.id.textDetailMonth);
        textDetailKwh = findViewById(R.id.textDetailKwh);
        textDetailTotal = findViewById(R.id.textDetailTotal);
        textDetailRebate = findViewById(R.id.textDetailRebate);
        textDetailFinal = findViewById(R.id.textDetailFinal);

        Button buttonEdit = findViewById(R.id.buttonEdit);
        Button buttonDelete = findViewById(R.id.buttonDelete);
        Button buttonBack = findViewById(R.id.buttonBackDetails);

        billId = getIntent().getLongExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this,
                    "Invalid bill record",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        buttonEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DetailActivity.this,
                    EditBillActivity.class);

            intent.putExtra("BILL_ID", billId);

            startActivity(intent);
        });

        buttonDelete.setOnClickListener(v -> confirmDelete());

        buttonBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (billId != -1) {
            loadBillDetails();
        }
    }

    private void loadBillDetails() {

        try (Cursor cursor =
                     databaseHelper.getBillById(billId)) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_MONTH));

                int kwh = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_KWH));

                double total = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_TOTAL));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_REBATE));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_FINAL));

                textDetailMonth.setText(month);
                textDetailKwh.setText(kwh + " kWh");

                textDetailTotal.setText(
                        String.format(Locale.getDefault(),
                                "RM %.2f", total));

                textDetailRebate.setText(rebate + "%");

                textDetailFinal.setText(
                        String.format(Locale.getDefault(),
                                "RM %.2f", finalCost));

            } else {
                Toast.makeText(this,
                        "Bill record not found",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void confirmDelete() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Electricity Bill")
                .setMessage(
                        "Are you sure you want to delete this record?")
                .setPositiveButton("DELETE",
                        (dialog, which) -> {

                            boolean deleted =
                                    databaseHelper.deleteBill(billId);

                            if (deleted) {

                                Toast.makeText(this,
                                        "Bill deleted successfully",
                                        Toast.LENGTH_SHORT).show();

                                finish();

                            } else {

                                Toast.makeText(this,
                                        "Failed to delete bill",
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                .setNegativeButton("CANCEL",
                        (dialog, which) -> dialog.dismiss())
                .show();
    }
}
