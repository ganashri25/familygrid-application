package com.familygrid.app.ui.events;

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
import com.familygrid.app.databinding.DialogAddEventBinding;
import com.familygrid.app.databinding.FragmentListBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class EventsFragment extends Fragment {

    private FragmentListBinding binding;
    private EventsViewModel viewModel;
    private EventAdapter adapter;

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
        viewModel = new ViewModelProvider(this).get(EventsViewModel.class);

        adapter = new EventAdapter(event -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Event")
                .setMessage("Delete \"" + event.getTitle() + "\"?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> viewModel.deleteEvent(event))
                .show());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
        binding.tvEmptyState.setText(R.string.empty_events);
        binding.fabAdd.setContentDescription(getString(R.string.add_event));

        viewModel.getEvents().observe(getViewLifecycleOwner(), events -> {
            adapter.submitList(events);
            binding.tvEmptyState.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.fabAdd.setOnClickListener(v -> showAddEventDialog());
    }

    private void showAddEventDialog() {
        DialogAddEventBinding dialogBinding = DialogAddEventBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.add_event)
                .setView(dialogBinding.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String title = textOf(dialogBinding.etTitle);
                    String date = textOf(dialogBinding.etDate);
                    String location = textOf(dialogBinding.etLocation);
                    String notes = textOf(dialogBinding.etNotes);
                    if (!TextUtils.isEmpty(title)) {
                        viewModel.addEvent(title, TextUtils.isEmpty(date) ? "Upcoming" : date, location, notes);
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
