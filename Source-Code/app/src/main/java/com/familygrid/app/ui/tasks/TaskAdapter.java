package com.familygrid.app.ui.tasks;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.familygrid.app.data.local.FamilyTaskEntity;
import com.familygrid.app.databinding.ItemTaskBinding;

import java.util.ArrayList;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface OnTaskActionListener {
        void onToggleCompleted(@NonNull FamilyTaskEntity task, boolean completed);
        void onDelete(@NonNull FamilyTaskEntity task);
    }

    private final List<FamilyTaskEntity> items = new ArrayList<>();
    private final OnTaskActionListener listener;

    public TaskAdapter(@NonNull OnTaskActionListener listener) {
        this.listener = listener;
    }

    public void submitList(@NonNull List<FamilyTaskEntity> tasks) {
        items.clear();
        items.addAll(tasks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTaskBinding binding = ItemTaskBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new TaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final ItemTaskBinding binding;

        TaskViewHolder(@NonNull ItemTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(@NonNull FamilyTaskEntity task) {
            binding.cbTaskDone.setOnCheckedChangeListener(null);
            binding.cbTaskDone.setChecked(task.isCompleted());
            binding.tvTaskTitle.setText(task.getTitle());

            if (task.isCompleted()) {
                binding.tvTaskTitle.setPaintFlags(binding.tvTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                binding.tvTaskTitle.setPaintFlags(binding.tvTaskTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            }

            String assigned = task.getAssignedTo() == null ? "" : task.getAssignedTo();
            String due = task.getDueLabel() == null ? "" : task.getDueLabel();
            String meta;
            if (!assigned.isEmpty() && !due.isEmpty()) {
                meta = assigned + " • " + due;
            } else {
                meta = assigned + due;
            }
            binding.tvTaskMeta.setText(meta);
            binding.tvTaskMeta.setVisibility(meta.isEmpty() ? View.GONE : View.VISIBLE);

            binding.cbTaskDone.setOnCheckedChangeListener((buttonView, isChecked) ->
                    listener.onToggleCompleted(task, isChecked));
            binding.btnDeleteTask.setOnClickListener(v -> listener.onDelete(task));
        }
    }
}
