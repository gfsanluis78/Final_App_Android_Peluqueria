package com.farias.laboratorio3_final_app_android_peluqueria.request;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.farias.laboratorio3_final_app_android_peluqueria.modelo.Administrador;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.Bloque;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.Cliente;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.ConsultaByTipoTrabajo;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.ConsultaHorarios;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.DatosGrafico;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.Empleado;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.LoginRetrofit;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.TipoDeTrabajo;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.Trabajo;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.Turno;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;

/**
 * Created by Genaro Farias el 10/11/2021.
 * Estudiante de la ULP
 * gfsanluis78@gmail.com
 */

public class ApiClient {
    // Declaraciones
    private ArrayList<Cliente> clientes = new ArrayList<>();
    // Direccion por defecto de la API. Se puede cambiar desde el login ("Configurar servidor")
    private static final String URLBASE_POR_DEFECTO = "https://192.168.1.111:45455/api/";    // termina en /
    private static final String CLAVE_URLBASE = "urlBase";
    private static String urlBase = URLBASE_POR_DEFECTO;
    private static PostInterface postInterface;
    private static SharedPreferences sharedPreferences;

    // metodos
    private static SharedPreferences conectar(Context context) {
        if (sharedPreferences == null) {
            sharedPreferences = context.getSharedPreferences("Usuario", 0);
            urlBase = sharedPreferences.getString(CLAVE_URLBASE, URLBASE_POR_DEFECTO);
        }
        return sharedPreferences;
    }

    // ---- Direccion del servidor (la que muestra Conveyor) ----

    public static String getUrlBase(Context context) {
        conectar(context);
        return urlBase;
    }

    public static String getUrlBasePorDefecto() {
        return URLBASE_POR_DEFECTO;
    }

    // Guarda la direccion. Devuelve la direccion normalizada o null si no es valida
    public static String guardarUrlBase(Context context, String texto) {
        String url = normalizarUrl(texto);
        if (url == null) {
            return null;
        }
        conectar(context).edit().putString(CLAVE_URLBASE, url).apply();
        urlBase = url;
        Log.d("mensaje/ApiC/urlBase", "Nueva direccion del servidor: " + url);
        return url;
    }

    public static void restablecerUrlBase(Context context) {
        conectar(context).edit().remove(CLAVE_URLBASE).apply();
        urlBase = URLBASE_POR_DEFECTO;
    }

