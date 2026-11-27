package com.farias.laboratorio3_final_app_android_peluqueria.request;

import android.content.Context;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.bumptech.glide.Registry;
import com.bumptech.glide.annotation.GlideModule;
import com.bumptech.glide.integration.okhttp3.OkHttpUrlLoader;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.module.AppGlideModule;

import java.io.InputStream;

/**
 * Hace que Glide descargue las fotos con la misma conexion que Retrofit (ApiClient),
 * asi acepta el certificado de desarrollo de la API y puede usar https.
 */
@GlideModule
public class MiGlideModule extends AppGlideModule {

    @Override
    public void registerComponents(@NonNull Context context, @NonNull Glide glide, @NonNull Registry registry) {
        registry.replace(GlideUrl.class, InputStream.class,
                new OkHttpUrlLoader.Factory(ApiClient.getUnsafeOkHttpClient().build()));
    }

    @Override
    public boolean isManifestParsingEnabled() {
        return false;
    }
}
