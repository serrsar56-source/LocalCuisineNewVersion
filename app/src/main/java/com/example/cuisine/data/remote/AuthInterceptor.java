package com.example.cuisine.data.remote;

import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import com.example.cuisine.util.SessionManager;

/** Ajoute le jeton JWT à chaque requête. */
public class AuthInterceptor implements Interceptor {
    private final SessionManager session;
    public AuthInterceptor(SessionManager session) { this.session = session; }

    @Override public Response intercept(Chain chain) throws IOException {
        Request.Builder b = chain.request().newBuilder();
        String token = session.getToken();
        if (token != null) b.header("Authorization", "Bearer " + token);
        return chain.proceed(b.build());
    }
}
