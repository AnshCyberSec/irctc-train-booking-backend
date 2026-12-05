package com.trainbooking.constants;

public final class CacheConstants {

    private CacheConstants(){

    }
    public static final String TRAIN_SEARCH_CACHE = "trainSearch";
    public static final String TRAIN_DETAILS_CACHE = "trainDetails";
    public static final String STATION_CACHE = "stations";


    public static final long TRAIN_SEARCH_TTL_MINUTES = 5;
    public static final long TRAIN_DETAILS_TTL_MINUTES = 30;
    public static final long STATION_TTL_MINUTES = 120;

    public static final String KEY_SEPARATION = ":";
}
