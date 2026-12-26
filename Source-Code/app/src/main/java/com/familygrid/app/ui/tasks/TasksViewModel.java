package com.familygrid.app.ui.tasks;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.FamilyTaskEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class TasksViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public TasksViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<FamilyTaskEntity>> getTasks() {
        return repository.observeTasks();
    }

    public void addTask(@NonNull String title, String assignedTo, String dueLabel) {
        repository.addTask(new FamilyTaskEntity(title, assignedTo, dueLabel, false, false));
    }

    public void setTaskCompleted(@NonNull FamilyTaskEntity task, boolean completed) {
        repository.toggleTaskCompleted(task, completed);
    }

    public void deleteTask(@NonNull FamilyTaskEntity task) {
        repository.deleteTask(task);
    }
}
