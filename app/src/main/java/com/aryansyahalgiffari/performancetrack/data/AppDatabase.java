package com.aryansyahalgiffari.performancetrack.data;


import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.aryansyahalgiffari.performancetrack.data.User;

import android.content.Context;


@Database(
        entities = {User.class, Performance.class},
        version = 2,
        exportSchema = false
)
public abstract class AppDatabase
        extends RoomDatabase {


    public abstract PerformanceDao performanceDao();



    private static AppDatabase instance;



    public static AppDatabase getDatabase(Context context){


        if(instance == null){

            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "performance_database"
                    ).allowMainThreadQueries()
                    .build();

        }


        return instance;

    }

}