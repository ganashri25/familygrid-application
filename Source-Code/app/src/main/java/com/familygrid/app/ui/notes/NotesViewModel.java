package com.familygrid.app.ui.notes;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.familygrid.app.FamilyGridApp;
import com.familygrid.app.data.local.NoteEntity;
import com.familygrid.app.data.repository.FamilyRepository;

import java.util.List;

public class NotesViewModel extends AndroidViewModel {

    private final FamilyRepository repository;

    public NotesViewModel(@NonNull Application application) {
        super(application);
        this.repository = ((FamilyGridApp) application).getRepository();
    }

    public LiveData<List<NoteEntity>> getNotes() {
        return repository.observeNotes();
    }

    public void addNote(@NonNull NoteEntity note) {
        repository.addNote(note);
    }

    public void updateNote(@NonNull NoteEntity note) {
        repository.updateNote(note);
    }

    public void deleteNote(@NonNull NoteEntity note) {
        repository.deleteNote(note);
    }
}
