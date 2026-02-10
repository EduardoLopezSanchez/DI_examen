package com.example.aula.data;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthRepository {

    public interface AuthCallback {
        void onSuccess();

        void onError(int messageResId);
    }

    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    @Nullable
    public String getUID() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public void login(String email, String pass, AuthCallback cb) {
        auth.signInWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful())
                        cb.onSuccess();
                    else
                        cb.onError(parseAuthError(task.getException()));
                });
    }

    public void register(String email, String pass, AuthCallback cb) {
        auth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful())
                        cb.onSuccess();
                    else
                        cb.onError(parseAuthError(task.getException()));
                });

    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    public void logout() {
        auth.signOut();
    }

    private int parseAuthError(Exception e) {
        if (e == null)
            return com.example.aula.R.string.error_unknown;
        String msg = e.getMessage();
        if (msg != null) {
            if (msg.contains("password") && msg.contains("invalid"))
                return com.example.aula.R.string.error_invalid_credentials;
            if (msg.contains("no user record"))
                return com.example.aula.R.string.error_user_not_found;
            if (msg.contains("email address is already in use"))
                return com.example.aula.R.string.error_email_already_in_use;
            if (msg.contains("network error"))
                return com.example.aula.R.string.error_network;
        }
        return com.example.aula.R.string.error_operation_failed;
    }
}
