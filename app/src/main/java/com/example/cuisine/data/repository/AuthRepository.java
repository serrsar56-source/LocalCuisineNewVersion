package com.example.cuisine.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.cuisine.data.local.AppDatabase;
import com.example.cuisine.data.local.dao.UserDao;
import com.example.cuisine.data.local.entity.User;
import com.example.cuisine.data.remote.*;
import com.example.cuisine.data.remote.dto.*;
import com.example.cuisine.util.Constants;
import com.example.cuisine.util.PasswordUtils;
import com.example.cuisine.util.SessionManager;

/** Connexion / inscription : base SQLite locale (USE_REMOTE_API = false) ou API REST (true). */
public class AuthRepository {
    private final ApiService api = RetrofitClient.getApi();
    private final SessionManager session;
    private final UserDao userDao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    public AuthRepository(Context context) {
        session = new SessionManager(context);
        userDao = AppDatabase.get(context).userDao();
    }

    public boolean isLoggedIn() { return session.isLoggedIn(); }
    public void logout() { session.logout(); }

    public void login(String email, String password, RepoCallback callback) {
        if (!Constants.USE_REMOTE_API) { loginLocal(email, password, callback); return; }
        api.login(new LoginRequest(email, password)).enqueue(handler(callback));
    }

    public void register(RegisterRequest request, RepoCallback callback) {
        if (!Constants.USE_REMOTE_API) { registerLocal(request, callback); return; }
        api.register(request).enqueue(handler(callback));
    }

    // ---------------- mode local (SQLite) ----------------
    private void loginLocal(String email, String password, RepoCallback callback) {
        io.execute(() -> {
            User u = userDao.findByEmail(email.trim().toLowerCase());
            if (u == null) {
                post(callback, false, "Aucun compte avec cet e-mail : créez-en un");
            } else if (!u.passwordHash.equals(PasswordUtils.hash(password, u.salt))) {
                post(callback, false, "Mot de passe incorrect");
            } else {
                session.save("local-" + u.id, u.id, u.role, u.name);
                post(callback, true, null);
            }
        });
    }

    private void registerLocal(RegisterRequest req, RepoCallback callback) {
        io.execute(() -> {
            String email = req.email.trim().toLowerCase();
            if (userDao.findByEmail(email) != null) {
                post(callback, false, "Cet e-mail est déjà utilisé");
                return;
            }
            User u = new User();
            u.name = req.name;
            u.email = email;
            u.salt = PasswordUtils.newSalt();
            u.passwordHash = PasswordUtils.hash(req.password, u.salt);
            u.role = "COOK".equals(req.role) ? "COOK" : "CLIENT";
            u.createdAt = System.currentTimeMillis();
            u.id = userDao.insert(u);
            session.save("local-" + u.id, u.id, u.role, u.name);
            post(callback, true, null);
        });
    }

    private void post(RepoCallback callback, boolean ok, String message) {
        main.post(() -> callback.onResult(ok, message));
    }

    // ---------------- mode API REST ----------------
    private Callback<LoginResponse> handler(RepoCallback callback) {
        return new Callback<LoginResponse>() {
            @Override public void onResponse(Call<LoginResponse> call, Response<LoginResponse> r) {
                if (r.isSuccessful() && r.body() != null) {
                    session.save(r.body().token, r.body().userId, r.body().role, r.body().name);
                    callback.onResult(true, null);
                } else if (r.code() == 401) {
                    callback.onResult(false, "E-mail ou mot de passe incorrect");
                } else if (r.code() == 409) {
                    callback.onResult(false, "Cet e-mail est déjà utilisé");
                } else {
                    callback.onResult(false, "Erreur serveur (" + r.code() + ")");
                }
            }
            @Override public void onFailure(Call<LoginResponse> call, Throwable t) {
                callback.onResult(false, "Connexion impossible : serveur injoignable");
            }
        };
    }
}
