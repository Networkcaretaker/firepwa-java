package com.example.firebase.controller;

import com.example.firebase.service.AuthService;
import com.google.firebase.auth.FirebaseToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// @RestController = @Controller + @ResponseBody
// Every method automatically serializes its return value to JSON.
// Like express.Router() or a FastAPI APIRouter.
@RestController
@RequestMapping("/api/auth") // base path for all routes in this controller
public class AuthController {

    // @Autowired tells Spring to inject the AuthService singleton here.
    // In Node.js you'd import it; in Python you'd pass it in. Spring does it automatically.
    @Autowired
    private AuthService authService;

    /**
     * POST /api/auth/verify
     *
     * Verifies a Firebase ID token sent in the request body.
     * The client sends: { "idToken": "eyJhbGci..." }
     * This is useful to test that your auth flow works end-to-end.
     *
     * In a real app, you'd validate the token on every protected request
     * using a filter/interceptor (similar to Express middleware).
     */
    @PostMapping("/verify")
    public ResponseEntity<?> verifyToken(@RequestBody Map<String, String> body) {
        // @RequestBody deserializes the JSON body into a Java Map
        // Map<String, String> is like { [key: string]: string } in TypeScript
        String idToken = body.get("idToken");

        if (idToken == null || idToken.isBlank()) {
            // ResponseEntity lets you control status code + body
            // Like res.status(400).json({...}) in Express
            return ResponseEntity.badRequest().body(Map.of(
                "error", "idToken is required"
            ));
        }

        try {
            FirebaseToken decoded = authService.verifyToken(idToken);

            // Map.of() creates an immutable map — convenient for simple JSON responses
            return ResponseEntity.ok(Map.of(
                "uid",   decoded.getUid(),
                "email", decoded.getEmail() != null ? decoded.getEmail() : "",
                "name",  decoded.getName()  != null ? decoded.getName()  : ""
            ));

        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of(
                "error",   "Invalid or expired token",
                "details", e.getMessage()
            ));
        }
    }
}
