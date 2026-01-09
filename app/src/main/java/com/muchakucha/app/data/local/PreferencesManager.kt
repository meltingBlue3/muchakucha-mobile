package com.muchakucha.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey: MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveCurrentGroupId(groupId: Int) {
        sharedPreferences.edit()
            .putInt(KEY_CURRENT_GROUP_ID, groupId)
            .apply()
    }

    fun getCurrentGroupId(): Int? {
        val groupId = sharedPreferences.getInt(KEY_CURRENT_GROUP_ID, -1)
        return if (groupId == -1) null else groupId
    }

    fun clearCurrentGroupId() {
        sharedPreferences.edit()
            .remove(KEY_CURRENT_GROUP_ID)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "muchakucha_preferences"
        private const val KEY_CURRENT_GROUP_ID = "current_group_id"
    }
}

