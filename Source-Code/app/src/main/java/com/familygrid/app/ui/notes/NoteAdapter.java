package com.familygrid.app.ui.notes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familygrid.app.data.local.NoteEntity;
import com.familygrid.app.databinding.ItemNoteBinding;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(@NonNull NoteEntity note);
        void onDelete(@NonNull NoteEntity note);
    }

    private final List<NoteEntity> items = new ArrayList<>();
    private final Listener listener;

    public NoteAdapter(@NonNull Listener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<NoteEntity> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemNoteBinding.inflate(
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
        private final ItemNoteBinding binding;

        ViewHolder(@NonNull ItemNoteBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull NoteEntity note) {
            String badge = note.getEntityLabel().isEmpty()
                    ? note.getEntityType()
                    : note.getEntityType() + " • " + note.getEntityLabel();
            binding.tvNoteBadge.setText(badge);
            binding.tvNoteTitle.setText(note.getTitle());
            binding.tvNoteContent.setText(note.getContent());
            binding.tvNoteContent.setVisibility(note.getContent().isEmpty() ? View.GONE : View.VISIBLE);
            binding.tvNoteDate.setText(note.getUpdatedAt() == null ? "" : note.getUpdatedAt());

            binding.btnEditNote.setOnClickListener(v -> listener.onEdit(note));
            binding.btnDeleteNote.setOnClickListener(v -> listener.onDelete(note));
        }
    }
}
