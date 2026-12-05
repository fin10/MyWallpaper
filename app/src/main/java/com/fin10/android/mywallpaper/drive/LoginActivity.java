package com.fin10.android.mywallpaper.drive;

import android.content.Intent;
import android.os.Bundle;

import com.fin10.android.mywallpaper.R;
import com.google.android.gms.auth.api.identity.AuthorizationRequest;
import com.google.android.gms.auth.api.identity.AuthorizationResult;
import com.google.android.gms.auth.api.identity.Identity;
import com.google.android.gms.auth.api.identity.RevokeAccessRequest;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.common.api.ApiException;
import com.google.api.services.drive.DriveScopes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.result.IntentSenderRequest;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public final class LoginActivity extends AppCompatActivity {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginActivity.class);
    private static final String ACTION_AUTHORIZE = "authorize-drive";
    private static final String ACTION_DISCONNECT = "disconnect-drive";
    private ActivityResultLauncher<IntentSenderRequest> authorizationResolutionLauncher;

    @NonNull
    public static Intent createLoginIntent(@NonNull android.content.Context context) {
        return new Intent(context, LoginActivity.class).setAction(ACTION_AUTHORIZE);
    }

    @NonNull
    public static Intent createLogoutIntent(@NonNull android.content.Context context) {
        return new Intent(context, LoginActivity.class).setAction(ACTION_DISCONNECT);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authorizationResolutionLauncher = registerForActivityResult(
                new ActivityResultContracts.StartIntentSenderForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        try {
                            AuthorizationResult authorization = Identity.getAuthorizationClient(this)
                                    .getAuthorizationResultFromIntent(result.getData());
                            setResult(authorization.getAccessToken() == null ? RESULT_CANCELED : RESULT_OK);
                        } catch (ApiException e) {
                            LOGGER.error("Drive authorization failed.", e);
                            setResult(RESULT_CANCELED);
                        }
                    } else {
                        setResult(RESULT_CANCELED);
                    }
                    finish();
                });

        String action = getIntent().getAction();
        if (ACTION_AUTHORIZE.equals(action)) {
            AuthorizationRequest request = new AuthorizationRequest.Builder()
                    .setRequestedScopes(Collections.singletonList(new Scope(DriveScopes.DRIVE_FILE)))
                    .build();
            Identity.getAuthorizationClient(this).authorize(request)
                    .addOnSuccessListener(result -> handleAuthorizationResult(result))
                    .addOnFailureListener(e -> {
                        LOGGER.error("Unable to authorize Drive access.", e);
                        setResult(RESULT_CANCELED);
                        finish();
                    });
        } else if (ACTION_DISCONNECT.equals(action)) {
            RevokeAccessRequest request = RevokeAccessRequest.builder()
                    .setScopes(Collections.singletonList(new Scope(DriveScopes.DRIVE_FILE)))
                    .build();
            Identity.getAuthorizationClient(this).revokeAccess(request)
                    .addOnSuccessListener(result -> setResult(RESULT_OK))
                    .addOnFailureListener(e -> {
                        LOGGER.error("Unable to revoke Drive access.", e);
                        setResult(RESULT_CANCELED);
                    })
                    .addOnCompleteListener(task -> finish());
        } else {
            setResult(RESULT_CANCELED);
            finish();
        }
    }

    private void handleAuthorizationResult(@NonNull AuthorizationResult result) {
        if (result.hasResolution()) {
            IntentSenderRequest request = new IntentSenderRequest.Builder(result.getPendingIntent().getIntentSender()).build();
            // The launcher is registered before the authorization request is started.
            authorizationResolutionLauncher.launch(request);
        } else if (result.getAccessToken() != null) {
            setResult(RESULT_OK);
            finish();
        } else {
            setResult(RESULT_CANCELED);
            finish();
        }
    }
}
