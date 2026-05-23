package com.example.firebase.controller;

import com.example.firebase.model.Item;
import com.example.firebase.service.AuthService;
import com.example.firebase.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @Autowired
    private AuthService authService;

    // ─────────────────────────────────────────────
    // Helper: extracts and validates the Bearer token
    // In a production app this logic moves to a Filter/Interceptor (like middleware)
    // ─────────────────────────────────────────────
    private String extractUid(String authHeader) throws Exception {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Missing or malformed Authorization header");
        }
        String token = authHeader.substring(7); // strip "Bearer " prefix
        return authService.getUidFromToken(token);
    }

    // ─────────────────────────────────────────────
    // CREATE  POST /api/items
    // ─────────────────────────────────────────────
    @PostMapping
    public ResponseEntity<?> createItem(
            @RequestHeader("Authorization") String authHeader, // reads the Authorization header
            @RequestBody Item item) {                          // deserializes JSON body → Item
        try {
            String uid = extractUid(authHeader);
            item.setOwnerId(uid); // stamp the authenticated user's UID on the item

            Item created = itemService.createItem(item);
            return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201 Created
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    // READ ALL  GET /api/items
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<?> getAllItems(
            @RequestHeader("Authorization") String authHeader) {
        try {
            extractUid(authHeader); // just validate auth; we don't need the uid here
            List<Item> items = itemService.getAllItems();
            return ResponseEntity.ok(items); // 200 OK with JSON array
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    // READ ONE  GET /api/items/{id}
    // {id} is a path variable — like Express's :id or FastAPI's {id}
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> getItem(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String id) { // @PathVariable binds {id} from the URL
        try {
            extractUid(authHeader);
            Item item = itemService.getItem(id);

            if (item == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Item not found"));
            }
            return ResponseEntity.ok(item);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    // UPDATE  PUT /api/items/{id}
    // ─────────────────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<?> updateItem(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String id,
            @RequestBody Item item) {
        try {
            extractUid(authHeader);
            Item updated = itemService.updateItem(id, item);

            if (updated == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Item not found"));
            }
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    // DELETE  DELETE /api/items/{id}
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteItem(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable String id) {
        try {
            extractUid(authHeader);
            boolean deleted = itemService.deleteItem(id);

            if (!deleted) {
                return ResponseEntity.status(404).body(Map.of("error", "Item not found"));
            }
            // 204 No Content is the standard response for a successful DELETE
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
