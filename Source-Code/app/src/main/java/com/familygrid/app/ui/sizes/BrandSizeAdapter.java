package com.familygrid.app.ui.sizes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familygrid.app.data.local.MemberBrandSizeEntity;
import com.familygrid.app.databinding.ItemBrandSizeBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BrandSizeAdapter extends RecyclerView.Adapter<BrandSizeAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(@NonNull MemberBrandSizeEntity entity);
        void onDelete(@NonNull MemberBrandSizeEntity entity);
    }

    private final List<MemberBrandSizeEntity> items = new ArrayList<>();
    private final Map<Long, String> memberNames = new HashMap<>();
    private final Listener listener;

    public BrandSizeAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void setMemberNames(@NonNull Map<Long, String> map) {
        memberNames.clear();
        memberNames.putAll(map);
        notifyDataSetChanged();
    }

    public void submitList(@NonNull List<MemberBrandSizeEntity> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemBrandSizeBinding.inflate(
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
        private final ItemBrandSizeBinding binding;

        ViewHolder(@NonNull ItemBrandSizeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull MemberBrandSizeEntity entity) {
            String memberName = memberNames.get(entity.getMemberId());
            if (memberName == null) {
                memberName = "Member #" + entity.getMemberId();
            }

            // Clear hierarchy: Family Member → Brand → Clothing Type → Size
            binding.tvSizeHierarchy.setText(
                    memberName + "  →  " + entity.getBrandName()
                            + "  →  " + entity.getItemType()
                            + "  →  " + entity.getSizeLabel()
            );

            binding.tvSizeBadge.setText(entity.getSizeLabel());
            binding.tvBrandAndType.setText(entity.getBrandName() + " • " + entity.getItemType());

            String date = entity.getRecordedDate() == null ? "" : entity.getRecordedDate().trim();
            binding.tvMemberAndDate.setText(date.isEmpty() ? memberName : memberName + "  •  " + date);

            StringBuilder meta = new StringBuilder();
            if (entity.getMeasurement() != null && !entity.getMeasurement().trim().isEmpty()) {
                meta.append("Measurement: ").append(entity.getMeasurement().trim());
            }
            if (entity.getFitNote() != null && !entity.getFitNote().trim().isEmpty()) {
                if (meta.length() > 0) {
                    meta.append("  •  ");
                }
                meta.append(entity.getFitNote().trim());
            }
            String metaStr = meta.toString();
            binding.tvSizeMeta.setText(metaStr);
            binding.tvSizeMeta.setVisibility(metaStr.isEmpty() ? View.GONE : View.VISIBLE);

            binding.btnEditSize.setOnClickListener(v -> listener.onEdit(entity));
            binding.btnDeleteSize.setOnClickListener(v -> listener.onDelete(entity));
        }
    }
}
