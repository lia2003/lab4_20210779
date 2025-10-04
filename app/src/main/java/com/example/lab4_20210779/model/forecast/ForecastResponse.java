package com.example.lab4_20210779.model.forecast;

import java.util.List;

// respuesta del pronóstico
public class ForecastResponse {
    public Location location;   // lugar
    public Forecast forecast;   // pronóstico

    public static class Location {
        public String name;     // ciudad
        public String region;   // región
        public String country;  // país
        public double lat;      // latitud
        public double lon;      // longitud
        public String tz_id;    // zona horaria
    }

    public static class Forecast {
        public List<ForecastDay> forecastday;  // días
    }

    public static class ForecastDay {
        public String date;     // fecha
        public Day day;         // datos del día
        public List<Hour> hour; // horas
    }

    public static class Day {
        public float maxtemp_c; // t° máx
        public float mintemp_c; // t° mín
        public float avgtemp_c; // t° prom
        public float maxwind_kph;
        public float totalprecip_mm;
        public Condition condition;
    }

    public static class Hour {
        public String time;     // hora
        public float temp_c;
        public int is_day;
        public Condition condition;
        public float wind_kph;
        public int humidity;
        public float precip_mm;
    }

    public static class Condition {
        public String text;     // descripción
        public String icon;     // ícono
        public int code;
    }
}
