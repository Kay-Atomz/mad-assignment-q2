package com.example.contactmanager;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ToggleButton;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.contactmanager.models.Contact;
import com.example.contactmanager.ValidationHelper.ValidationHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    // SharedPreferences constants
    private static final String PREFS_NAME = "ContactPrefs";
    private static final String KEY_NAME = "contact_name";
    private static final String KEY_PHONE = "contact_phone";
    private static final String KEY_EMAIL = "contact_email";

    // UI Components
    private TextInputLayout nameInputLayout, phoneInputLayout, emailInputLayout;
    private TextInputEditText nameEditText, phoneEditText, emailEditText;
    private ToggleButton toggleMode;
    private Button saveButton, clearButton;

    // SharedPreferences
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Initialize UI components
        initializeViews();

        // Setup listeners
        setupListeners();

        // Load saved contact
        loadSavedContact();

        // Set initial mode to view
        setViewMode(false);
    }

    private void initializeViews() {
        nameInputLayout = findViewById(R.id.nameInputLayout);
        phoneInputLayout = findViewById(R.id.phoneInputLayout);
        emailInputLayout = findViewById(R.id.emailInputLayout);

        nameEditText = findViewById(R.id.nameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        emailEditText = findViewById(R.id.emailEditText);

        toggleMode = findViewById(R.id.toggleMode);
        saveButton = findViewById(R.id.saveButton);
        clearButton = findViewById(R.id.clearButton);
    }

    private void setupListeners() {
        // Toggle button listener
        toggleMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            setViewMode(isChecked);
            String message = isChecked ? getString(R.string.info_edit_mode) : getString(R.string.info_view_mode);
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        });

        // Save button listener
        saveButton.setOnClickListener(v -> saveContact());

        // Clear button listener
        clearButton.setOnClickListener(v -> showClearConfirmationDialog());

        // Real-time validation listeners
        setupRealtimeValidation();
    }

    private void setupRealtimeValidation() {
        // Name field validation
        nameEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ValidationHelper.ValidationResult result = ValidationHelper.validateName(s.toString());
                if (!result.isValid() && s.length() > 0) {
                    nameInputLayout.setError(result.getErrorMessage());
                } else {
                    nameInputLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Phone field validation
        phoneEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ValidationHelper.ValidationResult result = ValidationHelper.validatePhone(s.toString());
                if (!result.isValid() && s.length() > 0) {
                    phoneInputLayout.setError(result.getErrorMessage());
                } else {
                    phoneInputLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Email field validation
        emailEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                ValidationHelper.ValidationResult result = ValidationHelper.validateEmail(s.toString());
                if (!result.isValid() && s.length() > 0) {
                    emailInputLayout.setError(result.getErrorMessage());
                } else {
                    emailInputLayout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setViewMode(boolean editMode) {
        // Enable/disable input fields based on mode
        nameInputLayout.setEnabled(editMode);
        phoneInputLayout.setEnabled(editMode);
        emailInputLayout.setEnabled(editMode);

        nameEditText.setEnabled(editMode);
        phoneEditText.setEnabled(editMode);
        emailEditText.setEnabled(editMode);

        // Enable/disable buttons
        saveButton.setEnabled(editMode);

        // Change background alpha for visual feedback
        float alpha = editMode ? 1.0f : 0.6f;
        nameInputLayout.setAlpha(alpha);
        phoneInputLayout.setAlpha(alpha);
        emailInputLayout.setAlpha(alpha);
    }

    private boolean validateAllFields() {
        boolean isValid = true;

        // Validate name
        String name = nameEditText.getText().toString();
        ValidationHelper.ValidationResult nameResult = ValidationHelper.validateName(name);
        if (!nameResult.isValid()) {
            nameInputLayout.setError(nameResult.getErrorMessage());
            isValid = false;
        } else {
            nameInputLayout.setError(null);
        }

        // Validate phone
        String phone = phoneEditText.getText().toString();
        ValidationHelper.ValidationResult phoneResult = ValidationHelper.validatePhone(phone);
        if (!phoneResult.isValid()) {
            phoneInputLayout.setError(phoneResult.getErrorMessage());
            isValid = false;
        } else {
            phoneInputLayout.setError(null);
        }

        // Validate email
        String email = emailEditText.getText().toString();
        ValidationHelper.ValidationResult emailResult = ValidationHelper.validateEmail(email);
        if (!emailResult.isValid()) {
            emailInputLayout.setError(emailResult.getErrorMessage());
            isValid = false;
        } else {
            emailInputLayout.setError(null);
        }

        return isValid;
    }

    private void saveContact() {
        // Validate all fields
        if (!validateAllFields()) {
            Toast.makeText(this, "Please correct the errors before saving", Toast.LENGTH_LONG).show();
            return;
        }

        // Get input values
        String name = nameEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();

        // Save to SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_NAME, name);
        editor.putString(KEY_PHONE, phone);
        editor.putString(KEY_EMAIL, email);
        boolean saved = editor.commit();

        if (saved) {
            Toast.makeText(this, getString(R.string.success_save), Toast.LENGTH_LONG).show();

            // Switch to view mode
            toggleMode.setChecked(false);
            setViewMode(false);
        } else {
            Toast.makeText(this, "Failed to save contact", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadSavedContact() {
        // Retrieve saved contact from SharedPreferences
        String name = sharedPreferences.getString(KEY_NAME, "");
        String phone = sharedPreferences.getString(KEY_PHONE, "");
        String email = sharedPreferences.getString(KEY_EMAIL, "");

        // Create contact object
        Contact contact = new Contact(name, phone, email);

        // Display contact if exists
        if (!contact.isEmpty()) {
            nameEditText.setText(name);
            phoneEditText.setText(phone);
            emailEditText.setText(email);
        } else {
            Toast.makeText(this, getString(R.string.info_no_contact), Toast.LENGTH_SHORT).show();
        }
    }

    private void showClearConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Contact")
                .setMessage("Are you sure you want to clear all contact information?")
                .setPositiveButton("Yes", (dialog, which) -> clearContact())
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void clearContact() {
        // Clear SharedPreferences
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        // Clear input fields
        nameEditText.setText("");
        phoneEditText.setText("");
        emailEditText.setText("");

        // Clear errors
        nameInputLayout.setError(null);
        phoneInputLayout.setError(null);
        emailInputLayout.setError(null);

        // Switch to edit mode
        toggleMode.setChecked(true);
        setViewMode(true);

        Toast.makeText(this, getString(R.string.success_clear), Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Auto-save if in edit mode and fields are valid
        if (toggleMode.isChecked() && validateAllFields()) {
            saveContact();
        }
    }
}