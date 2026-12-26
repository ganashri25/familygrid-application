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
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.familygrid.app.R;
import com.familygrid.app.databinding.FragmentAddMemberBinding;
import com.google.android.material.snackbar.Snackbar;

/**
 * Dedicated page for adding a new family member (Name, Relationship, Age/DOB, Notes).
 * Immediately navigates to the Family Members page after saving so LiveData shows the new record.
 */
public class AddMemberFragment extends Fragment {

    private FragmentAddMemberBinding binding;
    private FamilyViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddMemberBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(FamilyViewModel.class);

        NavController navController = Navigation.findNavController(view);

        binding.btnCancel.setOnClickListener(v -> navController.navigateUp());
        binding.btnSaveMember.setOnClickListener(v -> saveMember(navController));
    }

    private void saveMember(@NonNull NavController navController) {
        String name = textOf(binding.etMemberName);
        String relationship = textOf(binding.etRelationship);
        String ageOrDob = textOf(binding.etAgeOrDob);
        String notes = textOf(binding.etNotes);

        binding.tilMemberName.setError(null);
        binding.tilRelationship.setError(null);

        boolean valid = true;
        if (TextUtils.isEmpty(name)) {
            binding.tilMemberName.setError(getString(R.string.error_invalid_name));
            valid = false;
        }
        if (TextUtils.isEmpty(relationship)) {
            binding.tilRelationship.setError("Please enter relationship (e.g. Parent, Child)");
            valid = false;
        }
        if (!valid) {
            return;
        }

        viewModel.addMemberDetails(name, relationship, ageOrDob, notes);
        Snackbar.make(binding.getRoot(), name + " added to Family Members.", Snackbar.LENGTH_SHORT).show();

        // Ensure we land directly on Family Members page and see the new member immediately
        if (!navController.popBackStack(R.id.familyFragment, false)) {
            navController.navigate(R.id.familyFragment);
        }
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
