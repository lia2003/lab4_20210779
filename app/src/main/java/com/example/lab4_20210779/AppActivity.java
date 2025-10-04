package com.example.lab4_20210779;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.lab4_20210779.databinding.ActivityAppBinding;
import com.example.lab4_20210779.ui.locations.LocationsFragment;

// actividad principal con navegación inferior
public class AppActivity extends AppCompatActivity {

    private ActivityAppBinding binding;
    private NavController nav;
    private NavHostFragment nhf;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAppBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        nhf = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.nav_host_app);
        nav = nhf.getNavController();

        // cambio de pestaña
        binding.bottomNav.setOnItemSelectedListener(item -> {
            int currentId = nav.getCurrentDestination() != null ? nav.getCurrentDestination().getId() : 0;

            // limpia búsqueda al salir de locations
            if (currentId == R.id.dest_locations && item.getItemId() != R.id.dest_locations) {
                Fragment current = nhf.getChildFragmentManager().getPrimaryNavigationFragment();
                if (current instanceof LocationsFragment) {
                    ((LocationsFragment) current).resetSearch();
                }
            }

            nav.popBackStack(nav.getGraph().getStartDestinationId(), false);
            return NavigationUI.onNavDestinationSelected(item, nav);
        });

        // re-selección de pestaña
        binding.bottomNav.setOnItemReselectedListener(item -> {
            if (item.getItemId() == R.id.dest_locations) {
                Fragment current = nhf.getChildFragmentManager().getPrimaryNavigationFragment();
                if (current instanceof LocationsFragment) {
                    ((LocationsFragment) current).resetSearch();
                }
            }
            nav.popBackStack(item.getItemId(), false);
        });

        // mantiene el item activo correcto
        nav.addOnDestinationChangedListener((controller, destination, args) -> {
            int id = destination.getId();
            if (id == R.id.dest_locations || id == R.id.dest_forecast || id == R.id.dest_future) {
                binding.bottomNav.getMenu().findItem(id).setChecked(true);
            }
        });
    }
}
