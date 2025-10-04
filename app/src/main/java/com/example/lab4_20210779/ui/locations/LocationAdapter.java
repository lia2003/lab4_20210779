package com.example.lab4_20210779.ui.locations;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.lab4_20210779.R;
import com.example.lab4_20210779.model.search.LocationSearch;
import java.util.ArrayList;
import java.util.List;

public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.VH> {

    public interface OnClick {
        void onLocation(LocationSearch loc);
    }

    private final List<LocationSearch> items = new ArrayList<>();
    private final OnClick listener;

    public LocationAdapter(OnClick listener) { this.listener = listener; }

    public void setData(List<LocationSearch> data){
        items.clear();
        if (data != null) items.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_location, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        LocationSearch it = items.get(pos);
        h.tvName.setText(it.name);
        h.tvRegion.setText(it.region);
        h.tvCountry.setText(it.country);
        h.tvId.setText("id: " + it.id);
        h.itemView.setOnClickListener(v -> listener.onLocation(it));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvRegion, tvCountry, tvId;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvRegion = itemView.findViewById(R.id.tvRegion);
            tvCountry = itemView.findViewById(R.id.tvCountry);
            tvId = itemView.findViewById(R.id.tvId);
        }
    }
}
