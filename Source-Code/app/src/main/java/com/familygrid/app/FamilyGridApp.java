package com.familygrid.app;

import android.app.Application;

import com.familygrid.app.data.remote.ApiClient;
import com.familygrid.app.data.repository.FamilyRepository;

/**
 * Application entry point for FamilyGrid.
 * Initializes the API client (Bearer interceptor) and singleton repository.
 */
public class FamilyGridApp extends Application {

    private FamilyRepository repository;

    @Override
    public void onCreate() {
        super.onCreate();
        ApiClient.init(this);
        repository = FamilyRepository.getInstance(this);
    }

    public FamilyRepository getRepository() {
        return repository;
    }
}
