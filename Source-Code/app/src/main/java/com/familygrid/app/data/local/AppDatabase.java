package com.familygrid.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.familygrid.app.util.AppExecutors;

import java.util.Arrays;

/**
 * Main offline-first Room SQLite database for FamilyGrid.
 */
@Database(
        entities = {
                FamilyMemberEntity.class,
                FamilyEventEntity.class,
                FamilyTaskEntity.class,
                MemberMeasurementEntity.class,
                MemberBrandSizeEntity.class,
                MemberPurchaseEntity.class,
                BrandEntity.class,
                NoteEntity.class
        },
        version = 9,
        exportSchema = true
)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "familygrid.db";
    private static volatile AppDatabase instance;

    public abstract FamilyMemberDao familyMemberDao();

    public abstract FamilyEventDao familyEventDao();

    public abstract FamilyTaskDao familyTaskDao();

    public abstract MemberProfileDao memberProfileDao();

    public abstract BrandDao brandDao();

    public abstract NoteDao noteDao();

    public static AppDatabase getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME
                            )
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    AppExecutors.getInstance().diskIO().execute(() ->
                                            seedInitialData(getInstance(context))
                                    );
                                }
                            })
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }

    /**
     * Populates realistic starter records on first launch so the app feels ready offline.
     */
    private static void seedInitialData(AppDatabase database) {
        database.familyMemberDao().insertAll(Arrays.asList(
                new FamilyMemberEntity("Aarav Sharma", "Parent • Admin", "+91 98765 11001", "aarav@familygrid.local", true, false),
                new FamilyMemberEntity("Meera Sharma", "Parent", "+91 98765 11002", "meera@familygrid.local", true, false),
                new FamilyMemberEntity("Rohan Sharma", "Child", "+91 98765 11003", "rohan@familygrid.local", false, false)
        ));

        database.familyEventDao().insertAll(Arrays.asList(
                new FamilyEventEntity("Sunday Family Dinner", "Sun, 7:30 PM", "Home Dining Room", "Homemade pasta night", false),
                new FamilyEventEntity("Parent-Teacher Meet", "Tue, 10:00 AM", "City Public School", "Bring term report folder", false)
        ));

        database.familyTaskDao().insertAll(Arrays.asList(
                new FamilyTaskEntity("Buy weekly groceries", "Meera Sharma", "Today", false, false),
                new FamilyTaskEntity("Pay electricity bill", "Aarav Sharma", "Tomorrow", false, false),
                new FamilyTaskEntity("Organize bookshelf", "Rohan Sharma", "Weekend", true, false)
        ));
    }
}
