package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = :userId LIMIT 1")
    fun getUserProfile(userId: String = "default_user"): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profiles SET placementStatus = :status WHERE id = :userId")
    suspend fun updatePlacementStatus(status: String, userId: String = "default_user")

    @Query("UPDATE user_profiles SET isStealthModeEnabled = :enabled WHERE id = :userId")
    suspend fun updateStealthMode(enabled: Boolean, userId: String = "default_user")

    @Query("UPDATE user_profiles SET profileVisibility = :visibility WHERE id = :userId")
    suspend fun updateProfileVisibility(visibility: String, userId: String = "default_user")

    @Query("UPDATE user_profiles SET allowEnterpriseApiSync = :enabled WHERE id = :userId")
    suspend fun updateEnterpriseApiSync(enabled: Boolean, userId: String = "default_user")
}

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY id DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPosts(posts: List<PostEntity>)

    @Query("UPDATE posts SET isLiked = :isLiked, likesCount = likesCount + (CASE WHEN :isLiked THEN 1 ELSE -1 END) WHERE id = :postId")
    suspend fun toggleLike(postId: Int, isLiked: Boolean)
}

@Dao
interface JobListingDao {
    @Query("SELECT * FROM job_listings ORDER BY matchScore DESC")
    fun getAllJobs(): Flow<List<JobListingEntity>>

    @Query("SELECT * FROM job_listings WHERE isSaved = 1")
    fun getSavedJobs(): Flow<List<JobListingEntity>>

    @Query("SELECT * FROM job_listings WHERE applicationStatus != 'NOT_APPLIED'")
    fun getAppliedJobs(): Flow<List<JobListingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: JobListingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllJobs(jobs: List<JobListingEntity>)

    @Query("UPDATE job_listings SET isSaved = :isSaved WHERE id = :jobId")
    suspend fun setSavedStatus(jobId: String, isSaved: Boolean)

    @Query("UPDATE job_listings SET applicationStatus = :status WHERE id = :jobId")
    suspend fun updateApplicationStatus(jobId: String, status: String)
}

@Dao
interface ConnectionDao {
    @Query("SELECT * FROM connections")
    fun getAllConnections(): Flow<List<ConnectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConnection(connection: ConnectionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllConnections(connections: List<ConnectionEntity>)

    @Query("UPDATE connections SET status = :status WHERE id = :id")
    suspend fun updateConnectionStatus(id: Int, status: String)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY id DESC")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMessages(messages: List<MessageEntity>)
}

@Dao
interface EnterpriseApiDao {
    @Query("SELECT * FROM enterprise_api_configs")
    fun getAllConfigs(): Flow<List<EnterpriseApiConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: EnterpriseApiConfigEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllConfigs(configs: List<EnterpriseApiConfigEntity>)

    @Query("UPDATE enterprise_api_configs SET status = :status, lastSyncTime = :syncTime WHERE apiId = :apiId")
    suspend fun updateStatus(apiId: String, status: String, syncTime: String)
}
