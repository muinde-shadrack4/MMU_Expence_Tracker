package com.mmu.expensetracker.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.mmu.expensetracker.model.Budget;
import com.mmu.expensetracker.model.Transaction;

import java.util.ArrayList;
import java.util.List;

public class Databasehelper extends SQLiteOpenHelper {

    // ─── Database Info ───────────────────────────────────────────────────────
    private static final String DATABASE_NAME = "expense_tracker.db";
    private static final int DATABASE_VERSION = 1;

    // ─── Transactions Table ──────────────────────────────────────────────────
    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_CATEGORY = "category";
    public static final String COL_TYPE = "type";
    public static final String COL_DATE = "date";
    public static final String COL_IS_RECURRING = "is_recurring";
    public static final String COL_FREQUENCY = "frequency";
    public static final String COL_FIREBASE_KEY = "firebase_key";
    public static final String COL_SYNCED = "synced";

    // ─── Budgets Table ───────────────────────────────────────────────────────
    public static final String TABLE_BUDGETS = "budgets";
    public static final String COL_BUDGET_ID = "id";
    public static final String COL_BUDGET_CATEGORY = "category";
    public static final String COL_BUDGET_LIMIT = "monthly_limit";
    public static final String COL_BUDGET_MONTH = "month";
    public static final String COL_BUDGET_YEAR = "year";

    // ─── CREATE Statements ───────────────────────────────────────────────────
    private static final String CREATE_TRANSACTIONS_TABLE =
            "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                    COL_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TITLE       + " TEXT NOT NULL, " +
                    COL_AMOUNT      + " REAL NOT NULL, " +
                    COL_CATEGORY    + " TEXT NOT NULL, " +
                    COL_TYPE        + " TEXT NOT NULL, " +
                    COL_DATE        + " TEXT NOT NULL, " +
                    COL_IS_RECURRING + " INTEGER DEFAULT 0, " +
                    COL_FREQUENCY   + " TEXT DEFAULT 'none', " +
                    COL_FIREBASE_KEY + " TEXT, " +
                    COL_SYNCED      + " INTEGER DEFAULT 0" +
                    ");";

    private static final String CREATE_BUDGETS_TABLE =
            "CREATE TABLE " + TABLE_BUDGETS + " (" +
                    COL_BUDGET_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_BUDGET_CATEGORY + " TEXT NOT NULL, " +
                    COL_BUDGET_LIMIT    + " REAL NOT NULL, " +
                    COL_BUDGET_MONTH    + " INTEGER NOT NULL, " +
                    COL_BUDGET_YEAR     + " INTEGER NOT NULL" +
                    ");";

    // Singleton instance
    private static Databasehelper instance;

    public static synchronized Databasehelper getInstance(Context context) {
        if (instance == null) {
            instance = new Databasehelper(context.getApplicationContext());
        }
        return instance;
    }

