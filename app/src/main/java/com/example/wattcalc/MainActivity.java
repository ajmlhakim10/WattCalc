package com.example.wattcalc;


import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText editTextKwh;
    private SeekBar seekBarRebate;

    private TextView textViewRebate;
    private TextView textViewTotal;
    private TextView textViewFinalCost;

    private Button buttonCalculate;
    private Button buttonSave;
    private Button buttonHistory;
    private Button buttonAbout;

    private double totalCharges = 0;
    private double finalCost = 0;

    private boolean isCalculated = false;

    private DatabaseHelper databaseHelper;

    private String calculatedMonth = "";
    private int calculatedKwh = 0;
    private int calculatedRebate = 0;

    private final String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO);

        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextKwh = findViewById(R.id.editTextKwh);
        seekBarRebate = findViewById(R.id.seekBarRebate);

        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotal = findViewById(R.id.textViewTotal);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);

        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonHistory = findViewById(R.id.buttonHistory);
        buttonAbout = findViewById(R.id.buttonAbout);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        months);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setMax(5);

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        textViewRebate.setText(progress + "%");
                        isCalculated = false;
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        buttonCalculate.setOnClickListener(v ->
                calculateBill());


        buttonSave.setOnClickListener(v -> saveBill());

        buttonHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class);

            startActivity(intent);
        });

        buttonAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class);

            startActivity(intent);
        });
    }

    private void calculateBill() {

        String kwhInput =
                editTextKwh.getText().toString().trim();

        if (kwhInput.isEmpty()) {

            editTextKwh.setError(
                    "Please enter electricity consumption");
            editTextKwh.requestFocus();
            return;
        }

        int kwh;

        try {
            kwh = Integer.parseInt(kwhInput);
        } catch (NumberFormatException e) {

            editTextKwh.setError(
                    "Please enter a valid number");
            return;
        }

        if (kwh < 1 || kwh > 1000) {

            editTextKwh.setError(
                    "Consumption must be between 1 and 1000 kWh");
            editTextKwh.requestFocus();
            return;
        }

        int rebate = seekBarRebate.getProgress();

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

        finalCost = totalCharges -
                (totalCharges * rebate / 100.0);

        textViewTotal.setText(
                String.format(
                        Locale.getDefault(),
                        "RM %.2f",
                        totalCharges));

        textViewFinalCost.setText(
                String.format(
                        Locale.getDefault(),
                        "RM %.2f",
                        finalCost));

        isCalculated = true;

        calculatedMonth = spinnerMonth.getSelectedItem().toString();
        calculatedKwh = kwh;
        calculatedRebate = rebate;

        Toast.makeText(this,
                "Bill calculated successfully",
                Toast.LENGTH_SHORT).show();
    }

    private void saveBill() {

        if (!isCalculated) {
            Toast.makeText(this,
                    "Please calculate the bill first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String currentMonth =
                spinnerMonth.getSelectedItem().toString();

        String currentKwh =
                editTextKwh.getText().toString().trim();

        int currentRebate = seekBarRebate.getProgress();

        if (!currentMonth.equals(calculatedMonth)
                || !currentKwh.equals(
                String.valueOf(calculatedKwh))
                || currentRebate != calculatedRebate) {

            isCalculated = false;

            Toast.makeText(this,
                    "Inputs changed. Please calculate again.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        boolean inserted = databaseHelper.insertBill(
                calculatedMonth,
                calculatedKwh,
                totalCharges,
                calculatedRebate,
                finalCost);

        if (inserted) {

            Toast.makeText(this,
                    "Electricity bill saved successfully!",
                    Toast.LENGTH_LONG).show();

            isCalculated = false;

        } else {

            Toast.makeText(this,
                    "Failed to save electricity bill",
                    Toast.LENGTH_LONG).show();
        }
    }
}
