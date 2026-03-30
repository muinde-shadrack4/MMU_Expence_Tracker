package com.mmu.expensetracker.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.mmu.expensetracker.R;
import com.mmu.expensetracker.adapter.Transactionadapter;
import com.mmu.expensetracker.database.Databasehelper;
import com.mmu.expensetracker.firebase.firebase_helper;
import com.mmu.expensetracker.model.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TransactionsFragment extends Fragment {

    private RecyclerView rvTransactions;
    private Transactionadapter adapter;
    private ChipGroup chipGroup;
    private Databasehelper db;
    private firebase_helper firebase_helper;
    private List<Transaction> allTransactions = new ArrayList<>();
    private String currentFilter = "All";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transactions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = Databasehelper.getInstance(requireContext());
        firebase_helper = new firebase_helper();

        rvTransactions = view.findViewById(R.id.rv_transactions);
        chipGroup = view.findViewById(R.id.chip_group_filter);

        rvTransactions.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new Transactionadapter(getContext(), new ArrayList<>());
        rvTransactions.setAdapter(adapter);

        adapter.setOnTransactionClickListener(new Transactionadapter.OnTransactionClickListener() {
            @Override
            public void onEdit(Transaction transaction, int position) {
                openEditDialog(transaction, position);
            }
            @Override
            public void onDelete(Transaction transaction, int position) {
                confirmDelete(transaction, position);
            }
        });

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            Chip chip = group.findViewById(id);
            if (chip != null) {
                currentFilter = chip.getText().toString();
                applyFilter(currentFilter);
            }
        });

        loadTransactions();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTransactions();
    }

    /** Public so MainActivity can call it */
    public void loadTransactions() {
        if (db == null) return;
        allTransactions = db.getAllTransactions();
        applyFilter(currentFilter);
    }

    private void applyFilter(String filter) {
        List<Transaction> filtered;
        switch (filter) {
            case "Income":
                filtered = allTransactions.stream()
                        .filter(Transaction::isIncome)
                        .collect(Collectors.toList());
                break;
            case "Expense":
                filtered = allTransactions.stream()
                        .filter(Transaction::isExpense)
                        .collect(Collectors.toList());
                break;
            case "Recurring":
                filtered = allTransactions.stream()
                        .filter(t -> t.getIsRecurring() == 1)
                        .collect(Collectors.toList());
                break;
            default:
                filtered = allTransactions;
        }
        if (adapter != null) adapter.updateList(filtered);
    }

    private void confirmDelete(Transaction t, int position) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Transaction")
                .setMessage("Delete \"" + t.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    db.deleteTransaction(t.getId());
                    if (t.getFirebaseKey() != null) {
                        firebase_helper.deleteTransaction(t.getFirebaseKey());
                    }
                    allTransactions.remove(t);
                    applyFilter(currentFilter);
                    Toast.makeText(getContext(), "Deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openEditDialog(Transaction t, int position) {
        EditTransactionDialogue dialog = EditTransactionDialogue.newInstance(t);
        dialog.setOnSavedListener(() -> loadTransactions());
        dialog.show(getParentFragmentManager(), "edit");
    }
}