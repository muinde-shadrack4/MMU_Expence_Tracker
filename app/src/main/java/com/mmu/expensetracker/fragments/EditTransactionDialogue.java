package com.mmu.expensetracker.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mmu.expensetracker.R;
import com.mmu.expensetracker.database.Databasehelper;
import com.mmu.expensetracker.firebase.firebase_helper;
import com.mmu.expensetracker.model.Transaction;

public class EditTransactionDialogue extends DialogFragment {

    private static final String ARG_ID = "id";
    private static final String ARG_TITLE = "title";
    private static final String ARG_AMOUNT = "amount";
    private static final String ARG_CATEGORY = "category";
    private static final String ARG_TYPE = "type";
    private static final String ARG_DATE = "date";
    private static final String ARG_FIREBASE_KEY = "firebase_key";

    private Runnable onSavedListener;

    public static EditTransactionDialogue newInstance(Transaction t) {
        EditTransactionDialogue dialog = new EditTransactionDialogue();
        Bundle args = new Bundle();
        args.putInt(ARG_ID, t.getId());
        args.putString(ARG_TITLE, t.getTitle());
        args.putDouble(ARG_AMOUNT, t.getAmount());
        args.putString(ARG_CATEGORY, t.getCategory());
        args.putString(ARG_TYPE, t.getType());
        args.putString(ARG_DATE, t.getDate());
        args.putString(ARG_FIREBASE_KEY, t.getFirebaseKey());
        dialog.setArguments(args);
        return dialog;
    }

    public void setOnSavedListener(Runnable listener) {
        this.onSavedListener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialogue_edit_transaction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        Bundle args = getArguments();
        if (args == null) { dismiss(); return; }

        EditText etTitle = view.findViewById(R.id.et_edit_title);
        EditText etAmount = view.findViewById(R.id.et_edit_amount);
        Spinner spinnerCategory = view.findViewById(R.id.spinner_edit_category);
        Button btnUpdate = view.findViewById(R.id.btn_update);
        Button btnCancel = view.findViewById(R.id.btn_cancel_edit);

        etTitle.setText(args.getString(ARG_TITLE));
        etAmount.setText(String.valueOf(args.getDouble(ARG_AMOUNT)));

        // Setup spinner
        String type = args.getString(ARG_TYPE, "expense");
        int arrayRes = "income".equals(type) ? R.array.income_categories : R.array.expense_categories;
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(), arrayRes, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Pre-select current category
        String currentCategory = args.getString(ARG_CATEGORY, "");
        for (int i = 0; i < adapter.getCount(); i++) {
            if (currentCategory.equals(adapter.getItem(i))) {
                spinnerCategory.setSelection(i);
                break;
            }
        }

        btnCancel.setOnClickListener(v -> dismiss());

        btnUpdate.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amtStr = etAmount.getText().toString().trim();
            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(amtStr)) {
                Toast.makeText(getContext(), "Fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            double amount;
            try { amount = Double.parseDouble(amtStr); }
            catch (Exception e) { Toast.makeText(getContext(), "Invalid amount", Toast.LENGTH_SHORT).show(); return; }

            Transaction updated = new Transaction(
                    args.getInt(ARG_ID), title, amount,
                    spinnerCategory.getSelectedItem().toString(),
                    type, args.getString(ARG_DATE),
                    0, "none",
                    args.getString(ARG_FIREBASE_KEY), 0);

            Databasehelper db = Databasehelper.getInstance(requireContext());
            db.updateTransaction(updated);

            new firebase_helper().updateTransaction(updated.getFirebaseKey(), updated,
                    new firebase_helper.SyncCallback() {
                        @Override public void onSuccess(String key) {
                            updated.setFirebaseKey(key);
                            updated.setSynced(1);
                            db.updateTransaction(updated);
                        }
                        @Override public void onFailure(String error) { }
                    });

            if (onSavedListener != null) onSavedListener.run();
            dismiss();
        });
    }
}