package com.example.pim_viii.services;

public class NetworkService {

    private static StreamingApiService apiService;

    public static StreamingApiService getApiService() {
        if (apiService == null) {
            apiService = ApiClient.getClient().create(StreamingApiService.class);
        }
        return apiService;
    }

    // We can add methods here later to directly call API endpoints
    // if we want to encapsulate them further, e.g.:
    //
    // public static retrofit2.Call<java.util.List<com.example.pim_viii.models.Criador>> getCriadores() {
    //     return getApiService().getCriadores();
    // }
}
