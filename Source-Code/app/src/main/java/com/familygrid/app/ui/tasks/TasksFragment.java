package com.familygrid.app.ui.tasks;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.familygrid.app.R;
import com.familygrid.app.data.local.FamilyTaskEntity;
import com.familygrid.app.databinding.DialogAddTaskBinding;
import com.familygrid.app.databinding.FragmentListBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class TasksFragment extends Fragment {

    private FragmentListBinding binding;
    private TasksViewModel viewModel;
    private TaskAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(TasksViewModel.class);

        adapter = new TaskAdapter(new TaskAdapter.OnTaskActionListener() {
            @Override
            public void onToggleCompleted(@NonNull FamilyTaskEntity task, boolean completed) {
                viewModel.setTaskCompleted(task, completed);
            }

            @Override
            public void onDelete(@NonNull FamilyTaskEntity task) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Delete Task")
                        .setMessage("Delete \"" + task.getTitle() + "\"?")
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(R.string.action_delete, (dialog, which) -> viewModel.deleteTask(task))
                        .show();
            }
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
        binding.tvEmptyState.setText(R.string.empty_tasks);
        binding.fabAdd.setContentDescription(getString(R.string.add_task));

        viewModel.getTasks().observe(getViewLifecycleOwner(), tasks -> {
            adapter.submitList(tasks);
            binding.tvEmptyState.setVisibility(tasks.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.fabAdd.setOnClickListener(v -> showAddTaskDialog());
    }

    private void showAddTaskDialog() {
        DialogAddTaskBinding dialogBinding = DialogAddTaskBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_task)
                .setView(dialogBinding.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String title = textOf(dialogBinding.etTitle);
                    String assigned = textOf(dialogBinding.etAssignedTo);
                    String due = textOf(dialogBinding.etDue);
                    if (!TextUtils.isEmpty(title)) {
                        viewModel.addTask(title, assigned, TextUtils.isEmpty(due) ? "Anytime" : due);
                    }
                })
                .show();
    }

    private String textOf(android.widget.EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
