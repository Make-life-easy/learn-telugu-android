package com.learntelugu.android.auth

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.learntelugu.android.CurrentActivity
import com.learntelugu.android.R
import com.learntelugu.core.common.auth.AuthService
import com.learntelugu.core.common.auth.SignInResult
import com.learntelugu.core.common.result.AppError
import kotlinx.coroutines.tasks.await

/** Google account picker (Credential Manager) → Firebase Auth. The backend verifies the Firebase ID token. */
internal class FirebaseAuthService(
    private val context: Context,
    private val currentActivity: CurrentActivity,
) : AuthService {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override suspend fun isSignedIn(): Boolean = auth.currentUser != null

    override suspend fun signIn(): SignInResult {
        val activity = currentActivity.activity
            ?: return SignInResult.Failed(AppError.Unknown(IllegalStateException("No visible screen")))
        // default_web_client_id comes from google-services.json (the OAuth "Web client").
        val option = GetSignInWithGoogleOption.Builder(context.getString(R.string.default_web_client_id)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()
        return try {
            signInToFirebase(CredentialManager.create(activity).getCredential(activity, request).credential)
        } catch (_: GetCredentialCancellationException) {
            SignInResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Google sign-in failed", e)
            SignInResult.Failed(AppError.Unknown(e))
        } catch (_: FirebaseNetworkException) {
            SignInResult.Failed(AppError.Network)
        } catch (e: FirebaseException) {
            Log.w(TAG, "Firebase sign-in failed", e)
            SignInResult.Failed(AppError.Unknown(e))
        }
    }

    private suspend fun signInToFirebase(credential: Credential): SignInResult {
        if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            return SignInResult.Failed(AppError.Unknown(IllegalStateException("Unexpected credential")))
        }
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        auth.signInWithCredential(GoogleAuthProvider.getCredential(googleIdToken, null)).await()
        return SignInResult.Success
    }

    /** Cached by Firebase and refreshed when it expires (tokens last 1 hour). */
    override suspend fun idToken(): String? = auth.currentUser?.getIdToken(false)?.await()?.token

    override suspend fun signOut() {
        auth.signOut()
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }

    private companion object {
        const val TAG = "LearnTeluguAuth"
    }
}
