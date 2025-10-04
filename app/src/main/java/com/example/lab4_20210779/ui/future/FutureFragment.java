package com.example.lab4_20210779.ui.future;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.lab4_20210779.databinding.FragmentFutureBinding;
import com.example.lab4_20210779.model.forecast.ForecastResponse;
import com.example.lab4_20210779.network.NetworkClient;
import com.example.lab4_20210779.network.WeatherApiService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// fragmento para pronóstico futuro
public class FutureFragment extends Fragment {

    private FragmentFutureBinding binding;
    private HourAdapter adapter;

    private static final String MASK_TEMPLATE = "____-__-__"; // formato base
    private boolean isMasking = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFutureBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new HourAdapter();
        binding.rvHours.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHours.setAdapter(adapter);

        // inicializa la máscara
        binding.etDate.setText(MASK_TEMPLATE);
        moveCursorToNextSlot();

        // control del texto para la fecha
        binding.etDate.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override public void afterTextChanged(Editable s) {
                if (isMasking) return;
                isMasking = true;

                String digits = s.toString().replaceAll("[^\\d]", "");
                if (digits.length() > 8) digits = digits.substring(0, 8);

                String masked = applyMask(digits);
                if (!masked.equals(s.toString())) {
                    binding.etDate.setText(masked);
                }
                moveCursorToNextSlot();

                if (digits.length() == 8) binding.tilDate.setError(null);

                isMasking = false;
            }
        });

        // botón buscar
        binding.btnSearchFuture.setOnClickListener(v -> {
            String id = String.valueOf(binding.etIdFuture.getText()).trim();
            String date = extractDateOrNull(); // yyyy-mm-dd o null

            if (TextUtils.isEmpty(id)) {
                Toast.makeText(requireContext(), "Completa idLocation", Toast.LENGTH_SHORT).show();
                return;
            }
            if (date == null) {
                binding.tilDate.setError("Completa la fecha: YYYY-MM-DD");
                moveCursorToNextSlot();
                return;
            } else {
                binding.tilDate.setError(null);
            }

            try {
                LocalDate.parse(date);
            } catch (DateTimeParseException e) {
                binding.tilDate.setError("Fecha inválida");
                return;
            }

            WeatherApiService api = NetworkClient.get().create(WeatherApiService.class);
            LocalDate today = LocalDate.now();
            LocalDate d = LocalDate.parse(date);

            Call<ForecastResponse> call = d.isBefore(today)
                    ? api.history(NetworkClient.apiKey(), "id:" + id, date)
                    : api.future(NetworkClient.apiKey(), "id:" + id, date);

            call.enqueue(new Callback<ForecastResponse>() {
                @Override
                public void onResponse(Call<ForecastResponse> call, Response<ForecastResponse> resp) {
                    if (resp.isSuccessful() && resp.body() != null
                            && resp.body().forecast != null
                            && resp.body().forecast.forecastday != null
                            && !resp.body().forecast.forecastday.isEmpty()) {
                        List<ForecastResponse.Hour> hours = resp.body().forecast.forecastday.get(0).hour;
                        adapter.setData(hours);
                    } else {
                        Toast.makeText(requireContext(), "Sin datos (" + resp.code() + ")", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ForecastResponse> call, Throwable t) {
                    Toast.makeText(requireContext(), t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // coloca los dígitos en la máscara yyyy-mm-dd
    private String applyMask(String digits) {
        char[] out = MASK_TEMPLATE.toCharArray();
        int di = 0;
        for (int i = 0; i < out.length && di < digits.length(); i++) {
            if (out[i] == '_') out[i] = digits.charAt(di++);
        }
        return new String(out);
    }

    // mueve el cursor al siguiente guion bajo
    private void moveCursorToNextSlot() {
        String txt = binding.etDate.getText() != null ? binding.etDate.getText().toString() : MASK_TEMPLATE;
        int pos = txt.indexOf('_');
        if (pos < 0) pos = txt.length();
        try { binding.etDate.setSelection(Math.min(pos, txt.length())); } catch (Exception ignored) { }
    }

    // devuelve la fecha completa si está lista
    @Nullable
    private String extractDateOrNull() {
        String masked = binding.etDate.getText() != null ? binding.etDate.getText().toString() : MASK_TEMPLATE;
        String digits = masked.replaceAll("[^\\d]", "");
        if (digits.length() != 8) return null;
        return digits.substring(0,4) + "-" + digits.substring(4,6) + "-" + digits.substring(6,8);
    }
}
