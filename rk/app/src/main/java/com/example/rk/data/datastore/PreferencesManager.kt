package com.example.rk.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "raksha_kavach_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        val SELECTED_TASK = stringPreferencesKey("selected_task")
        val WORKER_NAME = stringPreferencesKey("worker_name")
        val WORKER_ROLE = stringPreferencesKey("worker_role")
        val SHIFT_TIME = stringPreferencesKey("shift_time")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val SAFETY_SCORE = intPreferencesKey("safety_score")
        val LAST_CHECKLIST_DATE = stringPreferencesKey("last_checklist_date")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PPE_COMPLETION = floatPreferencesKey("ppe_completion")
        val IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
    }

    val selectedTask: Flow<String> = context.dataStore.data.map { it[SELECTED_TASK] ?: "Others" }
    val workerName: Flow<String> = context.dataStore.data.map { it[WORKER_NAME] ?: "Worker" }
    val workerRole: Flow<String> = context.dataStore.data.map { it[WORKER_ROLE] ?: "Worker" }
    val shiftTime: Flow<String> = context.dataStore.data.map { it[SHIFT_TIME] ?: "7:00 AM – 3:00 PM" }
    val streakDays: Flow<Int> = context.dataStore.data.map { it[STREAK_DAYS] ?: 0 }
    val safetyScore: Flow<Int> = context.dataStore.data.map { it[SAFETY_SCORE] ?: 0 }
    val lastChecklistDate: Flow<String> = context.dataStore.data.map { it[LAST_CHECKLIST_DATE] ?: "" }
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATIONS_ENABLED] ?: true }
    val ppeCompletion: Flow<Float> = context.dataStore.data.map { it[PPE_COMPLETION] ?: 0f }
    val isFirstLaunch: Flow<Boolean> = context.dataStore.data.map { it[IS_FIRST_LAUNCH] ?: true }

    suspend fun updateSelectedTask(task: String) {
        context.dataStore.edit { it[SELECTED_TASK] = task }
    }

    suspend fun updateWorkerName(name: String) {
        context.dataStore.edit { it[WORKER_NAME] = name }
    }

    suspend fun updateWorkerRole(role: String) {
        context.dataStore.edit { it[WORKER_ROLE] = role }
    }

    suspend fun updateShiftTime(time: String) {
        context.dataStore.edit { it[SHIFT_TIME] = time }
    }

    suspend fun updateStreakDays(days: Int) {
        context.dataStore.edit { it[STREAK_DAYS] = days }
    }

    suspend fun updateSafetyScore(score: Int) {
        context.dataStore.edit { it[SAFETY_SCORE] = score }
    }

    suspend fun updateLastChecklistDate(date: String) {
        context.dataStore.edit { it[LAST_CHECKLIST_DATE] = date }
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun updatePpeCompletion(completion: Float) {
        context.dataStore.edit { it[PPE_COMPLETION] = completion }
    }

    suspend fun updateIsFirstLaunch(isFirstLaunch: Boolean) {
        context.dataStore.edit { it[IS_FIRST_LAUNCH] = isFirstLaunch }
    }
}
