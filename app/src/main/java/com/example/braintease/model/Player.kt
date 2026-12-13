package com.example.braintease.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** One row in the "players" table = one local profile. */
@Entity(tableName = "players", indices = [Index(value = ["name"], unique = true)])
data class Player(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,   // 0 means "database, pick the next id"
    @ColumnInfo(collate = ColumnInfo.NOCASE) val name: String   // "Sam" and "sam" are the same name
)
