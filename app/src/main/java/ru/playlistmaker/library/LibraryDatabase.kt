package ru.playlistmaker.library

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ru.playlistmaker.domain.Track

data class Playlist(val id: Long, val name: String, val description: String, val trackCount: Int, val coverPath: String?)

@Entity(tableName = "tracks")
data class TrackEntity(@PrimaryKey val id: Long, val name: String, val artist: String, val duration: Long, val artwork: String?, val preview: String?, val favorite: Boolean)
@Entity(tableName = "playlists")
data class PlaylistEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val description: String, val coverPath: String? = null)
@Entity(tableName = "playlist_tracks", primaryKeys = ["playlist_id", "track_id"])
data class PlaylistTrackEntity(@ColumnInfo(name = "playlist_id") val playlistId: Long, @ColumnInfo(name = "track_id") val trackId: Long, val added: Long)

private fun TrackEntity.model() = Track(id, name, artist, duration, artwork, preview, favorite)
private fun Track.entity(favorite: Boolean) = TrackEntity(id, name, artist, durationMillis, artworkUrl, previewUrl, favorite)

@Dao
abstract class LibraryDao {
    @Query("SELECT * FROM tracks WHERE id=:id") abstract fun track(id: Long): TrackEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) abstract fun putTrack(track: TrackEntity)
    @Insert abstract fun createPlaylist(playlist: PlaylistEntity): Long
    @Query("SELECT p.id,p.name,p.description,p.coverPath,COUNT(pt.track_id) AS trackCount FROM playlists p LEFT JOIN playlist_tracks pt ON pt.playlist_id=p.id GROUP BY p.id ORDER BY p.id DESC") abstract fun playlists(): List<Playlist>
    @Query("SELECT * FROM playlists WHERE id=:id") abstract fun rawPlaylist(id: Long): PlaylistEntity?
    @Query("SELECT * FROM tracks WHERE favorite=1 ORDER BY id DESC") abstract fun favorites(): List<TrackEntity>
    @Query("SELECT t.* FROM tracks t JOIN playlist_tracks pt ON pt.track_id=t.id WHERE pt.playlist_id=:id ORDER BY pt.added DESC") abstract fun playlistTracks(id: Long): List<TrackEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE) abstract fun insertLink(link: PlaylistTrackEntity): Long
    @Query("DELETE FROM playlist_tracks WHERE playlist_id=:playlistId AND track_id=:trackId") abstract fun removeTrack(playlistId: Long, trackId: Long)
    @Query("DELETE FROM playlist_tracks WHERE playlist_id=:id") abstract fun removeLinks(id: Long)
    @Query("DELETE FROM playlists WHERE id=:id") abstract fun removePlaylist(id: Long)
    @Query("UPDATE tracks SET favorite=0 WHERE id=:id") abstract fun removeFavorite(id: Long)
    @Query("INSERT OR IGNORE INTO playlist_tracks (playlist_id,track_id,added) SELECT :target,track_id,added FROM playlist_tracks WHERE playlist_id=:source") abstract fun copyLinks(source: Long, target: Long)
    @Transaction open fun store(track: Track) { putTrack(track.entity(track(track.id)?.favorite ?: false)) }
    @Transaction open fun toggle(track: Track): Boolean { val next = !(track(track.id)?.favorite ?: false); putTrack(track.entity(next)); return next }
    @Transaction open fun add(id: Long, track: Track): Boolean { require(rawPlaylist(id) != null); store(track); return insertLink(PlaylistTrackEntity(id, track.id, System.currentTimeMillis())) != -1L }
    @Transaction open fun delete(id: Long) { removeLinks(id); removePlaylist(id) }
    @Transaction open fun merge(source: Long, target: Long) { require(source != target && rawPlaylist(source) != null && rawPlaylist(target) != null); copyLinks(source, target); delete(source) }
}

@Database(entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() { abstract fun library(): LibraryDao }

class LibraryDatabase(context: Context, databaseName: String = "playlist-maker.db") {
    private val database = Room.databaseBuilder(context, AppDatabase::class.java, databaseName).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()
    private val dao = database.library()
    fun close() = database.close()
    fun storeTrack(track: Track) = dao.store(track)
    fun createPlaylist(name: String, description: String, coverPath: String? = null): Long { require(name.trim().isNotEmpty()); return dao.createPlaylist(PlaylistEntity(name = name.trim(), description = description.trim(), coverPath = coverPath)) }
    fun playlists() = dao.playlists()
    fun playlist(id: Long) = playlists().firstOrNull { it.id == id }
    fun track(id: Long) = dao.track(id)?.model()
    fun isFavorite(id: Long) = dao.track(id)?.favorite ?: false
    fun toggleFavorite(track: Track) = dao.toggle(track)
    fun favorites() = dao.favorites().map { it.model() }
    fun removeFavorite(id: Long) = dao.removeFavorite(id)
    fun playlistTracks(id: Long) = dao.playlistTracks(id).map { it.model() }
    fun addToPlaylist(id: Long, track: Track) = dao.add(id, track)
    fun removeTrack(playlistId: Long, trackId: Long) = dao.removeTrack(playlistId, trackId)
    fun deletePlaylist(id: Long) = dao.delete(id)
    fun mergePlaylists(source: Long, target: Long) = dao.merge(source, target)
    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) { db.execSQL("ALTER TABLE playlists ADD COLUMN coverPath TEXT") }
        }
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE tracks_new (id INTEGER NOT NULL PRIMARY KEY, name TEXT NOT NULL, artist TEXT NOT NULL, duration INTEGER NOT NULL, artwork TEXT, preview TEXT, favorite INTEGER NOT NULL)")
                db.execSQL("INSERT INTO tracks_new SELECT id,name,artist,duration,artwork,preview,favorite FROM tracks")
                db.execSQL("CREATE TABLE playlists_new (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, description TEXT NOT NULL)")
                db.execSQL("INSERT INTO playlists_new SELECT id,name,description FROM playlists")
                db.execSQL("CREATE TABLE playlist_tracks_new (playlist_id INTEGER NOT NULL, track_id INTEGER NOT NULL, added INTEGER NOT NULL, PRIMARY KEY(playlist_id,track_id))")
                db.execSQL("INSERT INTO playlist_tracks_new SELECT playlist_id,track_id,added FROM playlist_tracks")
                db.execSQL("DROP TABLE playlist_tracks"); db.execSQL("DROP TABLE tracks"); db.execSQL("DROP TABLE playlists")
                db.execSQL("ALTER TABLE tracks_new RENAME TO tracks"); db.execSQL("ALTER TABLE playlists_new RENAME TO playlists"); db.execSQL("ALTER TABLE playlist_tracks_new RENAME TO playlist_tracks")
            }
        }
    }
}
