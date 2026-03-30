package com.mmu.expensetracker.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mmu.expensetracker.R;
import com.mmu.expensetracker.adapter.Transactionadapter;
import com.mmu.expensetracker.database.Databasehelper;
import com.mmu.expensetracker.model.Budget;
import com.mmu.expensetracker.model.Transaction;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView tvBalance, tvIncome, tvExpenses, tvBudgetAlert;
    private RecyclerView rvRecentTransactions;
    private Transactionadapter adapter;
    private Databasehelper db;

    // Auto-refresh handler
    private Handler refreshHandler;
    private Runnable refreshRunnable;
    private static final int REFRESH_INTERVAL = 3000; // refresh every 3 seconds

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = Databasehelper.getInstance(requireContext());

        tvBalance = view.findViewById(R.id.tv_balance);
        tvIncome = view.findViewById(R.id.tv_income);
        tvExpenses = view.findViewById(R.id.tv_expenses);
        tvBudgetAlert = view.findViewById(R.id.tv_budget_alert);
        rvRecentTransactions = view.findViewById(R.id.rv_recent_transactions);

        rvRecentTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        List<Transaction> recent = db.getRecentTransactions(5);
        adapter = new Transactionadapter(getContext(), recent);
        rvRecentTransactions.setAdapter(adapter);

        // Setup auto-refresh
        refreshHandler = new Handler(Looper.getMainLooper());
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                loadDashboard();
                refreshHandler.postDelayed(this, REFRESH_INTERVAL);
            }
        };

        loadDashboard();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh immediately when screen is visible
        loadDashboard();
        // Start auto-refresh
        refreshHandler.postDelayed(refreshRunnable, REFRESH_INTERVAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        // Stop auto-refresh when screen is not visible
        refreshHandler.removeCallbacks(refreshRunnable);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up handler
        if (refreshHandler != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }
    }

    public void loadDashboard() {
        if (getContext() == null) return;

        Calendar cal = Calendar.getInstance();
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);

        double income = db.getTotalIncomeForMonth(month, year);
        double expenses = db.getTotalExpensesForMonth(month, year);
        double balance = income - expenses;

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
        nf.setMaximumFractionDigits(0);

        tvBalance.setText("KES " + nf.format(balance));
        tvIncome.setText("+" + nf.format(income));
        tvExpenses.setText("-" + nf.format(expenses));

        // Refresh recent transactions list
        if (adapter != null) {
            adapter.updateList(db.getRecentTransactions(5));
        }

        // Budget alert check
        checkBudgetAlerts(month, year);
    }

    private void checkBudgetAlerts(int month, int year) {
        String[] categories = getResources().getStringArray(R.array.expense_categories);
        StringBuilder alertMsg = new StringBuilder();

        for (String category : categories) {
            Budget budget = db.getBudget(category, month, year);
            if (budget == null) continue;

            double spent = db.getExpensesByCategoryAndMonth(category, month, year);
            double percent = spent / budget.getMonthlyLimit();

            if (percent >= 1.0) {
                alertMsg.append("⚠️ ").append(category)
                        .append(" budget exceeded!\n");
            } else if (percent >= 0.8) {
                alertMsg.append("🔔 ").append(category)
                        .append(" at ").append((int) (percent * 100)).append("% of budget\n");
            }
        }

        if (alertMsg.length() > 0) {
            tvBudgetAlert.setVisibility(View.VISIBLE);
            tvBudgetAlert.setText(alertMsg.toString().trim());
        } else {
            tvBudgetAlert.setVisibility(View.GONE);
        }
    }
}