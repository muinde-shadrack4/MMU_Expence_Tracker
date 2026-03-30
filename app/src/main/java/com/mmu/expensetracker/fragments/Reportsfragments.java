package com.mmu.expensetracker.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.mmu.expensetracker.R;
import com.mmu.expensetracker.database.Databasehelper;
import com.mmu.expensetracker.model.Budget;
import com.mmu.expensetracker.views.BarChartView;
import com.mmu.expensetracker.views.PieChartView;
import com.mmu.expensetracker.views.PieChartView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class Reportsfragments extends Fragment {

    private BarChartView barChartView;
    private PieChartView PieChartView;
    private TextView tvTotalIncome, tvTotalExpenses, tvSavingsRate;
    private LinearLayout layoutBudgetProgress;
    private MaterialButtonToggleGroup togglePeriod;

    private Databasehelper db;
    private int currentMonth, currentYear;

    private static final int[] CATEGORY_COLORS = {
            Color.parseColor("#1D9E75"),
            Color.parseColor("#378ADD"),
            Color.parseColor("#EF9F27"),
            Color.parseColor("#D4537E"),
            Color.parseColor("#9F77DD"),
            Color.parseColor("#D85A30"),
            Color.parseColor("#5DCAA5"),
            Color.parseColor("#FA7543")
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_report, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = Databasehelper.getInstance(requireContext());

        barChartView = view.findViewById(R.id.bar_chart);
        PieChartView = view.findViewById(R.id.pie_chart);
        tvTotalIncome = view.findViewById(R.id.tv_report_income);
        tvTotalExpenses = view.findViewById(R.id.tv_report_expenses);
        tvSavingsRate = view.findViewById(R.id.tv_savings_rate);
        layoutBudgetProgress = view.findViewById(R.id.layout_budget_progress);
        togglePeriod = view.findViewById(R.id.toggle_period);

        Calendar cal = Calendar.getInstance();
        currentMonth = cal.get(Calendar.MONTH) + 1;
        currentYear = cal.get(Calendar.YEAR);

        togglePeriod.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btn_this_month) {
                currentMonth = Calendar.getInstance().get(Calendar.MONTH) + 1;
                currentYear = Calendar.getInstance().get(Calendar.YEAR);
            } else if (checkedId == R.id.btn_last_month) {
                Calendar c = Calendar.getInstance();
                c.add(Calendar.MONTH, -1);
                currentMonth = c.get(Calendar.MONTH) + 1;
                currentYear = c.get(Calendar.YEAR);
            }
            loadReports();
        });

        loadReports();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadReports();
    }

    public void loadReports() {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
        nf.setMaximumFractionDigits(0);

        double income = db.getTotalIncomeForMonth(currentMonth, currentYear);
        double expenses = db.getTotalExpensesForMonth(currentMonth, currentYear);
        double savings = income - expenses;
        double savingsRate = income > 0 ? (savings / income * 100) : 0;

        tvTotalIncome.setText("KES " + nf.format(income));
        tvTotalExpenses.setText("KES " + nf.format(expenses));
        tvSavingsRate.setText(String.format(Locale.getDefault(), "%.0f%%", savingsRate));

        loadBarChart(income, expenses);
        loadPieChart(expenses);
        loadBudgetProgress();
    }

    private void loadBarChart(double income, double expenses) {
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        labels.add("Income");
        values.add(income);
        labels.add("Expenses");
        values.add(expenses);
        labels.add("Savings");
        values.add(Math.max(0, income - expenses));

        barChartView.setData(labels, values, Color.parseColor("#1D9E75"));
    }

    private void loadPieChart(double totalExpenses) {
        String[] categories = getResources().getStringArray(R.array.expense_categories);
        List<PieChartView.Slice> slices = new ArrayList<>();

        for (int i = 0; i < categories.length; i++) {
            double catExpense = db.getExpensesByCategoryAndMonth(
                    categories[i], currentMonth, currentYear);
            if (catExpense > 0) {
                slices.add(new PieChartView.Slice(
                        categories[i], catExpense,
                        CATEGORY_COLORS[i % CATEGORY_COLORS.length]));
            }
        }

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
        nf.setMaximumFractionDigits(0);
        String center = totalExpenses > 0 ? "KES\n" + nf.format(totalExpenses) : "No data";
        PieChartView.setSlices(slices, center);
    }

    private void loadBudgetProgress() {
        layoutBudgetProgress.removeAllViews();
        List<Budget> budgets = db.getBudgetsForMonth(currentMonth, currentYear);
        if (budgets.isEmpty()) return;

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
        nf.setMaximumFractionDigits(0);

        for (Budget budget : budgets) {
            double spent = db.getExpensesByCategoryAndMonth(
                    budget.getCategory(), currentMonth, currentYear);
            double percent = Math.min(spent / budget.getMonthlyLimit(), 1.0);

            View progressItem = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_budget_progress, layoutBudgetProgress, false);

            TextView tvCat = progressItem.findViewById(R.id.tv_budget_category);
            TextView tvAmount = progressItem.findViewById(R.id.tv_budget_amount);
            View progressBar = progressItem.findViewById(R.id.progress_bar_fill);
            View progressBg = progressItem.findViewById(R.id.progress_bar_bg);

            tvCat.setText(budget.getCategory());
            tvAmount.setText("KES " + nf.format(spent) + " / " + nf.format(budget.getMonthlyLimit()));

            progressBg.post(() -> {
                int totalWidth = progressBg.getWidth();
                ViewGroup.LayoutParams params = progressBar.getLayoutParams();
                params.width = (int) (totalWidth * percent);
                progressBar.setLayoutParams(params);

                if (percent >= 1.0) {
                    progressBar.setBackgroundColor(Color.parseColor("#D85A30"));
                } else if (percent >= 0.8) {
                    progressBar.setBackgroundColor(Color.parseColor("#EF9F27"));
                } else {
                    progressBar.setBackgroundColor(Color.parseColor("#1D9E75"));
                }
            });

            layoutBudgetProgress.addView(progressItem);
        }
    }
}