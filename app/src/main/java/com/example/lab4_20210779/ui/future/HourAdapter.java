package com.example.lab4_20210779.ui.future;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.lab4_20210779.R;
import com.example.lab4_20210779.model.forecast.ForecastResponse;
import java.util.ArrayList;
import java.util.List;

// adaptador para mostrar las horas del pronóstico
public class HourAdapter extends RecyclerView.Adapter<HourAdapter.VH> {
    private final List<ForecastResponse.Hour> items = new ArrayList<>();

    // actualiza la lista
    public void setData(List<ForecastResponse.Hour> data){
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hour, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        ForecastResponse.Hour it = items.get(pos);
        h.tvTime.setText(it.time); // hora
        h.tvTemp.setText(String.format("%.1f °C", it.temp_c)); // temperatura
        h.tvCond.setText(it.condition != null ? it.condition.text : "-"); // condición
    }

    @Override
    public int getItemCount() { return items.size(); }

    // vista de cada fila
    static class VH extends RecyclerView.ViewHolder {
        TextView tvTime, tvTemp, tvCond;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvTemp = itemView.findViewById(R.id.tvTemp);
            tvCond = itemView.findViewById(R.id.tvCondHour);
        }
    }
}
