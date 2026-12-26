package com.familygrid.app.ui.events;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familygrid.app.data.local.FamilyEventEntity;
import com.familygrid.app.databinding.ItemEventBinding;

import java.util.ArrayList;
import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventActionListener {
        void onDelete(@NonNull FamilyEventEntity event);
    }

    private final List<FamilyEventEntity> items = new ArrayList<>();
    private final OnEventActionListener listener;

    public EventAdapter(@NonNull OnEventActionListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<FamilyEventEntity> events) {
        items.clear();
        items.addAll(events);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventBinding binding = ItemEventBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new EventViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class EventViewHolder extends RecyclerView.ViewHolder {
        private final ItemEventBinding binding;

        EventViewHolder(@NonNull ItemEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull FamilyEventEntity event) {
            binding.tvEventTitle.setText(event.getTitle());
            binding.tvEventDate.setText(event.getDateLabel());
            String location = event.getLocation() == null ? "" : event.getLocation();
            binding.tvEventLocation.setText(location);
            binding.tvEventLocation.setVisibility(location.isEmpty() ? View.GONE : View.VISIBLE);

            String notes = event.getNotes() == null ? "" : event.getNotes();
            binding.tvEventNotes.setText(notes);
            binding.tvEventNotes.setVisibility(notes.isEmpty() ? View.GONE : View.VISIBLE);

            binding.btnDeleteEvent.setOnClickListener(v -> listener.onDelete(event));
        }
    }
}
