package com.example.michiguardadito;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;

public class SupabaseClient {
    private static final String SUPABASE_URL = "https://kyaatvhyxglthoqqwryp.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_MCboXPKvHSZCr88_H3nvxg_bsMaMtvV";

    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // 1. Iniciar sesión llamando a tu función RPC login_usuario
    public static void login(String usuario, String contrasena, Callback callback) {
        String url = SUPABASE_URL + "/rest/v1/rpc/login_usuario";
        String jsonBody = "{"
                + "\"p_usuario\":\"" + usuario + "\","
                + "\"p_contrasena\":\"" + contrasena + "\""
                + "}";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, JSON))
                .build();

        client.newCall(request).enqueue(callback);
    }

    // 2. Registrar nuevo usuario llamando a registrar_usuario
    public static void registrar(String usuario, String correo, String contrasena, Callback callback) {
        String url = SUPABASE_URL + "/rest/v1/rpc/registrar_usuario";
        String jsonBody = "{"
                + "\"p_usuario\":\"" + usuario + "\","
                + "\"p_correo\":\"" + correo + "\","
                + "\"p_contrasena\":\"" + contrasena + "\""
                + "}";

        Request request = new Request.Builder()
                .url(url)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(jsonBody, JSON))
                .build();

        client.newCall(request).enqueue(callback);
    }
}