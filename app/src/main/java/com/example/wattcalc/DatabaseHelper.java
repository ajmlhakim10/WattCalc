package com.example.wattcalc;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WattCalc.db";
    private static final int DATABASE_VERSION = 1;

    // Table name
    public static final String TABLE_BILLS = "electricity_bills";

    // Column names
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_KWH = "kwh";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable =
                "CREATE TABLE " + TABLE_BILLS + " (" +
                        COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_MONTH + " TEXT NOT NULL, " +
                        COL_KWH + " INTEGER NOT NULL, " +
                        COL_TOTAL + " REAL NOT NULL, " +
                        COL_REBATE + " INTEGER NOT NULL, " +
                        COL_FINAL + " REAL NOT NULL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    public boolean insertBill(
            String month,
            int kwh,
            double totalCharges,
            int rebate,
            double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_KWH, kwh);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        long result = db.insert(
                TABLE_BILLS,
                null,
                values);

        return result != -1;
    }

    public Cursor getAllBills() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS +
                        " ORDER BY " + COL_ID + " DESC",
                null);
    }

    public Cursor getBillById(long id) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_BILLS +
                        " WHERE " + COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public boolean updateBill(
            long id,
            String month,
            int kwh,
            double totalCharges,
            int rebate,
            double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_KWH, kwh);
        values.put(COL_TOTAL, totalCharges);
        values.put(COL_REBATE, rebate);
        values.put(COL_FINAL, finalCost);

        int rowsAffected = db.update(
                TABLE_BILLS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)});

        return rowsAffected > 0;
    }

    public boolean deleteBill(long id) {

        SQLiteDatabase db = getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE_BILLS,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)});

        return rowsDeleted > 0;
    }
}
