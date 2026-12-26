package com.familygrid.app.ui.family;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.databinding.ItemMemberBinding;

import java.util.ArrayList;
import java.util.List;

public class FamilyMemberAdapter extends RecyclerView.Adapter<FamilyMemberAdapter.MemberViewHolder> {

    public interface OnMemberActionListener {
        void onView(@NonNull FamilyMemberEntity member);
        void onEdit(@NonNull FamilyMemberEntity member);
        void onDelete(@NonNull FamilyMemberEntity member);
    }

    private final List<FamilyMemberEntity> items = new ArrayList<>();
    private final OnMemberActionListener listener;

    public FamilyMemberAdapter(@NonNull OnMemberActionListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<FamilyMemberEntity> members) {
        items.clear();
        items.addAll(members);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMemberBinding binding = ItemMemberBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new MemberViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class MemberViewHolder extends RecyclerView.ViewHolder {
        private final ItemMemberBinding binding;

        MemberViewHolder(@NonNull ItemMemberBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull FamilyMemberEntity member) {
            String initial = member.getFullName().isEmpty()
                    ? "?"
                    : String.valueOf(Character.toUpperCase(member.getFullName().charAt(0)));
            binding.tvInitial.setText(initial);
            binding.tvName.setText(member.getFullName());
            binding.tvRole.setText(member.getRole());

            String contact = (member.getPhone() != null && !member.getPhone().isEmpty())
                    ? member.getPhone()
                    : (member.getEmail() != null ? member.getEmail() : "");
            binding.tvContact.setText(contact);
            binding.tvContact.setVisibility(contact.isEmpty() ? View.GONE : View.VISIBLE);

            binding.getRoot().setOnClickListener(v -> listener.onView(member));
            binding.btnEditMember.setOnClickListener(v -> listener.onEdit(member));
            binding.btnDeleteMember.setOnClickListener(v -> listener.onDelete(member));
        }
    }
}
