package com.familygrid.app.ui.brands;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familygrid.app.data.local.BrandEntity;
import com.familygrid.app.databinding.ItemBrandBinding;

import java.util.ArrayList;
import java.util.List;

public class BrandAdapter extends RecyclerView.Adapter<BrandAdapter.ViewHolder> {

    public interface Listener {
        void onView(@NonNull BrandEntity brand);
        void onEdit(@NonNull BrandEntity brand);
        void onDelete(@NonNull BrandEntity brand);
    }

    private final List<BrandEntity> items = new ArrayList<>();
    private final Listener listener;

    public BrandAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<BrandEntity> brands) {
        items.clear();
        items.addAll(brands);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemBrandBinding.inflate(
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
        private final ItemBrandBinding binding;

        ViewHolder(@NonNull ItemBrandBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull BrandEntity brand) {
            String initial = brand.getName().isEmpty()
                    ? "B"
                    : String.valueOf(Character.toUpperCase(brand.getName().charAt(0)));
            binding.tvBrandInitial.setText(initial);
            binding.tvBrandName.setText(brand.getName());

            String category = brand.getCategory() == null ? "" : brand.getCategory().trim();
            binding.tvBrandCategory.setText(category);
            binding.tvBrandCategory.setVisibility(category.isEmpty() ? View.GONE : View.VISIBLE);

            String notes = brand.getNotes() == null ? "" : brand.getNotes().trim();
            binding.tvBrandNotes.setText(notes);
            binding.tvBrandNotes.setVisibility(notes.isEmpty() ? View.GONE : View.VISIBLE);

            binding.getRoot().setOnClickListener(v -> listener.onView(brand));
            binding.btnEditBrand.setOnClickListener(v -> listener.onEdit(brand));
            binding.btnDeleteBrand.setOnClickListener(v -> listener.onDelete(brand));
        }
    }
}
