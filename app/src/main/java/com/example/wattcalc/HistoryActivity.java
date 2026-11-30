package com.example.wattcalc;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView textViewEmpty;
    private Button buttonBack;

    private DatabaseHelper databaseHelper;

    private ArrayList<String> billList;
    private ArrayList<Long> billIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        buttonBack = findViewById(R.id.buttonBack);

        databaseHelper = new DatabaseHelper(this);

        billList = new ArrayList<>();
        billIds = new ArrayList<>();

        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    long billId = billIds.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            DetailActivity.class);

                    intent.putExtra("BILL_ID", billId);

                    startActivity(intent);
                });

        buttonBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billList.clear();
        billIds.clear();

        try (Cursor cursor = databaseHelper.getAllBills()) {

            int idIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_ID);

            int monthIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_MONTH);

            int finalIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_FINAL);

            while (cursor.moveToNext()) {

                long id = cursor.getLong(idIndex);
                String month = cursor.getString(monthIndex);
                double finalCost = cursor.getDouble(finalIndex);

                billIds.add(id);

                String item = month + "\n" +
                        String.format(
                                Locale.getDefault(),
                                "RM %.2f",
                                finalCost);

                billList.add(item);
            }
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        billList);

        listViewBills.setAdapter(adapter);

        if (billList.isEmpty()) {
            textViewEmpty.setVisibility(View.VISIBLE);
        } else {
            textViewEmpty.setVisibility(View.GONE);
        }
    }
}
