package com.familygrid.app.ui.family;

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
import com.familygrid.app.data.local.FamilyMemberEntity;
import com.familygrid.app.databinding.DialogAddMemberBinding;
import com.familygrid.app.databinding.FragmentListBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

public class FamilyFragment extends Fragment {

    private FragmentListBinding binding;
    private FamilyViewModel viewModel;
    private FamilyMemberAdapter adapter;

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
        viewModel = new ViewModelProvider(this).get(FamilyViewModel.class);

        adapter = new FamilyMemberAdapter(new FamilyMemberAdapter.OnMemberActionListener() {
            @Override
            public void onView(@NonNull FamilyMemberEntity member) {
                Bundle args = new Bundle();
                args.putLong(MemberProfileFragment.ARG_MEMBER_ID, member.getId());
                if (getView() != null) {
                    androidx.navigation.Navigation.findNavController(getView())
                            .navigate(R.id.memberProfileFragment, args);
                }
            }

            @Override
            public void onEdit(@NonNull FamilyMemberEntity member) {
                showMemberFormDialog(member);
            }

            @Override
            public void onDelete(@NonNull FamilyMemberEntity member) {
                showDeleteConfirmation(member);
            }
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);
        binding.tvEmptyState.setText(R.string.empty_members);
        binding.fabAdd.setContentDescription(getString(R.string.add_member));

        viewModel.getMembers().observe(getViewLifecycleOwner(), members -> {
            adapter.submitList(members);
            binding.tvEmptyState.setVisibility(members.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.fabAdd.setOnClickListener(v ->
                androidx.navigation.Navigation.findNavController(v).navigate(R.id.addMemberFragment)
        );
    }

    private void showViewMemberDialog(@NonNull FamilyMemberEntity member) {
        StringBuilder details = new StringBuilder();
        details.append("Relationship: ").append(member.getRole()).append("\n");
        if (member.getAgeOrDob() != null && !member.getAgeOrDob().isEmpty()) {
            details.append("Age / DOB: ").append(member.getAgeOrDob()).append("\n");
        }
        if (member.getNotes() != null && !member.getNotes().isEmpty()) {
            details.append("Notes: ").append(member.getNotes()).append("\n");
        }
        details.append("Phone: ").append(
                member.getPhone() == null || member.getPhone().isEmpty() ? "Not provided" : member.getPhone()
        ).append("\n");
        details.append("Email: ").append(
                member.getEmail() == null || member.getEmail().isEmpty() ? "Not provided" : member.getEmail()
        );

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(member.getFullName())
                .setMessage(details.toString())
                .setNeutralButton(R.string.action_delete, (d, w) -> showDeleteConfirmation(member))
                .setNegativeButton(R.string.action_edit, (d, w) -> showMemberFormDialog(member))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void showMemberFormDialog(@Nullable FamilyMemberEntity existing) {
        DialogAddMemberBinding dialogBinding = DialogAddMemberBinding.inflate(getLayoutInflater());
        boolean isEdit = existing != null;
        if (isEdit) {
            dialogBinding.etName.setText(existing.getFullName());
            dialogBinding.etRole.setText(existing.getRole());
            dialogBinding.etPhone.setText(existing.getPhone());
            dialogBinding.etEmail.setText(existing.getEmail());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isEdit ? R.string.edit_member : R.string.add_member)
                .setView(dialogBinding.getRoot())
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_save, (dialog, which) -> {
                    String name = textOf(dialogBinding.etName);
                    String role = textOf(dialogBinding.etRole);
                    String phone = textOf(dialogBinding.etPhone);
                    String email = textOf(dialogBinding.etEmail);

                    if (TextUtils.isEmpty(name)) {
                        Snackbar.make(binding.getRoot(), "Please enter a member name.", Snackbar.LENGTH_SHORT).show();
                        return;
                    }
                    String normalizedRole = TextUtils.isEmpty(role) ? "Member" : role;
                    if (isEdit) {
                        viewModel.updateMember(existing, name, normalizedRole, phone, email);
                        Snackbar.make(binding.getRoot(), "Member updated.", Snackbar.LENGTH_SHORT).show();
                    } else {
                        viewModel.addMember(name, normalizedRole, phone, email);
                        Snackbar.make(binding.getRoot(), "Member added.", Snackbar.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showDeleteConfirmation(@NonNull FamilyMemberEntity member) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage("Are you sure you want to delete \"" + member.getFullName() + "\"?")
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    viewModel.deleteMember(member);
                    Snackbar.make(binding.getRoot(), member.getFullName() + " deleted.", Snackbar.LENGTH_SHORT).show();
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
