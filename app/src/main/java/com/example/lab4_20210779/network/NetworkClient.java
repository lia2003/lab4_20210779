package com.example.lab4_20210779.network;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// cliente para conectar con la api
public class NetworkClient {
    private static Retrofit retrofit;

    // crea o devuelve la instancia de retrofit
    public static Retrofit get(){
        if (retrofit == null){
            HttpLoggingInterceptor logger = new HttpLoggingInterceptor();
            logger.setLevel(HttpLoggingInterceptor.Level.BASIC);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logger)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://api.weatherapi.com/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit;
    }

    // devuelve la api key del buildconfig
    public static String apiKey() {
        return com.example.lab4_20210779.BuildConfig.WEATHER_API_KEY;
    }
}
