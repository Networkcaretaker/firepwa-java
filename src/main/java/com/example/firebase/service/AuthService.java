package com.example.firebase.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.stereotype.Service;

// @Service marks this as a business-logic bean.
// Spring creates one instance and injects it wherever it's needed (dependency injection).
// In Node.js you'd typically export a plain object or class; Spring wires it automatically.
@Service
public class AuthService {

    /**
     * Verifies a Firebase ID token sent by the client.
     *
     * The client (web/mobile app) signs in via Firebase SDK and gets an ID token.
     * They send it in the Authorization header: "Bearer <token>"
     * This method validates that token with Firebase and returns the decoded user info.
     *
     * @param idToken the raw JWT string from the Authorization header
     * @return FirebaseToken containing uid, email, and other claims
     * @throws FirebaseAuthException if the token is invalid or expired
     */
    public FirebaseToken verifyToken(String idToken) throws FirebaseAuthException {
        // FirebaseAuth.getInstance() returns the singleton Firebase Auth client
        // checkRevoked=true also checks if the user has been disabled or token revoked
        return FirebaseAuth.getInstance().verifyIdToken(idToken, true);
    }

    /**
     * Helper to extract just the UID from a token string.
     * Useful when you only need to know WHO is making the request.
     */
    public String getUidFromToken(String idToken) throws FirebaseAuthException {
        FirebaseToken decoded = verifyToken(idToken);
        return decoded.getUid();
    }
}
