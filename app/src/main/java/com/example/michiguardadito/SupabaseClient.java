package com.example.michiguardadito;
import org.json.JSONException;
import org.json.JSONObject;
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
    public static void registrar(String correo, String usuario, String password, Callback callback) {
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String jsonBody = "{"
                + "\"p_correo\":\"" + correo + "\","
                + "\"p_usuario\":\"" + usuario + "\","
                + "\"p_contrasena\":\"" + password + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/registrar_usuario")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public static void registrarAhorro(String idUsuario, String motivo, double cantidad, Callback callback) {
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\","
                + "\"p_motivo\":\"" + motivo + "\","
                + "\"p_cantidad\":" + cantidad
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/registrar_ahorro")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public static void obtenerTotalAhorro(String idUsuario, Callback callback) {
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/obtener_total_ahorro")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public static void registrarGasto(String idUsuario, String motivo, double cantidad, Callback callback) {
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\","
                + "\"p_motivo\":\"" + motivo + "\","
                + "\"p_cantidad\":" + cantidad
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/registrar_gasto")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public static void obtenerListaGastos(String idUsuario, Callback callback) {
        MediaType JSON = MediaType.get("application/json; charset=utf-8");
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/obtener_lista_gastos")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public static void obtenerGastosPorMotivo(String idUsuario, Callback callback) {
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/obtener_gastos_por_motivo")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public static void obtenerTotalesPresupuesto(String idUsuario, Callback callback) {
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/obtener_totales_presupuesto")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public static void registrarPresupuesto(String idUsuario, double cantidad, Callback callback) {
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\","
                + "\"p_cantidad\":" + cantidad
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/registrar_presupuesto")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public static void obtenerListaPresupuestos(String idUsuario, Callback callback) {
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/obtener_lista_presupuestos")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }

    private static void postRpc(String funcion, JSONObject json, Callback callback) {
        RequestBody body = RequestBody.create(json.toString(), JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/" + funcion)
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();
        client.newCall(request).enqueue(callback);
    }

    public static void registrarRecordatorio(String idUsuario, String fecha, String hora, String asunto, Callback callback) {
        try {
            JSONObject json = new JSONObject();
            json.put("p_id_usuario", idUsuario);
            json.put("p_fecha", fecha);
            json.put("p_hora", hora);
            json.put("p_asunto", asunto);
            postRpc("registrar_recordatorio", json, callback);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static void obtenerRecordatorios(String idUsuario, String fecha, Callback callback) {
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\","
                + "\"p_fecha\":\"" + fecha + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/obtener_recordatorios")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }

    public static void eliminarRecordatorio(long id, Callback callback) {
        String jsonBody = "{\"p_id\":" + id + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/eliminar_recordatorio")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public static void actualizarRecordatorio(long id, String nuevoAsunto, Callback callback) {
        String jsonBody = "{"
                + "\"p_id\":" + id + ","
                + "\"p_asunto\":\"" + nuevoAsunto + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/actualizar_recordatorio")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
    public static void obtenerFechasConRecordatorios(String idUsuario, Callback callback) {
        String jsonBody = "{"
                + "\"p_id_usuario\":\"" + idUsuario + "\""
                + "}";

        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = new Request.Builder()
                .url(SUPABASE_URL + "/rest/v1/rpc/obtener_fechas_recordatorios")
                .addHeader("apikey", SUPABASE_KEY)
                .addHeader("Authorization", "Bearer " + SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(callback);
    }
}