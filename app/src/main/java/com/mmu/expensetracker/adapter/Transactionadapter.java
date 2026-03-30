package com.mmu.expensetracker.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mmu.expensetracker.R;
import com.mmu.expensetracker.model.Transaction;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class Transactionadapter extends RecyclerView.Adapter<Transactionadapter.ViewHolder> {

    private List<Transaction> transactions;
    private final Context context;
    private OnTransactionClickListener listener;

    public interface OnTransactionClickListener {
        void onEdit(Transaction transaction, int position);
        void onDelete(Transaction transaction, int position);
    }

    public Transactionadapter(Context context, List<Transaction> transactions) {
        this.context = context;
        this.transactions = transactions;
    }

    public void setOnTransactionClickListener(OnTransactionClickListener listener) {
        this.listener = listener;
    }

    public void updateList(List<Transaction> newList) {
        this.transactions = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction t = transactions.get(position);

        holder.tvTitle.setText(t.getTitle());
        holder.tvCategory.setText(t.getCategory() + (t.getIsRecurring() == 1 ? " · 🔁" : ""));
        holder.tvDate.setText(t.getDate());

        // Format amount as KES
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
        nf.setMaximumFractionDigits(0);
        String formattedAmount = "KES " + nf.format(t.getAmount());

        if (t.isIncome()) {
            holder.tvAmount.setText("+" + formattedAmount);
            holder.tvAmount.setTextColor(Color.parseColor("#1D9E75"));
        } else {
            holder.tvAmount.setText("-" + formattedAmount);
            holder.tvAmount.setTextColor(Color.parseColor("#D85A30"));
        }

        // Category icon
        holder.ivCategoryIcon.setImageResource(getCategoryIcon(t.getCategory()));

        // Edit button
        holder.ivEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(t, position);
        });

        // Delete button
        holder.ivDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(t, position);
        });
    }

    @Override
    public int getItemCount() {
        return transactions != null ? transactions.size() : 0;
    }

    /** Map category name to a drawable icon resource. */
    private int getCategoryIcon(String category) {
        if (category == null) return R.drawable.ic_other;
        switch (category) {
            case "Food & Dining":   return R.drawable.ic_food;
            case "Transport":       return R.drawable.ic_transport;
            case "Housing / Rent":  return R.drawable.ic_housing;
            case "Entertainment":   return R.drawable.ic_entertainment;
            case "Shopping":        return R.drawable.ic_shopping;
            case "Health":          return R.drawable.ic_health;
            case "Education":       return R.drawable.ic_education;
            case "Salary / Allowance": return R.drawable.ic_income;
            case "Freelance":       return R.drawable.ic_income;
            default:                return R.drawable.ic_other;
        }
    }

    // ─── ViewHolder ───────────────────────────────────────────────────────────
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivCategoryIcon, ivEdit, ivDelete;
        TextView tvTitle, tvCategory, tvAmount, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategoryIcon = itemView.findViewById(R.id.iv_category_icon);
            ivEdit = itemView.findViewById(R.id.iv_edit);
            ivDelete = itemView.findViewById(R.id.iv_delete);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvAmount = itemView.findViewById(R.id.tv_amount);
            tvDate = itemView.findViewById(R.id.tv_date);
        }
    }
}