package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.AppDatabase
import com.example.data.model.Farmer
import com.example.data.model.Season
import com.example.data.model.UserAccount
import com.example.util.CryptoUtil
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.util.UUID

val Context.dataStore by preferencesDataStore(name = "zamindar_khata_prefs")

class AuthRepository(
    private val context: Context,
    private val db: AppDatabase
) {
    private val userAccountDao = db.userAccountDao()
    private val firebaseAuth by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    private val KEY_CURRENT_USER_ID = stringPreferencesKey("current_user_id")
    private val KEY_CURRENT_USER_EMAIL = stringPreferencesKey("current_user_email")
    private val KEY_CURRENT_USER_NAME = stringPreferencesKey("current_user_name")
    private val KEY_CURRENT_FARM_NAME = stringPreferencesKey("current_farm_name")
    private val KEY_APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
    private val KEY_APP_LOCK_PIN_HASH = stringPreferencesKey("app_lock_pin_hash")

    val currentUserIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_USER_ID]
    }

    val currentUserNameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_USER_NAME] ?: "Zamindar"
    }

    val currentFarmNameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_CURRENT_FARM_NAME] ?: "Zamindar Farm"
    }

    val isAppLockEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_APP_LOCK_ENABLED] ?: false
    }

    suspend fun getAppLockPinHash(): String? {
        val prefs = context.dataStore.data.firstOrNull()
        return prefs?.get(KEY_APP_LOCK_PIN_HASH)
    }

    suspend fun verifyAppLockPin(pin: String): Boolean {
        val storedHash = getAppLockPinHash() ?: return true
        return CryptoUtil.verifyPassword(pin, storedHash)
    }

    suspend fun setAppLock(enabled: Boolean, pin: String?) {
        context.dataStore.edit { prefs ->
            prefs[KEY_APP_LOCK_ENABLED] = enabled
            if (pin != null && pin.isNotEmpty()) {
                prefs[KEY_APP_LOCK_PIN_HASH] = CryptoUtil.hashPassword(pin)
            } else if (!enabled) {
                prefs.remove(KEY_APP_LOCK_PIN_HASH)
            }
        }
    }

    suspend fun signUp(
        email: String,
        password: String,
        fullName: String,
        farmName: String,
        securityQuestion: String,
        securityAnswer: String
    ): Result<UserAccount> {
        return try {
            val cleanEmail = email.trim().lowercase()
            val existing = userAccountDao.getUserByEmail(cleanEmail)
            if (existing != null) {
                return Result.failure(Exception("An account with this email already exists."))
            }

            // Attempt Firebase Auth sign up if available
            var firebaseUid: String? = null
            try {
                firebaseAuth?.createUserWithEmailAndPassword(cleanEmail, password)?.addOnCompleteListener { }
                firebaseUid = firebaseAuth?.currentUser?.uid
            } catch (e: Exception) {
                // Offline fallback
            }

            val userId = firebaseUid ?: UUID.randomUUID().toString()
            val passwordHash = CryptoUtil.hashPassword(password)
            val answerHash = CryptoUtil.hashPassword(securityAnswer.trim().lowercase())

            val user = UserAccount(
                userId = userId,
                email = cleanEmail,
                fullName = fullName.trim(),
                farmName = farmName.trim().ifEmpty { "Zamindar Farm" },
                passwordHash = passwordHash,
                securityQuestion = securityQuestion,
                securityAnswerHash = answerHash
            )

            userAccountDao.insertUser(user)
            saveSession(user)
            seedInitialDataIfEmpty(userId)

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserAccount> {
        return try {
            val cleanEmail = email.trim().lowercase()
            val user = userAccountDao.getUserByEmail(cleanEmail)

            if (user != null) {
                if (CryptoUtil.verifyPassword(password, user.passwordHash)) {
                    // Try firebase sign-in asynchronously in background
                    try {
                        firebaseAuth?.signInWithEmailAndPassword(cleanEmail, password)
                    } catch (e: Exception) {
                        // ignore network failure
                    }
                    saveSession(user)
                    return Result.success(user)
                } else {
                    return Result.failure(Exception("Incorrect password. Please try again."))
                }
            }

            // If not found in local db, try Firebase auth online
            if (firebaseAuth != null) {
                try {
                    val authResult = firebaseAuth?.signInWithEmailAndPassword(cleanEmail, password)
                    // If online succeeded, create local cache account
                    val uid = firebaseAuth?.currentUser?.uid ?: UUID.randomUUID().toString()
                    val newUser = UserAccount(
                        userId = uid,
                        email = cleanEmail,
                        fullName = cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
                        farmName = "Zamindar Farm",
                        passwordHash = CryptoUtil.hashPassword(password)
                    )
                    userAccountDao.insertUser(newUser)
                    saveSession(newUser)
                    return Result.success(newUser)
                } catch (e: Exception) {
                    return Result.failure(Exception("Account not found or invalid credentials."))
                }
            }

            Result.failure(Exception("Account not found. Please sign up."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recoverPassword(email: String, securityAnswer: String, newPassword: String): Result<Boolean> {
        return try {
            val cleanEmail = email.trim().lowercase()
            val user = userAccountDao.getUserByEmail(cleanEmail)
                ?: return Result.failure(Exception("No account found with this email."))

            val enteredHash = CryptoUtil.hashPassword(securityAnswer.trim().lowercase())
            if (user.securityAnswerHash.isNotEmpty() && user.securityAnswerHash != enteredHash) {
                return Result.failure(Exception("Security answer is incorrect."))
            }

            val newHash = CryptoUtil.hashPassword(newPassword)
            val updated = user.copy(passwordHash = newHash)
            userAccountDao.updateUser(updated)

            // Try Firebase password reset if available
            try {
                firebaseAuth?.sendPasswordResetEmail(cleanEmail)
            } catch (e: Exception) {
                // ignore
            }

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(userId: String, oldPass: String, newPass: String): Result<Boolean> {
        return try {
            val user = userAccountDao.getUserById(userId)
                ?: return Result.failure(Exception("User not found."))

            if (!CryptoUtil.verifyPassword(oldPass, user.passwordHash)) {
                return Result.failure(Exception("Old password does not match."))
            }

            val newHash = CryptoUtil.hashPassword(newPass)
            val updated = user.copy(passwordHash = newHash)
            userAccountDao.updateUser(updated)

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserAccount(userId: String): UserAccount? {
        return userAccountDao.getUserById(userId)
    }

    private suspend fun saveSession(user: UserAccount) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CURRENT_USER_ID] = user.userId
            prefs[KEY_CURRENT_USER_EMAIL] = user.email
            prefs[KEY_CURRENT_USER_NAME] = user.fullName
            prefs[KEY_CURRENT_FARM_NAME] = user.farmName
        }
    }

    suspend fun logout() {
        try {
            firebaseAuth?.signOut()
        } catch (e: Exception) {}
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_CURRENT_USER_ID)
            prefs.remove(KEY_CURRENT_USER_EMAIL)
            prefs.remove(KEY_CURRENT_USER_NAME)
            prefs.remove(KEY_CURRENT_FARM_NAME)
        }
    }

    suspend fun autoLoginDemoIfNoUser(): String {
        val existing = userAccountDao.getLastUser()
        if (existing != null) {
            saveSession(existing)
            return existing.userId
        }
        // Seed default owner account for frictionless immediate usage
        val defaultUser = UserAccount(
            userId = "zamindar_owner_1",
            email = "zamindar@khata.farm",
            fullName = "Chaudhry Sahib (Zamindar)",
            phone = "0300-1234567",
            farmName = "Al-Rahman Model Farm",
            passwordHash = CryptoUtil.hashPassword("zamindar123"),
            securityQuestion = "What is your primary crop?",
            securityAnswerHash = CryptoUtil.hashPassword("cotton")
        )
        userAccountDao.insertUser(defaultUser)
        saveSession(defaultUser)
        seedInitialDataIfEmpty(defaultUser.userId)
        return defaultUser.userId
    }

    private suspend fun seedInitialDataIfEmpty(userId: String) {
        val seasonDao = db.seasonDao()
        val farmerDao = db.farmerDao()

        // Seed 2026 Cotton and 2026 Chilli seasons
        val season1 = Season(
            id = "season_cotton_2026",
            userId = userId,
            name = "2026 Cotton Season",
            year = 2026,
            cropType = "Cotton",
            notes = "Kharif 2026 Cotton Crop"
        )
        val season2 = Season(
            id = "season_chilli_2026",
            userId = userId,
            name = "2026 Chilli Season",
            year = 2026,
            cropType = "Chilli",
            notes = "High-yield Red Hybrid Chilli"
        )
        seasonDao.insertSeasons(listOf(season1, season2))

        // Seed initial farmers with realistic land acre ratios
        val farmerA = Farmer(
            id = "farmer_a_id",
            userId = userId,
            name = "Muhammad Aslam",
            phone = "0301-4455667",
            villageOrChak = "Chak 45/12-L",
            landAcres = 10.0,
            notes = "Tenancy plot A, hard-working cotton cultivator"
        )
        val farmerB = Farmer(
            id = "farmer_b_id",
            userId = userId,
            name = "Ghulam Rasool",
            phone = "0302-8877665",
            villageOrChak = "Chak 45/12-L",
            landAcres = 5.0,
            notes = "Tenancy plot B, Chilli specialist"
        )
        val farmerC = Farmer(
            id = "farmer_c_id",
            userId = userId,
            name = "Bashir Ahmad",
            phone = "0304-1122334",
            villageOrChak = "Chak 47/EB",
            landAcres = 5.0,
            notes = "Tenancy plot C"
        )
        farmerDao.insertFarmers(listOf(farmerA, farmerB, farmerC))
    }
}
