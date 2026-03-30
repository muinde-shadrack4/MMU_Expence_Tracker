package com.mmu.expensetracker.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.mmu.expensetracker.MainActivity;
import com.mmu.expensetracker.R;
import com.mmu.expensetracker.database.Databasehelper;
import com.mmu.expensetracker.firebase.firebase_helper;
import com.mmu.expensetracker.model.Transaction;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddExpenseFragment extends Fragment {

    private EditText etTitle, etAmount;
    private Spinner spinnerCategory, spinnerFrequency;
    private TextView tvDate;
    private Button btnSave;
    private CheckBox cbRecurring;
    private LinearLayout layoutFrequency;
    private MaterialButtonToggleGroup toggleType;

    private Databasehelper db;
    private firebase_helper firebaseHelper;
    private String selectedDate;
    private String transactionType = "expense";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_expense, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = Databasehelper.getInstance(requireContext());
        firebaseHelper = new firebase_helper();

        etTitle = view.findViewById(R.id.et_title);
        etAmount = view.findViewById(R.id.et_amount);
        spinnerCategory = view.findViewById(R.id.spinner_category);
        spinnerFrequency = view.findViewById(R.id.spinner_frequency);
        tvDate = view.findViewById(R.id.tv_date);
        btnSave = view.findViewById(R.id.btn_save);
        cbRecurring = view.findViewById(R.id.cb_recurring);
        layoutFrequency = view.findViewById(R.id.layout_frequency);
        toggleType = view.findViewById(R.id.toggle_type);

        setupSpinners();
        setupDate();
        setupToggle();
        setupRecurring();

        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void setupSpinners() {
        ArrayAdapter<CharSequence> catAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.expense_categories, android.R.layout.simple_spinner_item);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(catAdapter);

        ArrayAdapter<CharSequence> freqAdapter = ArrayAdapter.createFromResource(
                requireContext(), R.array.frequencies, android.R.layout.simple_spinner_item);
        freqAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFrequency.setAdapter(freqAdapter);
    }

    private void setupDate() {
        Calendar cal = Calendar.getInstance();
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
        tvDate.setText(formatDisplayDate(selectedDate));

        tvDate.setOnClickListener(v -> {
            DatePickerDialog picker = new DatePickerDialog(requireContext(),
                    (datePicker, year, month, day) -> {
                        selectedDate = String.format(Locale.getDefault(),
                                "%04d-%02d-%02d", year, month + 1, day);
                        tvDate.setText(formatDisplayDate(selectedDate));
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH));
            picker.show();
        });
    }

    private void setupToggle() {
        toggleType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btn_expense) {
                transactionType = "expense";
                ArrayAdapter<CharSequence> a = ArrayAdapter.createFromResource(
                        requireContext(), R.array.expense_categories,
                        android.R.layout.simple_spinner_item);
                a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCategory.setAdapter(a);
            } else if (checkedId == R.id.btn_income) {
                transactionType = "income";
                ArrayAdapter<CharSequence> a = ArrayAdapter.createFromResource(
                        requireContext(), R.array.income_categories,
                        android.R.layout.simple_spinner_item);
                a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCategory.setAdapter(a);
            }
        });
    }

    private void setupRecurring() {
        cbRecurring.setOnCheckedChangeListener((btn, checked) ->
                layoutFrequency.setVisibility(checked ? View.VISIBLE : View.GONE));
    }

    private void saveTransaction() {
        String title = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Please enter a description");
            etTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError("Please enter an amount");
            etAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etAmount.setError("Enter a valid positive amount");
            return;
        }

        String category = spinnerCategory.getSelectedItem().toString();
        int isRecurring = cbRecurring.isChecked() ? 1 : 0;
        String frequency = cbRecurring.isChecked()
                ? spinnerFrequency.getSelectedItem().toString() : "none";

        Transaction t = new Transaction(title, amount, category,
                transactionType, selectedDate, isRecurring, frequency);

        // Save to SQLite
        long localId = db.addTransaction(t);
        t.setId((int) localId);

        // Sync to Firebase
        firebaseHelper.pushTransaction(t, new firebase_helper.SyncCallback() {
            @Override
            public void onSuccess(String firebaseKey) {
                t.setFirebaseKey(firebaseKey);
                t.setSynced(1);
                db.updateTransaction(t);
            }
            @Override
            public void onFailure(String error) { }
        });

        Toast.makeText(getContext(), "✅ Transaction saved!", Toast.LENGTH_SHORT).show();
        clearForm();

        // Refresh ALL screens immediately!
        if (getActivity() instanceof MainActivity) {
            MainActivity main = (MainActivity) getActivity();
            main.refreshAll();      // ← refreshes Home, Transactions, Reports
            main.navigateToHome();  // ← goes back to Home
        }
    }

    private void clearForm() {
        etTitle.setText("");
        etAmount.setText("");
        cbRecurring.setChecked(false);
        spinnerCategory.setSelection(0);
        setupDate();
    }

    private String formatDisplayDate(String isoDate) {
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat out = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            return out.format(in.parse(isoDate));
        } catch (Exception e) {
            return isoDate;
        }
    }
}