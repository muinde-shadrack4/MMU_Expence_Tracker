package com.mmu.expensetracker;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.mmu.expensetracker.fragments.AddExpenseFragment;
import com.mmu.expensetracker.fragments.HomeFragment;
import com.mmu.expensetracker.fragments.Reportsfragments;
import com.mmu.expensetracker.fragments.TransactionsFragment;

public class MainActivity extends AppCompatActivity {

    private static final int NOTIFICATION_PERMISSION_CODE = 100;

    private BottomNavigationView bottomNav;

    public final HomeFragment homeFragment = new HomeFragment();
    public final TransactionsFragment transactionsFragment = new TransactionsFragment();
    public final AddExpenseFragment addExpenseFragment = new AddExpenseFragment();
    public final Reportsfragments reportsFragment = new Reportsfragments();

    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestNotificationPermission();

        bottomNav = findViewById(R.id.bottom_nav);

        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction ft = fm.beginTransaction();
        ft.add(R.id.fragment_container, reportsFragment, "reports").hide(reportsFragment);
        ft.add(R.id.fragment_container, addExpenseFragment, "add").hide(addExpenseFragment);
        ft.add(R.id.fragment_container, transactionsFragment, "transactions").hide(transactionsFragment);
        ft.add(R.id.fragment_container, homeFragment, "home");
        ft.commit();
        activeFragment = homeFragment;

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                switchFragment(homeFragment);
            } else if (id == R.id.nav_transactions) {
                switchFragment(transactionsFragment);
            } else if (id == R.id.nav_add) {
                switchFragment(addExpenseFragment);
            } else if (id == R.id.nav_reports) {
                switchFragment(reportsFragment);
            }
            return true;
        });
    }

    private void switchFragment(Fragment target) {
        getSupportFragmentManager()
                .beginTransaction()
                .hide(activeFragment)
                .show(target)
                .commit();
        activeFragment = target;
    }

    /** Refresh ALL screens at once */
    public void refreshAll() {
        homeFragment.loadDashboard();
        transactionsFragment.loadTransactions();
        reportsFragment.loadReports();
    }

    /** Navigate back to Home and refresh everything */
    public void navigateToHome() {
        refreshAll();
        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    /** Refresh only home */
    public void refreshHome() {
        homeFragment.loadDashboard();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE);
            }
        }
    }
}