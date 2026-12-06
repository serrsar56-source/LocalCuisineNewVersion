package com.example.cuisine.data.repository;

public interface RepoCallback {
    /** Appelé sur le thread principal. */
    void onResult(boolean success, String message);
}
