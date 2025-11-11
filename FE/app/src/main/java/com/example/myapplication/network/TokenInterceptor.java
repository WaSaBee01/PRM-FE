package com.example.myapplication.network;

import android.content.Context;

import com.example.myapplication.common.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class TokenInterceptor implements Interceptor {
    private final SessionManager session;

    public TokenInterceptor(Context context) {
        this.session = new SessionManager(context);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        String token = session.getToken();

        if (token != null && !token.isEmpty()) {
            Request authed = original.newBuilder()
                    .addHeader("Authorization", "Bearer " + token)
                    .build();
            return chain.proceed(authed);
        }
        return chain.proceed(original);
    }
}
