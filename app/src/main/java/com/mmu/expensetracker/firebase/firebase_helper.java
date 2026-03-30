package com.mmu.expensetracker.firebase;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.mmu.expensetracker.model.Transaction;

import java.util.HashMap;
import java.util.Map;

/**
 * FirebaseHelper handles all Firebase Realtime Database operations.
 * Transactions are stored under: /transactions/{firebase_key}
 *
 * NOTE: Add your google-services.json to the app/ folder.
 *       Enable Realtime Database in the Firebase console and set rules to:
 *       { "rules": { ".read": true, ".write": true } }  (for development only)
 */
public class firebase_helper {

    private static final String NODE_TRANSACTIONS = "transactions";
    private final DatabaseReference dbRef;

    // Callback interface for sync results
    public interface SyncCallback {
        void onSuccess(String firebaseKey);
        void onFailure(String error);
    }

    public interface FetchCallback {
        void onComplete(java.util.List<Map<String, Object>> data);
        void onFailure(String error);
    }

    public firebase_helper() {
        dbRef = FirebaseDatabase.getInstance().getReference();
    }

    /**
     * Push a transaction to Firebase.
     * On success, callback returns the generated Firebase key so we can
     * save it locally in the SQLite record.
     */
    public void pushTransaction(Transaction t, SyncCallback callback) {
        DatabaseReference ref = dbRef.child(NODE_TRANSACTIONS).push();
        String key = ref.getKey();

        Map<String, Object> data = transactionToMap(t);

        ref.setValue(data)
                .addOnSuccessListener(aVoid -> {
                    if (callback != null) callback.onSuccess(key);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onFailure(e.getMessage());
                });
    }

    /**
     * Update an existing Firebase record.
     */
    public void updateTransaction(String firebaseKey, Transaction t, SyncCallback callback) {
        if (firebaseKey == null || firebaseKey.isEmpty()) {
            pushTransaction(t, callback);
            return;
        }
        dbRef.child(NODE_TRANSACTIONS).child(firebaseKey)
                .setValue(transactionToMap(t))
                .addOnSuccessListener(aVoid -> {
                    if (callback != null) callback.onSuccess(firebaseKey);
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onFailure(e.getMessage());
                });
    }

    /**
     * Delete a Firebase record.
     */
    public void deleteTransaction(String firebaseKey) {
        if (firebaseKey == null || firebaseKey.isEmpty()) return;
        dbRef.child(NODE_TRANSACTIONS).child(firebaseKey).removeValue();
    }

    /**
     * Fetch all transactions once from Firebase.
     */
    public void fetchAllTransactions(FetchCallback callback) {
        dbRef.child(NODE_TRANSACTIONS)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        java.util.List<Map<String, Object>> list = new java.util.ArrayList<>();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            Map<String, Object> map = (Map<String, Object>) child.getValue();
                            if (map != null) {
                                map.put("firebaseKey", child.getKey());
                                list.add(map);
                            }
                        }
                        if (callback != null) callback.onComplete(list);
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        if (callback != null) callback.onFailure(error.getMessage());
                    }
                });
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Map<String, Object> transactionToMap(Transaction t) {
        Map<String, Object> map = new HashMap<>();
        map.put("title", t.getTitle());
        map.put("amount", t.getAmount());
        map.put("category", t.getCategory());
        map.put("type", t.getType());
        map.put("date", t.getDate());
        map.put("isRecurring", t.getIsRecurring());
        map.put("frequency", t.getFrequency());
        return map;
    }
}