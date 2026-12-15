package com.example.ebookapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

// Profile tab (Lab 6 fragment): user info, reader settings saved in
// SharedPreferences (Lab 8), and logout.
public class ProfileFragment extends Fragment {

    private SessionManager session;
    private TextView tvName, tvPhone;
    private String profileName = "";
    private String profilePhone = "";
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

        tvName = view.findViewById(R.id.tvProfileName);
        tvPhone = view.findViewById(R.id.tvProfilePhone);
        TextView tvEmail = view.findViewById(R.id.tvProfileEmail);
        TextView tvRole = view.findViewById(R.id.tvProfileRole);
        String name = new DBHelper(requireContext()).getUserName(session.getEmail());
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

        loadCloudProfile();

        Button btnEditProfile = view.findViewById(R.id.btnEditProfile);
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());

        Button btnReaders = view.findViewById(R.id.btnReaders);
        btnReaders.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ReadersActivity.class)));

        Button btnFeedback = view.findViewById(R.id.btnFeedback);
        btnFeedback.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), FeedbackActivity.class)));

        Button btnDeleteProfile = view.findViewById(R.id.btnDeleteProfile);
        btnDeleteProfile.setOnClickListener(v -> confirmDeleteProfile());

        Button btnLogout = view.findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            try { FirebaseAuth.getInstance().signOut(); } catch (Exception ignored) {}
            session.clearSession();
            Intent intent = new Intent(requireContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    // Lab 10: read the logged-in user's profile live from Firestore.
    private void loadCloudProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            tvPhone.setText("Phone: login as a reader to see cloud profile");
            return;
        }
        try {
            FirebaseFirestore.getInstance().collection("users")
                    .document(user.getUid())
                    .addSnapshotListener((doc, error) -> {
                        if (error != null || doc == null || !doc.exists()) {
                            return;
                        }
                        profileName = doc.getString("name") == null
                                ? "" : doc.getString("name");
                        profilePhone = doc.getString("phone") == null
                                ? "" : doc.getString("phone");
                        if (!profileName.isEmpty()) {
                            tvName.setText(profileName);
                        }
                        tvPhone.setText("Phone: " + (profilePhone.isEmpty()
                                ? "not added" : profilePhone));
                    });
        } catch (Exception e) {
            tvPhone.setText("Phone: could not load profile");
        }
    }

    // Lab 12 Update: edit name and phone, saved back to Firestore.
    private void showEditProfileDialog() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(requireContext(), "Login as a reader first",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 0);
        EditText etName = new EditText(requireContext());
        etName.setHint("Full name");
        etName.setText(profileName);
        EditText etPhone = new EditText(requireContext());
        etPhone.setHint("Phone number");
        etPhone.setText(profilePhone);
        layout.addView(etName);
        layout.addView(etPhone);

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit Profile")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Name cannot be empty",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Map<String, Object> update = new HashMap<>();
                    update.put("name", name);
                    update.put("phone", phone);
                    try {
                        FirebaseFirestore.getInstance().collection("users")
                                .document(user.getUid())
                                .update(update)
                                .addOnSuccessListener(unused -> Toast.makeText(
                                        requireContext(), "Profile updated",
                                        Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> Toast.makeText(
                                        requireContext(),
                                        "Update failed: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show());
                    } catch (Exception e) {
                        Toast.makeText(requireContext(),
                                "Update failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Lab 12 Delete: remove the Firestore profile after confirmation.
    private void confirmDeleteProfile() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(requireContext(), "Login as a reader first",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Profile")
                .setMessage("Delete your cloud profile from Firestore?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    try {
                        FirebaseFirestore.getInstance().collection("users")
                                .document(user.getUid())
                                .delete()
                                .addOnSuccessListener(unused -> {
                                    tvPhone.setText("Phone: profile deleted");
                                    Toast.makeText(requireContext(),
                                            "Profile deleted",
                                            Toast.LENGTH_SHORT).show();
                                })
                                .addOnFailureListener(e -> Toast.makeText(
                                        requireContext(),
                                        "Delete failed: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show());
                    } catch (Exception e) {
                        Toast.makeText(requireContext(),
                                "Delete failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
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
