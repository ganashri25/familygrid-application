package com.familygrid.app.ui.measurements;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familygrid.app.data.local.MemberMeasurementEntity;
import com.familygrid.app.databinding.ItemMeasurementBinding;

import java.util.ArrayList;
import java.util.List;

public class MeasurementAdapter extends RecyclerView.Adapter<MeasurementAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(@NonNull MemberMeasurementEntity measurement);
        void onDelete(@NonNull MemberMeasurementEntity measurement);
    }

    private final List<MemberMeasurementEntity> items = new ArrayList<>();
    private final Listener listener;

    public MeasurementAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<MemberMeasurementEntity> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemMeasurementBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        ));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemMeasurementBinding binding;

        ViewHolder(@NonNull ItemMeasurementBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull MemberMeasurementEntity m) {
            String unit = m.getUnit();
            String date = (m.getMeasuredAt() == null || m.getMeasuredAt().isEmpty())
                    ? "Saved"
                    : m.getMeasuredAt();
            binding.tvMeasurementHeader.setText(date + "  •  " + unit.toUpperCase());

            List<String> lines = new ArrayList<>();
            addLine(lines, "Chest", m.getChestCm(), unit);
            addLine(lines, "Waist", m.getWaistCm(), unit);
            addLine(lines, "Hip", m.getHipCm(), unit);
            addLine(lines, "Shoulder", m.getShoulderCm(), unit);
            addLine(lines, "Sleeve", m.getSleeveCm(), unit);
            addLine(lines, "Inseam", m.getInseamCm(), unit);
            addLine(lines, "Neck", m.getNeckCm(), unit);
            addLine(lines, "Height", m.getHeightCm(), unit);
            addLine(lines, "Weight", m.getWeightKg(), "kg");
            addLine(lines, "Foot Length", m.getFootLengthCm(), unit);
            if (m.getCustomValue() != null && !m.getCustomValue().trim().isEmpty()) {
                String label = (m.getCustomLabel() == null || m.getCustomLabel().trim().isEmpty())
                        ? "Custom"
                        : m.getCustomLabel().trim();
                lines.add(label + ": " + m.getCustomValue().trim() + " " + unit);
            }
            if (m.getNotes() != null && !m.getNotes().trim().isEmpty()) {
                lines.add("Note: " + m.getNotes().trim());
            }

            binding.tvMeasurementDetails.setText(lines.isEmpty()
                    ? "No values entered."
                    : android.text.TextUtils.join("   •   ", lines));

            binding.btnEditMeasurement.setOnClickListener(v -> listener.onEdit(m));
            binding.btnDeleteMeasurement.setOnClickListener(v -> listener.onDelete(m));
        }

        private void addLine(List<String> lines, String label, String value, String unit) {
            if (value != null && !value.trim().isEmpty()) {
                lines.add(label + ": " + value.trim() + " " + unit);
            }
        }
    }
}
