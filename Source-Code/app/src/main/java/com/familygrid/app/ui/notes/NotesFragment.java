package com.familygrid.app.ui.notes;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.familygrid.app.R;
import com.familygrid.app.data.local.NoteEntity;
import com.familygrid.app.databinding.DialogAddNoteBinding;
import com.familygrid.app.databinding.FragmentNotesBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Notes management page supporting notes linked to Members, Measurements, Brands, Sizes, and Purchases.
 * Supports Add, Edit, Category Filter, and Delete (with confirmation).
 */
public class NotesFragment extends Fragment {

    private static final String ALL_LABEL = "All";
    private static final List<String> ENTITY_TYPES = Arrays.asList(
            "Member", "Measurement", "Brand", "Size", "Purchase"
    );

    private FragmentNotesBinding binding;
    private NotesViewModel viewModel;
    private NoteAdapter adapter;
    private final List<NoteEntity> allNotes = new ArrayList<>();
    private String selectedFilter = ALL_LABEL;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentNotesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        adapter = new NoteAdapter(new NoteAdapter.Listener() {
            @Override
            public void onEdit(@NonNull NoteEntity note) {
                showNoteDialog(note);
            }

            @Override
            public void onDelete(@NonNull NoteEntity note) {
                showDeleteConfirmation(note);
            }
        });

        binding.rvNotes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNotes.setAdapter(adapter);

        List<String> filterOpts = new ArrayList<>();
        filterOpts.add(ALL_LABEL);
        filterOpts.addAll(ENTITY_TYPES);
        binding.actvFilterNoteType.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, filterOpts
        ));
        binding.actvFilterNoteType.setText(ALL_LABEL, false);
        binding.actvFilterNoteType.setOnItemClickListener((parent, v, pos, id) -> {
            selectedFilter = filterOpts.get(pos);
            applyFilter();
        });

        viewModel.getNotes().observe(getViewLifecycleOwner(), list -> {
            allNotes.clear();
            if (list != null) {
                allNotes.addAll(list);
            }
            applyFilter();
        });

        binding.fabAddNote.setOnClickListener(v -> showNoteDialog(null));
    }

    private void applyFilter() {
        if (binding == null) {
            return;
        }
        List<NoteEntity> filtered = new ArrayList<>();
        for (NoteEntity n : allNotes) {
            if (ALL_LABEL.equals(selectedFilter) || selectedFilter.equalsIgnoreCase(n.getEntityType())) {
                filtered.add(n);
            }
        }
        adapter.submitList(filtered);
        binding.tvEmptyNotes.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showNoteDialog(@Nullable NoteEntity existing) {
        DialogAddNoteBinding d = DialogAddNoteBinding.inflate(getLayoutInflater());
        boolean isEdit = existing != null;

        d.actvNoteType.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, ENTITY_TYPES
        ));
        d.actvNoteType.setText(isEdit ? existing.getEntityType() : "Member", false);

        if (isEdit) {
            d.etNoteRef.setText(existing.getEntityLabel());
            d.etNoteTitle.setText(existing.getTitle());
            d.etNoteContent.setText(existing.getContent());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isEdit ? "Edit Note" : "Add Note")
                .setView(d.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String type = d.actvNoteType.getText() == null ? "Member" : d.actvNoteType.getText().toString().trim();
                    String ref = textOf(d.etNoteRef);
                    String title = textOf(d.etNoteTitle);
                    String content = textOf(d.etNoteContent);
                    String now = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

                    if (TextUtils.isEmpty(title)) {
                        toast("Please enter a note title.");
                        return;
                    }
                    if (isEdit) {
                        existing.setEntityType(type.isEmpty() ? "Member" : type);
                        existing.setEntityLabel(ref);
                        existing.setTitle(title);
                        existing.setContent(content);
                        existing.setUpdatedAt(now);
                        viewModel.updateNote(existing);
                        toast("Note updated.");
                    } else {
                        viewModel.addNote(new NoteEntity(
                                type.isEmpty() ? "Member" : type,
                                ref,
                                title,
                                content,
                                now
                        ));
                        toast("Note saved.");
                    }
                })
                .show();
    }

    private void showDeleteConfirmation(@NonNull NoteEntity note) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Note")
                .setMessage("Delete \"" + note.getTitle() + "\"?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteNote(note);
                    toast("Note deleted.");
                })
                .show();
    }

    private String textOf(EditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void toast(String msg) {
        if (binding != null) {
            Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
