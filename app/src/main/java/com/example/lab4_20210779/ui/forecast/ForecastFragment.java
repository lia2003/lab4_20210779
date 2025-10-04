package com.example.lab4_20210779.ui.forecast;

import android.app.AlertDialog;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab4_20210779.databinding.FragmentForecastBinding;
import com.example.lab4_20210779.model.forecast.ForecastResponse;
import com.example.lab4_20210779.network.NetworkClient;
import com.example.lab4_20210779.network.WeatherApiService;

import java.util.ArrayDeque;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// fragmento que muestra el pronóstico por días
public class ForecastFragment extends Fragment implements SensorEventListener {

    private FragmentForecastBinding binding;
    private ForecastDayAdapter adapter;
    private final ArrayDeque<List<ForecastResponse.ForecastDay>> history = new ArrayDeque<>();

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private static final float SHAKE_THRESHOLD = 12.0f; // sensibilidad del movimiento
    private long lastShakeTs = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentForecastBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new ForecastDayAdapter();
        binding.rvForecast.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvForecast.setAdapter(adapter);

        // llena id si viene desde otra pantalla
        if (getArguments() != null && getArguments().containsKey("fromId")) {
            binding.etId.setText(getArguments().getString("fromId"));
        }

        // botón buscar pronóstico
        binding.btnSearchForecast.setOnClickListener(v -> {
            String id = String.valueOf(binding.etId.getText()).trim();
            String sd = String.valueOf(binding.etDays.getText()).trim();
            int days = TextUtils.isEmpty(sd) ? 7 : Integer.parseInt(sd);
            if (days < 1 || days > 14) {
                Toast.makeText(requireContext(), "Días 1–14", Toast.LENGTH_SHORT).show();
                return;
            }
            if (TextUtils.isEmpty(id)) {
                Toast.makeText(requireContext(), "Ingresa idLocation", Toast.LENGTH_SHORT).show();
                return;
            }

            // guarda resultados previos para deshacer
            if (adapter.getItemCount() > 0) history.push(adapter.getData());

            WeatherApiService api = NetworkClient.get().create(WeatherApiService.class);
            String q = "id:" + id;
            api.forecast(NetworkClient.apiKey(), q, days).enqueue(new Callback<ForecastResponse>() {
                @Override
                public void onResponse(Call<ForecastResponse> call, Response<ForecastResponse> resp) {
                    if (resp.isSuccessful() && resp.body() != null && resp.body().forecast != null) {
                        adapter.setData(resp.body().forecast.forecastday);
                    } else {
                        Toast.makeText(requireContext(), "Error " + resp.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ForecastResponse> call, Throwable t) {
                    Toast.makeText(requireContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // sensor de movimiento
        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager != null ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
    }

    @Override
    public void onResume() {
        super.onResume();
        // inicia sensor
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // detiene sensor
        if (sensorManager != null) sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float ax = event.values[0], ay = event.values[1], az = event.values[2];
        double mag = Math.sqrt(ax * ax + ay * ay + az * az);
        long now = System.currentTimeMillis();
        // detecta sacudida
        if (mag > SHAKE_THRESHOLD && (now - lastShakeTs) > 1200) {
            lastShakeTs = now;
            if (!history.isEmpty()) {
                new AlertDialog.Builder(requireContext())
                        .setTitle("Deshacer")
                        .setMessage("¿Quieres eliminar el último resultado?")
                        .setPositiveButton("Aceptar", (d, w) -> adapter.setData(history.pop()))
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }
}
