package com.familygrid.app.ui.events;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.FamilyEventEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class EventsViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public EventsViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<FamilyEventEntity>> getEvents() {
        return repository.observeEvents();
    }

    public void addEvent(@NonNull String title, @NonNull String dateLabel, String location, String notes) {
        repository.addEvent(new FamilyEventEntity(title, dateLabel, location, notes, false));
    }

    public void deleteEvent(@NonNull FamilyEventEntity event) {
        repository.deleteEvent(event);
    }
}
