package com.example.cuisine.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import android.util.Patterns;
import com.example.cuisine.data.remote.dto.RegisterRequest;
import com.example.cuisine.data.repository.AuthRepository;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository repo;
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> success = new MutableLiveData<>();
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application app) { super(app); repo = new AuthRepository(app); }

    public LiveData<Boolean> isLoading() { return loading; }
    public LiveData<Boolean> getSuccess() { return success; }
    public LiveData<String> getError() { return error; }
    public boolean isLoggedIn() { return repo.isLoggedIn(); }
    public void logout() { repo.logout(); }

    /** Inscription : validation locale puis envoi à l'API (le serveur renvoie directement un jeton). */
    public void register(String name, String email, String password, String role) {
        if (name.isEmpty()) { error.setValue("Le nom est obligatoire"); return; }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { error.setValue("Adresse e-mail invalide"); return; }
        if (password.length() < 6) { error.setValue("Le mot de passe doit contenir au moins 6 caractères"); return; }
        error.setValue(null);
        loading.setValue(true);
        repo.register(new RegisterRequest(name, email, password, role), (ok, msg) -> {
            loading.setValue(false);
            if (ok) success.setValue(true); else error.setValue(msg);
        });
    }

    public void login(String email, String password) {
        if (email.isEmpty() || password.isEmpty()) { error.setValue("Champs obligatoires"); return; }
        error.setValue(null);
        loading.setValue(true);
        repo.login(email, password, (ok, msg) -> {
            loading.setValue(false);
            if (ok) success.setValue(true); else error.setValue(msg);
        });
    }
}
