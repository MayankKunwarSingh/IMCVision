package com.DevIndraMaya.myapplication.network;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    private static Retrofit groqRetrofit;
    private static Retrofit pythonRetrofit;

    private static OkHttpClient getOkHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    public static Retrofit getClient() {
        if (groqRetrofit == null) {
            groqRetrofit = new Retrofit.Builder()
                    .baseUrl(Config.GROQ_BASE_URL)
                    .client(getOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return groqRetrofit;
    }

    public static Retrofit getPythonClient() {
        if (pythonRetrofit == null) {
            pythonRetrofit = new Retrofit.Builder()
                    .baseUrl("http://10.0.2.2:5000/")
                    .client(getOkHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return pythonRetrofit;
    }
}
