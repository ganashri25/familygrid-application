package com.familygrid.app.ui.purchases;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familygrid.app.data.local.MemberPurchaseEntity;
import com.familygrid.app.databinding.ItemPurchaseBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PurchaseAdapter extends RecyclerView.Adapter<PurchaseAdapter.ViewHolder> {

    public interface Listener {
        void onView(@NonNull MemberPurchaseEntity purchase);
        void onEdit(@NonNull MemberPurchaseEntity purchase);
        void onDelete(@NonNull MemberPurchaseEntity purchase);
    }

    private final List<MemberPurchaseEntity> items = new ArrayList<>();
    private final Map<Long, String> memberNames = new HashMap<>();
    private final Listener listener;

    public PurchaseAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void setMemberNames(@NonNull Map<Long, String> map) {
        memberNames.clear();
        memberNames.putAll(map);
        notifyDataSetChanged();
    }

    public void submitList(@NonNull List<MemberPurchaseEntity> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemPurchaseBinding.inflate(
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
        private final ItemPurchaseBinding binding;

        ViewHolder(@NonNull ItemPurchaseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull MemberPurchaseEntity p) {
            binding.tvPurchaseTitle.setText(p.getBrandName() + " — " + p.getItemName());

            String member = memberNames.get(p.getMemberId());
            if (member == null) {
                member = "Member #" + p.getMemberId();
            }
            binding.tvPurchaseMemberSize.setText(member + "  •  Size " + p.getSizeLabel());

            StringBuilder meta = new StringBuilder();
            if (p.getPrice() != null && !p.getPrice().trim().isEmpty()) {
                meta.append("₹").append(p.getPrice().trim());
            }
            if (p.getPurchasedAt() != null && !p.getPurchasedAt().trim().isEmpty()) {
                if (meta.length() > 0) meta.append("  •  ");
                meta.append(p.getPurchasedAt().trim());
            }
            if (p.getNotes() != null && !p.getNotes().trim().isEmpty()) {
                if (meta.length() > 0) meta.append("\n");
                meta.append(p.getNotes().trim());
            }
            String metaStr = meta.toString();
            binding.tvPurchaseMeta.setText(metaStr);
            binding.tvPurchaseMeta.setVisibility(metaStr.isEmpty() ? View.GONE : View.VISIBLE);

            binding.getRoot().setOnClickListener(v -> listener.onView(p));
            binding.btnEditPurchase.setOnClickListener(v -> listener.onEdit(p));
            binding.btnDeletePurchase.setOnClickListener(v -> listener.onDelete(p));
        }
    }
}
