package com.example.firebase.service;

import com.example.firebase.model.Item;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

// All Firestore operations return ApiFuture<T> (like a Promise in JS).
// We call .get() to block and wait for the result — simple for now.
// In production you'd use async patterns, but .get() is fine to start.
@Service
public class ItemService {

    // The Firestore collection name — like a table in SQL or a collection in MongoDB
    private static final String COLLECTION = "items";

    /**
     * CREATE — adds a new document to Firestore.
     * Firestore auto-generates the document ID (like MongoDB's ObjectId).
     *
     * @return the Item with its newly assigned ID
     */
    public Item createItem(Item item) throws ExecutionException, InterruptedException {
        Firestore db = FirestoreClient.getFirestore();

        // Build a Map<String, Object> to store in Firestore
        // Java Maps are like Python dicts or JS objects
        Map<String, Object> data = new HashMap<>();
        data.put("name", item.getName());
        data.put("description", item.getDescription());
        data.put("ownerId", item.getOwnerId());

        // .add() creates a new doc with auto-generated ID and returns a DocumentReference
        ApiFuture<DocumentReference> future = db.collection(COLLECTION).add(data);
        DocumentReference docRef = future.get(); // blocks until done (like await in JS)

        // Set the generated ID back on our item and return it
        item.setId(docRef.getId());
        return item;
    }

    /**
     * READ ONE — fetches a single document by its ID.
     *
     * @return the Item, or null if not found
     */
    public Item getItem(String itemId) throws ExecutionException, InterruptedException {
        Firestore db = FirestoreClient.getFirestore();

        DocumentSnapshot document = db.collection(COLLECTION)
            .document(itemId)
            .get()
            .get(); // first .get() returns ApiFuture, second .get() blocks for result

        if (!document.exists()) {
            return null; // caller should handle this (return 404)
        }

        // .toObject() maps Firestore fields to your Java class using field names
        // Field names in Firestore must match the Java field names (or use @PropertyName)
        Item item = document.toObject(Item.class);
        if (item != null) {
            item.setId(document.getId()); // Firestore ID isn't stored as a field, set it manually
        }
        return item;
    }

    /**
     * READ ALL — fetches all documents in the collection.
     * In a real app you'd add pagination and filters here.
     */
    public List<Item> getAllItems() throws ExecutionException, InterruptedException {
        Firestore db = FirestoreClient.getFirestore();

        // QuerySnapshot is like a ResultSet — a collection of documents
        QuerySnapshot querySnapshot = db.collection(COLLECTION).get().get();

        // List<Item> is Java's typed list — like Python's List[Item] or TS's Item[]
        List<Item> items = new ArrayList<>();

        for (QueryDocumentSnapshot document : querySnapshot.getDocuments()) {
            Item item = document.toObject(Item.class);
            item.setId(document.getId());
            items.add(item);
        }

        return items;
    }

    /**
     * UPDATE — replaces specific fields on an existing document.
     * Uses .update() so unspecified fields are preserved (unlike .set() which overwrites all).
     *
     * @return the updated Item, or null if the document didn't exist
     */
    public Item updateItem(String itemId, Item item) throws ExecutionException, InterruptedException {
        Firestore db = FirestoreClient.getFirestore();

        // Check the document exists first
        DocumentSnapshot existing = db.collection(COLLECTION).document(itemId).get().get();
        if (!existing.exists()) {
            return null;
        }

        // Only update the fields that are provided (non-null)
        Map<String, Object> updates = new HashMap<>();
        if (item.getName() != null)        updates.put("name", item.getName());
        if (item.getDescription() != null) updates.put("description", item.getDescription());

        db.collection(COLLECTION).document(itemId).update(updates).get();

        // Fetch and return the updated document
        return getItem(itemId);
    }

    /**
     * DELETE — removes a document by its ID.
     *
     * @return true if deleted, false if it didn't exist
     */
    public boolean deleteItem(String itemId) throws ExecutionException, InterruptedException {
        Firestore db = FirestoreClient.getFirestore();

        DocumentSnapshot existing = db.collection(COLLECTION).document(itemId).get().get();
        if (!existing.exists()) {
            return false;
        }

        db.collection(COLLECTION).document(itemId).delete().get();
        return true;
    }
}
