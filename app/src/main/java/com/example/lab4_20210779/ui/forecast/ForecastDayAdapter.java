package com.example.lab4_20210779.ui.forecast;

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

// adaptador para mostrar los días del pronóstico
public class ForecastDayAdapter extends RecyclerView.Adapter<ForecastDayAdapter.VH> {
    private final List<ForecastResponse.ForecastDay> items = new ArrayList<>();

    // actualiza la lista
    public void setData(List<ForecastResponse.ForecastDay> data){
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    // devuelve la lista actual
    public List<ForecastResponse.ForecastDay> getData(){
        return new ArrayList<>(items);
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_forecast_day, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        ForecastResponse.ForecastDay d = items.get(pos);
        h.tvDate.setText(d.date); // fecha
        String cond = (d.day != null && d.day.condition != null) ? d.day.condition.text : "-";
        h.tvCond.setText(cond); // condición
        float max = d.day != null ? d.day.maxtemp_c : 0f;
        float min = d.day != null ? d.day.mintemp_c : 0f;
        h.tvTemps.setText(String.format("%.1f/%.1f °C", max, min)); // temp máx/mín
    }

    @Override public int getItemCount() { return items.size(); }

    // vista de cada fila
    static class VH extends RecyclerView.ViewHolder {
        TextView tvDate, tvCond, tvTemps;
        VH(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvCond = itemView.findViewById(R.id.tvCond);
            tvTemps = itemView.findViewById(R.id.tvTemps);
        }
    }
}
