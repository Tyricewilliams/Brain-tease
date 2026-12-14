package com.example.braintease.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Riddles downloaded from the API are saved here, so the game also works offline. */
@Entity(tableName = "riddles", indices = [Index(value = ["question"], unique = true)])
data class Riddle(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val question: String,
    val answer: String
)

/** One riddle plus the four buttons to show. */
data class RiddleRound(val riddle: Riddle, val choices: List<String>)
