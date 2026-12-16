package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

// Profile tab: user info from the local SQLite database, reader settings
// saved in SharedPreferences, edit name, and logout.
public class ProfileFragment extends Fragment {

    private SessionManager session;
    private DBHelper db;
    private TextView tvName;
    private TextView[] fontChips;
    private final float[] fontSizes = {16f, 18f, 22f};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        session = new SessionManager(requireContext());
        db = new DBHelper(requireContext());

        tvName = view.findViewById(R.id.tvProfileName);
        TextView tvEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvRole = view.findViewById(R.id.tvProfileRole);
        String name = db.getUserName(session.getEmail());
        tvName.setText(name.isEmpty() ? "Reader" : name);
        tvEmail.setText(session.getEmail());
        tvRole.setText("Role: " + session.getRole());

        fontChips = new TextView[]{
                view.findViewById(R.id.chipFontSmall),
                view.findViewById(R.id.chipFontMedium),
                view.findViewById(R.id.chipFontLarge)
        };
        for (int i = 0; i < fontChips.length; i++) {
            final int index = i;
            fontChips[i].setOnClickListener(v -> {
                session.saveReaderFontSize(fontSizes[index]);
                updateFontChips();
                Toast.makeText(requireContext(), "Font size saved", Toast.LENGTH_SHORT).show();
            });
        }
        updateFontChips();

        Switch switchNight = view.findViewById(R.id.switchNight);
        switchNight.setChecked(session.isNightModeDefault());
        switchNight.setOnCheckedChangeListener((button, isChecked) -> {
            session.saveNightModeDefault(isChecked);
            Toast.makeText(requireContext(),
                    isChecked ? "Night mode on by default" : "Night mode off by default",
                    Toast.LENGTH_SHORT).show();
        });

        Button btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnEditProfile.setOnClickListener(v -> showEditNameDialog());

        Button btnLogout = view.findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            session.clearSession();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    // Edit the display name and save it back to SQLite (update operation).
    private void showEditNameDialog() {
        EditText etName = new EditText(requireContext());
        etName.setHint("Full name");
        etName.setText(tvName.getText().toString());
        etName.setPadding(48, 24, 48, 0);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile")
                .setView(etName)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Name cannot be empty",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    db.updateUserName(session.getEmail(), name);
                    tvName.setText(name);
                    Toast.makeText(requireContext(), "Profile updated",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateFontChips() {
        float saved = session.getReaderFontSize();
        for (int i = 0; i < fontChips.length; i++) {
            boolean selected = fontSizes[i] == saved;
            fontChips[i].setBackgroundResource(selected
                    ? R.drawable.bg_chip_selected : R.drawable.bg_chip);
            fontChips[i].setTextColor(ContextCompat.getColor(requireContext(),
                    selected ? R.color.ebook_white : R.color.ebook_primary));
        }
    }
}
