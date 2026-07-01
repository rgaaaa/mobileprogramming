package com.aryansyahalgiffari.performancetrack.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "performance")
public class Performance {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String activityName;
    public String category;
    public int duration;
    public int targetValue;
    public int resultValue;
    public int userId;
    public String metricType;
    public String unit;
    public String note;
    public String date;

    // 1. WAJIB: Constructor kosong buat dipake sama Room Database biar gak error lagi
    public Performance() {
    }

    // 2. Constructor utama yang kamu pake di kodingan (Ditambahin @Ignore biar Room gak pusing)
    @Ignore
    public Performance(
            String activityName,
            String category,
            int duration,
            int targetValue, // Namanya disamain dengan field di atas
            int resultValue, // Namanya disamain dengan field di atas
            String unit,
            String note,
            String date
    ){
        this.activityName = activityName;
        this.category = category;
        this.duration = duration;
        this.targetValue = targetValue;
        this.resultValue = resultValue;
        this.unit = unit;
        this.note = note;
        this.date = date;
    }

    public int getProgress(){
        if(targetValue == 0){
            return 0;
        }
        return (resultValue * 100) / targetValue;
    }
}