    // Arma la URL de una imagen (avatar, foto) con la IP y puerto del servidor configurado.
    // Las fotos se piden por https, igual que la API; Glide acepta el certificado gracias a MiGlideModule.
    public static String armarUrlFoto(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            return null;
        }
        String r = ruta.trim().replace("\\", "/");
        if (r.startsWith("http://") || r.startsWith("https://")) {
            return r;
        }
        while (r.startsWith("/")) {
            r = r.substring(1);
        }
        HttpUrl url = HttpUrl.parse(urlBase);
        if (url == null) {
            return "https://192.168.1.43:45455/" + r;
        }
        // Mismo protocolo, IP y puerto que la API. Glide usa la conexion de Retrofit (MiGlideModule)
        return url.scheme() + "://" + url.host()
                + (url.port() == HttpUrl.defaultPort(url.scheme()) ? "" : ":" + url.port()) + "/" + r;
    }

    // Acepta "192.168.1.111:45455", "https://192.168.1.111:45455/", ".../api", ".../swagger/index.html"
    // y lo deja como "https://192.168.1.111:45455/api/"
    private static String normalizarUrl(String texto) {
        if (texto == null) {
            return null;
        }
        String url = texto.trim();
        if (url.isEmpty()) {
            return null;
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        int swagger = url.indexOf("/swagger");
        if (swagger > 0) {
            url = url.substring(0, swagger);
        }
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        if (!url.toLowerCase().endsWith("/api")) {
            url = url + "/api";
        }
        url = url + "/";
        return HttpUrl.parse(url) == null ? null : url;
    }

    public static void guardar(Context context, String token) {

        SharedPreferences sharedPreferences = conectar(context);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("token", "Bearer " + token);
        Log.d("mensaje/ApiC/guardar", "El token guardado: " + token);
        editor.commit();
    }

    public static String leer(Context context, String ubicacion) {
        SharedPreferences sharedPreferences = conectar(context);
        String token = sharedPreferences.getString("token", "No token");
        Log.d("mensaje/ApiC/leer/", "El token leido: ok");
        return token;
    }

    // Construccion del objeto retrofit
    public static PostInterface getMyApiClient(String ubicacion) {

        Log.d("mensaje Api", ubicacion);
        Gson gson = new GsonBuilder().setLenient().create();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(urlBase)
                // agrego para confiar
                .client(getUnsafeOkHttpClient().build())
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();
        postInterface = retrofit.create(PostInterface.class);

        return postInterface;
    }

    public static OkHttpClient.Builder getUnsafeOkHttpClient() {
        try {
            // Create a trust manager that does not validate certificate chains
            final TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        @Override
                        public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                        }

                        @Override
                        public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                        }

                        @Override
                        public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                            return new java.security.cert.X509Certificate[]{};
                        }
                    }
            };

            // Install the all-trusting trust manager
            final SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

            // Create an ssl socket factory with our all-trusting manager
            final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            OkHttpClient.Builder builder = new OkHttpClient.Builder();
            builder.sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCerts[0]);
            builder.hostnameVerifier(new HostnameVerifier() {
                @Override
                public boolean verify(String hostname, SSLSession session) {
                    return true;
                }
            });
            return builder;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    // Armar la interface
    public interface PostInterface {

        @FormUrlEncoded
        @POST("Administradores/login")
        Call<LoginRetrofit> login(@Field("Usuario") String usuario, @Field("Clave") String clave);

        @GET("Administradores")
        Call<Administrador> obtenerUsuarioActual(@Header("Authorization") String token);


        @GET("Clientes/GetAll")
        Call<List<Cliente>> obtenerClientes(@Header("Authorization") String token);

        @GET("TipoDeTrabajos/GetAll")
        Call<List<TipoDeTrabajo>> obtenerTipoDeTrabajos(@Header("Authorization") String token);

        @POST("Empleados/GetAllByTipo")    // todo: falta ver disponibilidad horaria
        Call<List<Empleado>> obtenerEmpleadoDisponibleParaTrabajo (@Header("Authorization") String token,@Body TipoDeTrabajo tipoDeTrabajo);

        @POST("Bloques/GetAllByHorarioByEmpleado")      // todo: Busca los bloques del dia y del empleado
        Call<List<Bloque>> obtenerBloquesLibresDelDiaDelProfesional(@Header("Authorization") String token,@Body ConsultaHorarios consultaHorarios);

        @POST("Trabajos/GetAllByTipoTrabajoByEmpleado")      // todo: Busca los bloques del dia y del empleado
        Call<List<Trabajo>> obtenerTrabajosByTipoTrabajo(@Header("Authorization") String token,@Body ConsultaByTipoTrabajo entidad);

        @POST("Turnos")      // todo: Busca los bloques del dia y del empleado
        Call<Turno> crearTurno(@Header("Authorization") String token, @Body Turno entidad);

        @GET("Turnos/GetAllFull")
        Call<List<Turno>> obtenerTurnosFull(@Header("Authorization") String token);

        @POST("Turnos/GetAllFullByFecha")
        Call<List<Turno>> obtenerTurnosFullByFecha(@Header("Authorization") String token, @Body ConsultaHorarios consultaHorarios );

        // actualizarPerfil(Administrador administrador)
        @PATCH("Administradores/Editar")
        Call<Administrador> actualizarPerfil(@Header("Authorization") String token, @Body Administrador administrador);

        // buscarUltimoTurno
        @POST("Turnos/GetUltimoByCliente")
        Call<Turno> obtenerUltimoTurnoByCliente(@Header("Authorization") String token, @Body Cliente cliente );

        //obtenerTurnosByCliente
        @POST("Turnos/GetTurnosByCliente")
        Call<List<Turno>> obtenerTurnosByCliente(@Header("Authorization") String token, @Body Cliente cliente );

        // crearCliente
        @POST("CLientes/InsertConFoto")
        Call<Cliente> crearCliente(@Header("Authorization") String token, @Body Cliente cliente );

        // obtenerEmpleados
        @GET("Empleados/GetAll")
        Call<List<Empleado>> obtenerEmpleados(@Header("Authorization") String token);

        // obtenerTipoTrabajos
//        @GET("TipoDeTrabajos/GetAll")
//        Call<List<TipoDeTrabajo>> obtenerTipoTrabajos(@Header("Authorization") String token);

        // obtenerEmpleadosByTipoTrabajo
        @POST("Empleados/GetAllByTipoTrabajo")
        Call<List<Empleado>> obtenerEmpleadosByTipoTrabajo(@Header("Authorization") String token, @Body TipoDeTrabajo tipoDeTrabajo );

        // obtenerTipoTrabajoByEmpleado
        @POST("TipoDeTrabajos/GetAllByEmpleado")
        Call<List<TipoDeTrabajo>> obtenerTipoTrabajoByEmpleado(@Header("Authorization") String token, @Body Empleado empleado);

        // obtenerCantidadTurnosBYEmpleado
        @POST("Turnos/GetCantidadByEmpleado")
        Call<Integer> obtenerCantidadTurnosBYEmpleado(@Header("Authorization") String token, @Body Empleado empleado);

        // obtenerDatosGrafico1
        @GET("Turnos/GetTurnosAndEmpleado")
        Call<List<DatosGrafico>> obtenerDatosGrafico1(@Header("Authorization") String token);

    }

}