    private Databasehelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TRANSACTIONS_TABLE);
        db.execSQL(CREATE_BUDGETS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGETS);
        onCreate(db);
    }

    // =========================================================================
    // TRANSACTION CRUD
    // =========================================================================

    /** Insert a new transaction. Returns the new row ID, or -1 on error. */
    public long addTransaction(Transaction t) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, t.getTitle());
        values.put(COL_AMOUNT, t.getAmount());
        values.put(COL_CATEGORY, t.getCategory());
        values.put(COL_TYPE, t.getType());
        values.put(COL_DATE, t.getDate());
        values.put(COL_IS_RECURRING, t.getIsRecurring());
        values.put(COL_FREQUENCY, t.getFrequency());
        values.put(COL_FIREBASE_KEY, t.getFirebaseKey());
        values.put(COL_SYNCED, t.getSynced());
        long id = db.insert(TABLE_TRANSACTIONS, null, values);
        db.close();
        return id;
    }

    /** Get all transactions ordered by date descending. */
    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS + " ORDER BY " + COL_DATE + " DESC", null);
        if (cursor.moveToFirst()) {
            do { list.add(cursorToTransaction(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    /** Get transactions for a specific month/year. */
    public List<Transaction> getTransactionsByMonth(int month, int year) {
        List<Transaction> list = new ArrayList<>();
        String monthStr = String.format("%04d-%02d", year, month);
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COL_DATE + " LIKE '" + monthStr + "%'" +
                        " ORDER BY " + COL_DATE + " DESC", null);
        if (cursor.moveToFirst()) {
            do { list.add(cursorToTransaction(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    /** Get only income transactions for a month. */
    public List<Transaction> getIncomeByMonth(int month, int year) {
        return getByTypeAndMonth("income", month, year);
    }

    /** Get only expense transactions for a month. */
    public List<Transaction> getExpensesByMonth(int month, int year) {
        return getByTypeAndMonth("expense", month, year);
    }

    private List<Transaction> getByTypeAndMonth(String type, int month, int year) {
        List<Transaction> list = new ArrayList<>();
        String monthStr = String.format("%04d-%02d", year, month);
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COL_TYPE + " = '" + type + "'" +
                        " AND " + COL_DATE + " LIKE '" + monthStr + "%'" +
                        " ORDER BY " + COL_DATE + " DESC", null);
        if (cursor.moveToFirst()) {
            do { list.add(cursorToTransaction(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    /** Sum of all income in a month. */
    public double getTotalIncomeForMonth(int month, int year) {
        return sumForMonth("income", month, year);
    }

    /** Sum of all expenses in a month. */
    public double getTotalExpensesForMonth(int month, int year) {
        return sumForMonth("expense", month, year);
    }

    private double sumForMonth(String type, int month, int year) {
        String monthStr = String.format("%04d-%02d", year, month);
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COL_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COL_TYPE + " = '" + type + "'" +
                        " AND " + COL_DATE + " LIKE '" + monthStr + "%'", null);
        double sum = 0;
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            sum = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return sum;
    }

    /** Sum expenses by category for a given month. */
    public double getExpensesByCategoryAndMonth(String category, int month, int year) {
        String monthStr = String.format("%04d-%02d", year, month);
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(" + COL_AMOUNT + ") FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COL_TYPE + " = 'expense'" +
                        " AND " + COL_CATEGORY + " = '" + category + "'" +
                        " AND " + COL_DATE + " LIKE '" + monthStr + "%'", null);
        double sum = 0;
        if (cursor.moveToFirst() && !cursor.isNull(0)) {
            sum = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return sum;
    }

    /** Get recent N transactions. */
    public List<Transaction> getRecentTransactions(int limit) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS +
                        " ORDER BY " + COL_DATE + " DESC LIMIT " + limit, null);
        if (cursor.moveToFirst()) {
            do { list.add(cursorToTransaction(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    /** Get all recurring transactions. */
    public List<Transaction> getRecurringTransactions() {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS +
                        " WHERE " + COL_IS_RECURRING + " = 1" +
                        " ORDER BY " + COL_DATE + " DESC", null);
        if (cursor.moveToFirst()) {
            do { list.add(cursorToTransaction(cursor)); } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    /** Update an existing transaction. */
    public int updateTransaction(Transaction t) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, t.getTitle());
        values.put(COL_AMOUNT, t.getAmount());
        values.put(COL_CATEGORY, t.getCategory());
        values.put(COL_TYPE, t.getType());
        values.put(COL_DATE, t.getDate());
        values.put(COL_IS_RECURRING, t.getIsRecurring());
        values.put(COL_FREQUENCY, t.getFrequency());
        values.put(COL_FIREBASE_KEY, t.getFirebaseKey());
        values.put(COL_SYNCED, t.getSynced());
        int rows = db.update(TABLE_TRANSACTIONS, values,
                COL_ID + " = ?", new String[]{String.valueOf(t.getId())});
        db.close();
        return rows;
    }

    /** Delete a transaction by ID. */
    public void deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TRANSACTIONS, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    /** Map a Cursor row to a Transaction object. */
    private Transaction cursorToTransaction(Cursor cursor) {
        return new Transaction(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_AMOUNT)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_RECURRING)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_FREQUENCY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_FIREBASE_KEY)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_SYNCED))
        );
    }

    // =========================================================================
    // BUDGET CRUD
    // =========================================================================

    /** Insert or update a budget for a category/month/year. */
    public long setBudget(Budget b) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Check if a budget already exists for this category/month/year
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_BUDGET_ID + " FROM " + TABLE_BUDGETS +
                        " WHERE " + COL_BUDGET_CATEGORY + " = '" + b.getCategory() + "'" +
                        " AND " + COL_BUDGET_MONTH + " = " + b.getMonth() +
                        " AND " + COL_BUDGET_YEAR + " = " + b.getYear(), null);

        ContentValues values = new ContentValues();
        values.put(COL_BUDGET_CATEGORY, b.getCategory());
        values.put(COL_BUDGET_LIMIT, b.getMonthlyLimit());
        values.put(COL_BUDGET_MONTH, b.getMonth());
        values.put(COL_BUDGET_YEAR, b.getYear());

        long result;
        if (cursor.moveToFirst()) {
            int existingId = cursor.getInt(0);
            result = db.update(TABLE_BUDGETS, values,
                    COL_BUDGET_ID + " = ?", new String[]{String.valueOf(existingId)});
        } else {
            result = db.insert(TABLE_BUDGETS, null, values);
        }
        cursor.close();
        db.close();
        return result;
    }

    /** Get budget for a specific category and month. Returns null if not set. */
    public Budget getBudget(String category, int month, int year) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BUDGETS +
                        " WHERE " + COL_BUDGET_CATEGORY + " = '" + category + "'" +
                        " AND " + COL_BUDGET_MONTH + " = " + month +
                        " AND " + COL_BUDGET_YEAR + " = " + year, null);
        Budget budget = null;
        if (cursor.moveToFirst()) {
            budget = new Budget(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_BUDGET_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_BUDGET_CATEGORY)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(COL_BUDGET_LIMIT)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_BUDGET_MONTH)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(COL_BUDGET_YEAR))
            );
        }
        cursor.close();
        db.close();
        return budget;
    }

    /** Get all budgets for a month. */
    public List<Budget> getBudgetsForMonth(int month, int year) {
        List<Budget> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_BUDGETS +
                        " WHERE " + COL_BUDGET_MONTH + " = " + month +
                        " AND " + COL_BUDGET_YEAR + " = " + year, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new Budget(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_BUDGET_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_BUDGET_CATEGORY)),
                        cursor.getDouble(cursor.getColumnIndexOrThrow(COL_BUDGET_LIMIT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_BUDGET_MONTH)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_BUDGET_YEAR))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
}