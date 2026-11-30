
package com.example.wattcalc;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class EditBillActivity extends AppCompatActivity {

    private Spinner spinnerEditMonth;
    private EditText editTextEditKwh;
    private SeekBar seekBarEditRebate;
    private TextView textEditRebate;

    private DatabaseHelper databaseHelper;
    private long billId;

    private final String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        databaseHelper = new DatabaseHelper(this);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        editTextEditKwh = findViewById(R.id.editTextEditKwh);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        textEditRebate = findViewById(R.id.textEditRebate);

        Button buttonUpdate = findViewById(R.id.buttonUpdateBill);
        Button buttonCancel = findViewById(R.id.buttonCancelEdit);

        billId = getIntent().getLongExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this,
                    "Invalid bill record",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerEditMonth.setAdapter(adapter);

        // Set up Rebate SeekBar
        seekBarEditRebate.setMax(5);

        seekBarEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {
                        textEditRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        loadExistingBill();

        buttonUpdate.setOnClickListener(v -> updateBill());

        buttonCancel.setOnClickListener(v -> finish());
    }

    private void loadExistingBill() {

        try (Cursor cursor = databaseHelper.getBillById(billId)) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_MONTH));

                int kwh = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_KWH));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_REBATE));

                for (int i = 0; i < months.length; i++) {
                    if (months[i].equals(month)) {
                        spinnerEditMonth.setSelection(i);
                        break;
                    }
                }

                editTextEditKwh.setText(String.valueOf(kwh));
                seekBarEditRebate.setProgress(rebate);

            } else {
                Toast.makeText(this,
                        "Bill record not found",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void updateBill() {

        String kwhInput =
                editTextEditKwh.getText().toString().trim();

        if (kwhInput.isEmpty()) {
            editTextEditKwh.setError(
                    "Please enter electricity consumption");
            return;
        }

        int kwh;

        try {
            kwh = Integer.parseInt(kwhInput);
        } catch (NumberFormatException e) {
            editTextEditKwh.setError("Invalid number");
            return;
        }

        if (kwh < 1 || kwh > 1000) {
            editTextEditKwh.setError(
                    "Consumption must be 1–1000 kWh");
            return;
        }

        String month =
                spinnerEditMonth.getSelectedItem().toString();

        int rebate = seekBarEditRebate.getProgress();

        double totalCharges;

        if (kwh <= 200) {

            totalCharges = kwh * 0.218;

        } else if (kwh <= 300) {

            totalCharges =
                    (200 * 0.218) +
                            ((kwh - 200) * 0.334);

        } else if (kwh <= 600) {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            ((kwh - 300) * 0.516);

        } else {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            (300 * 0.516) +
                            ((kwh - 600) * 0.546);
        }

        double finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        boolean updated = databaseHelper.updateBill(
                billId,
                month,
                kwh,
                totalCharges,
                rebate,
                finalCost);

        if (updated) {

            Toast.makeText(this,
                    "Bill updated successfully!",
                    Toast.LENGTH_LONG).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Failed to update bill",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
