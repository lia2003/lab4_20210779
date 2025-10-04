package com.example.lab4_20210779;

import android.content.Intent;
import android.provider.Settings;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.lab4_20210779.databinding.ActivityMainBinding;
import com.example.lab4_20210779.util.NetworkUtils;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnEnter.setOnClickListener(v -> {
            if (!NetworkUtils.isOnline(this)) {
                new AlertDialog.Builder(this)
                        .setTitle(R.string.no_network_title)
                        .setMessage(R.string.no_network_msg)
                        .setCancelable(false)
                        .setPositiveButton(R.string.open_settings,
                                (d,w) -> startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS)))
                        .setNegativeButton(R.string.cancel, null)
                        .show();
                return; // ❗ No pasa si no hay red
            }
            startActivity(new Intent(this, AppActivity.class));
        });
    }
}
