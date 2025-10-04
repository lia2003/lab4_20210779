package com.example.lab4_20210779.network;

import com.example.lab4_20210779.model.forecast.ForecastResponse;
import com.example.lab4_20210779.model.search.LocationSearch;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

// define los endpoints de la api
public interface WeatherApiService {

    // busca ciudades por nombre
    @GET("v1/search.json")
    Call<List<LocationSearch>> search(@Query("key") String key, @Query("q") String q);

    // obtiene pronóstico por días
    @GET("v1/forecast.json")
    Call<ForecastResponse> forecast(@Query("key") String key,
                                    @Query("q") String q,
                                    @Query("days") int days);

    // obtiene datos futuros
    @GET("v1/future.json")
    Call<ForecastResponse> future(@Query("key") String key,
                                  @Query("q") String cityOrId,
                                  @Query("dt") String date);

    // obtiene datos históricos
    @GET("v1/history.json")
    Call<ForecastResponse> history(@Query("key") String key,
                                   @Query("q") String cityOrId,
                                   @Query("dt") String date);
}
