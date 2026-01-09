package com.example.dinesphere;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "dinesphere.db";
    private static final int DATABASE_VERSION = 3; // Incremented version

    // User Table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_FULL_NAME = "full_name";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";

    // Orders Table
    private static final String TABLE_ORDERS = "orders";
    private static final String COLUMN_ORDER_ID = "order_id";
    private static final String COLUMN_ORDER_DATE = "order_date";
    private static final String COLUMN_ORDER_TOTAL = "order_total";
    private static final String COLUMN_ORDER_TYPE = "order_type"; // Dine-in or Delivery

    // Order Items Table
    private static final String TABLE_ORDER_ITEMS = "order_items";
    private static final String COLUMN_ORDER_ITEM_ID = "item_id";
    private static final String COLUMN_FK_ORDER_ID = "fk_order_id";
    private static final String COLUMN_FOOD_NAME = "food_name";
    private static final String COLUMN_QUANTITY = "quantity";
    private static final String COLUMN_PRICE = "price";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "(" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + COLUMN_FULL_NAME + " TEXT," + COLUMN_EMAIL + " TEXT UNIQUE," + COLUMN_PASSWORD + " TEXT)";
        String CREATE_ORDERS_TABLE = "CREATE TABLE " + TABLE_ORDERS + "(" + COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + COLUMN_ORDER_DATE + " TEXT DEFAULT CURRENT_TIMESTAMP," + COLUMN_ORDER_TOTAL + " REAL," + COLUMN_ORDER_TYPE + " TEXT)";
        String CREATE_ORDER_ITEMS_TABLE = "CREATE TABLE " + TABLE_ORDER_ITEMS + "(" + COLUMN_ORDER_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + COLUMN_FK_ORDER_ID + " INTEGER," + COLUMN_FOOD_NAME + " TEXT," + COLUMN_QUANTITY + " INTEGER," + COLUMN_PRICE + " REAL)";
        
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_ORDERS_TABLE);
        db.execSQL(CREATE_ORDER_ITEMS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        onCreate(db);
    }

    // --- User Methods (Corrected) ---
    public boolean addUser(String fullName, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULL_NAME, fullName);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password); // In a real app, hash this!
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID};
        String selection = COLUMN_EMAIL + "=?" + " AND " + COLUMN_PASSWORD + "=?";
        String[] selectionArgs = {email, password};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    // --- Order Methods (New) ---
    public long addOrder(List<CartItem> items, double total, String orderType) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues orderValues = new ContentValues();
        orderValues.put(COLUMN_ORDER_TOTAL, total);
        orderValues.put(COLUMN_ORDER_TYPE, orderType);
        long orderId = db.insert(TABLE_ORDERS, null, orderValues);

        if (orderId != -1) {
            for (CartItem item : items) {
                ContentValues itemValues = new ContentValues();
                itemValues.put(COLUMN_FK_ORDER_ID, orderId);
                itemValues.put(COLUMN_FOOD_NAME, item.getFood().getName());
                itemValues.put(COLUMN_QUANTITY, item.getQuantity());
                itemValues.put(COLUMN_PRICE, item.getFood().getPrice());
                db.insert(TABLE_ORDER_ITEMS, null, itemValues);
            }
        }
        return orderId;
    }
}
