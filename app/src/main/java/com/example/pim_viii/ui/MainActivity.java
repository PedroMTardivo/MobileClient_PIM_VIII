package com.example.pim_viii.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.pim_viii.R; // Will resolve once layouts and resources are created
import com.example.pim_viii.fragments.CriadoresFragment; // To be created
import com.example.pim_viii.fragments.ConteudosFragment; // To be created

import com.google.android.material.bottomnavigation.BottomNavigationView;
// import com.google.android.material.navigation.NavigationBarView; // Not strictly needed for setOnItemSelectedListener

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // NOTE: Create res/layout/activity_main.xml with:
        // 1. A FragmentContainerView (e.g., android:id="@+id/fragment_container_view")
        // 2. A BottomNavigationView (e.g., android:id="@+id/bottomNavigation")
        setContentView(R.layout.activity_main);

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // NOTE: Create res/menu/bottom_nav_menu.xml with items like:
        // <item android:id="@+id/navigation_criadores" ... />
        // <item android:id="@+id/navigation_conteudos" ... />
        bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_criadores) {
                selectedFragment = new CriadoresFragment(); // Ensure CriadoresFragment.java is created
            } else if (itemId == R.id.navigation_conteudos) {
                selectedFragment = new ConteudosFragment(); // Ensure ConteudosFragment.java is created
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }
            return true;
        });

        // Load the default fragment when the activity is first created
        if (savedInstanceState == null) {
            if (R.id.navigation_criadores != 0) { // Check to prevent crash if ID is not yet defined
                 bottomNavigation.setSelectedItemId(R.id.navigation_criadores); // This will trigger the listener
            } else {
                // Fallback or load a default fragment directly if IDs are not ready
                 loadFragment(new CriadoresFragment());
            }
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        // Ensure fragment_container_view ID is present in your activity_main.xml
        fragmentTransaction.replace(R.id.fragment_container_view, fragment);
        fragmentTransaction.commit();
    }
}
