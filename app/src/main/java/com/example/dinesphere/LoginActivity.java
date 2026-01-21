package com.example.dinesphere;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin, buttonLoginWithGoogle;
    private TextView textViewRegister, textViewForgotPassword;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private GoogleSignInClient mGoogleSignInClient;
    private ProgressDialog loadingDialog;
    private static final int RC_SIGN_IN = 9001;
    private final String DB_URL = "https://dinesphere-20fee-default-rtdb.firebaseio.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance(DB_URL).getReference();

        loadingDialog = new ProgressDialog(this);
        loadingDialog.setMessage("Verifying Identity...");
        loadingDialog.setCancelable(false);

        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonLogin = findViewById(R.id.buttonLogin);
        buttonLoginWithGoogle = findViewById(R.id.buttonLoginWithGoogle);
        textViewRegister = findViewById(R.id.tvGoToRegister); 
        textViewForgotPassword = findViewById(R.id.textViewForgotPassword);

        textViewForgotPassword.setOnClickListener(v -> showFancyForgotPasswordDialog());

        buttonLogin.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();
            if (!TextUtils.isEmpty(email) && !TextUtils.isEmpty(password)) {
                loginUser(email, password);
            }
        });

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id)) 
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        buttonLoginWithGoogle.setOnClickListener(v -> signInWithGoogle());
        textViewRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void showFancyForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_forgot_password, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();
        EditText emailInput = dialogView.findViewById(R.id.etForgotEmail);
        dialogView.findViewById(R.id.btnSendResetLink).setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            if (!TextUtils.isEmpty(email)) {
                mAuth.sendPasswordResetEmail(email).addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Reset link sent!", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                });
            }
        });
        dialogView.findViewById(R.id.btnCancelForgot).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void loginUser(String email, String password) {
        loadingDialog.show();
        mAuth.signInWithEmailAndPassword(email, password).addOnSuccessListener(authResult -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                user.reload().addOnSuccessListener(aVoid -> {
                    if (user.isEmailVerified()) {
                        checkUserPin(user);
                    } else {
                        loadingDialog.dismiss();
                        Toast.makeText(this, "Please verify your email first.", Toast.LENGTH_LONG).show();
                        mAuth.signOut();
                    }
                });
            }
        }).addOnFailureListener(e -> {
            loadingDialog.dismiss();
            Toast.makeText(this, "Login Failed", Toast.LENGTH_SHORT).show();
        });
    }

    private void signInWithGoogle() {
        mGoogleSignInClient.signOut().addOnCompleteListener(this, task -> {
            startActivityForResult(mGoogleSignInClient.getSignInIntent(), RC_SIGN_IN);
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account != null) {
                    loadingDialog.show();
                    firebaseAuthWithGoogle(account.getIdToken());
                }
            } catch (ApiException e) {
                Log.e("GoogleLogin", "Error: " + e.getStatusCode());
                Toast.makeText(this, "Connection failed", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential).addOnSuccessListener(authResult -> {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user != null) {
                checkUserPin(user);
            }
        }).addOnFailureListener(e -> {
            loadingDialog.dismiss();
            Toast.makeText(this, "Identity Sync Failed", Toast.LENGTH_SHORT).show();
        });
    }

    private void checkUserPin(FirebaseUser firebaseUser) {
        String userId = firebaseUser.getUid();
        mDatabase.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user == null) {
                    // New user from Google
                    final User newUser = new User(userId, firebaseUser.getDisplayName(), firebaseUser.getEmail(), "N/A");
                    mDatabase.child("users").child(userId).setValue(newUser);
                    loadingDialog.dismiss();
                    showSetPinDialog(newUser);
                } else if (user.securityPin == null || user.securityPin.equals("none")) {
                    loadingDialog.dismiss();
                    showSetPinDialog(user);
                } else {
                    loadingDialog.dismiss();
                    showVerifyPinDialog(user);
                }
            }
            @Override public void onCancelled(@NonNull DatabaseError error) { loadingDialog.dismiss(); }
        });
    }

    private void showSetPinDialog(final User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_set_pin, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();
        dialog.setCancelable(false);

        final EditText pinEt = dialogView.findViewById(R.id.etNewPin);
        dialogView.findViewById(R.id.btnSavePin).setOnClickListener(v -> {
            String pin = pinEt.getText().toString();
            if (pin.length() == 4) {
                user.securityPin = pin;
                mDatabase.child("users").child(user.userId).child("securityPin").setValue(pin);
                dialog.dismiss();
                logSecurityAlert(user);
                proceedToMain(user);
            } else {
                Toast.makeText(this, "Enter a 4-digit PIN", Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }

    private void showVerifyPinDialog(final User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_verify_pin, null);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();
        dialog.setCancelable(false);

        final EditText pinEt = dialogView.findViewById(R.id.etVerifyPin);
        dialogView.findViewById(R.id.btnConfirmPin).setOnClickListener(v -> {
            String pin = pinEt.getText().toString();
            if (user.securityPin.equals(pin)) {
                dialog.dismiss();
                logSecurityAlert(user);
                proceedToMain(user);
            } else {
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }

    private void logSecurityAlert(User user) {
        // Record login info in database for security history
        String device = Build.MANUFACTURER + " " + Build.MODEL;
        Map<String, Object> alert = new HashMap<>();
        alert.put("time", System.currentTimeMillis());
        alert.put("device", device);
        alert.put("status", "Successful Login");
        mDatabase.child("security_logs").child(user.userId).push().setValue(alert);
    }

    private void proceedToMain(User user) {
        SharedPreferences.Editor editor = getSharedPreferences("user_prefs", MODE_PRIVATE).edit();
        editor.putString("user_full_name", user.fullName);
        editor.putString("user_email", user.email);
        editor.putBoolean("is_logged_in", true);
        editor.apply();
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}
