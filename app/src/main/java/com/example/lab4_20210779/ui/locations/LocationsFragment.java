package com.example.lab4_20210779.ui.locations;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab4_20210779.R;
import com.example.lab4_20210779.databinding.FragmentLocationsBinding;
import com.example.lab4_20210779.model.search.LocationSearch;
import com.example.lab4_20210779.network.NetworkClient;
import com.example.lab4_20210779.network.WeatherApiService;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LocationsFragment extends Fragment {

    private FragmentLocationsBinding binding;
    private LocationAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLocationsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new LocationAdapter(loc -> {
            Bundle b = new Bundle();
            b.putString("fromId", String.valueOf(loc.id));
            NavHostFragment.findNavController(this).navigate(R.id.dest_forecast, b);
        });
        binding.rvLocations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvLocations.setAdapter(adapter);

        binding.btnSearchCity.setOnClickListener(v -> {
            String q = String.valueOf(binding.etCity.getText()).trim();
            if (TextUtils.isEmpty(q)) {
                Toast.makeText(requireContext(), "Escribe una ciudad o distrito", Toast.LENGTH_SHORT).show();
                return;
            }
            WeatherApiService api = NetworkClient.get().create(WeatherApiService.class);
            api.search(NetworkClient.apiKey(), q).enqueue(new Callback<List<LocationSearch>>() {
                @Override public void onResponse(Call<List<LocationSearch>> call, Response<List<LocationSearch>> resp) {
                    if (resp.isSuccessful()) adapter.setData(resp.body());
                    else Toast.makeText(requireContext(), "Error " + resp.code(), Toast.LENGTH_SHORT).show();
                }
                @Override public void onFailure(Call<List<LocationSearch>> call, Throwable t) {
                    Toast.makeText(requireContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
    public void resetSearch() {
        if (binding != null && adapter != null) {
            binding.etCity.setText("");
            adapter.setData(java.util.Collections.emptyList());
            binding.rvLocations.scrollToPosition(0);
        }
    }
}
