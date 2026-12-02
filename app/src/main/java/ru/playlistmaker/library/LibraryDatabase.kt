package ru.playlistmaker.library

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import ru.playlistmaker.domain.Track

data class Playlist(val id: Long, val name: String, val description: String, val trackCount: Int)

class LibraryDatabase(context: Context, databaseName: String = "playlist-maker.db") : SQLiteOpenHelper(context, databaseName, null, 1) {
    override fun onConfigure(db: SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE tracks (id INTEGER PRIMARY KEY, name TEXT NOT NULL, artist TEXT NOT NULL, duration INTEGER NOT NULL, artwork TEXT, preview TEXT, favorite INTEGER NOT NULL DEFAULT 0)")
        db.execSQL("CREATE TABLE playlists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, description TEXT NOT NULL)")
        db.execSQL("CREATE TABLE playlist_tracks (playlist_id INTEGER NOT NULL REFERENCES playlists(id) ON DELETE CASCADE, track_id INTEGER NOT NULL REFERENCES tracks(id) ON DELETE CASCADE, added INTEGER NOT NULL, PRIMARY KEY (playlist_id, track_id))")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) { error("Migration required: $oldVersion -> $newVersion") }

    private fun values(track: Track) = ContentValues().apply {
        put("id", track.id); put("name", track.name); put("artist", track.artist); put("duration", track.durationMillis)
        put("artwork", track.artworkUrl); put("preview", track.previewUrl)
    }
    private fun saveTrack(db: SQLiteDatabase, track: Track) {
        val data = values(track)
        db.insertWithOnConflict("tracks", null, data, SQLiteDatabase.CONFLICT_IGNORE)
        data.remove("id")
        db.update("tracks", data, "id = ?", arrayOf(track.id.toString()))
    }
    fun storeTrack(track: Track) = writableDatabase.inTransaction { db -> saveTrack(db, track) }
    fun createPlaylist(name: String, description: String): Long {
        require(name.trim().isNotEmpty())
        return writableDatabase.insertOrThrow("playlists", null, ContentValues().apply {
            put("name", name.trim()); put("description", description.trim())
        })
    }
    fun playlists(): List<Playlist> = readableDatabase.rawQuery(
        "SELECT p.id,p.name,p.description,COUNT(pt.track_id) FROM playlists p LEFT JOIN playlist_tracks pt ON pt.playlist_id=p.id GROUP BY p.id ORDER BY p.id DESC", null
    ).use { c -> buildList { while (c.moveToNext()) add(Playlist(c.getLong(0), c.getString(1), c.getString(2), c.getInt(3))) } }
    fun playlist(id: Long): Playlist? = playlists().firstOrNull { it.id == id }
    fun track(id: Long): Track? = readableDatabase.rawQuery("SELECT id,name,artist,duration,artwork,preview FROM tracks WHERE id=?", arrayOf(id.toString())).use { c -> if (c.moveToFirst()) c.track() else null }
    fun isFavorite(id: Long): Boolean = readableDatabase.rawQuery("SELECT favorite FROM tracks WHERE id=?", arrayOf(id.toString())).use { it.moveToFirst() && it.getInt(0) == 1 }
    fun toggleFavorite(track: Track): Boolean = writableDatabase.inTransaction { db ->
        saveTrack(db, track)
        val selected = db.rawQuery("SELECT favorite FROM tracks WHERE id=?", arrayOf(track.id.toString())).use { it.moveToFirst() && it.getInt(0) == 1 }
        db.update("tracks", ContentValues().apply { put("favorite", if (selected) 0 else 1) }, "id=?", arrayOf(track.id.toString()))
        !selected
    }
    fun favorites(): List<Track> = tracksQuery("SELECT id,name,artist,duration,artwork,preview FROM tracks WHERE favorite=1 ORDER BY id DESC", null)
    fun removeFavorite(id: Long) { writableDatabase.update("tracks", ContentValues().apply { put("favorite", 0) }, "id=?", arrayOf(id.toString())) }
    fun playlistTracks(id: Long): List<Track> = tracksQuery("SELECT t.id,t.name,t.artist,t.duration,t.artwork,t.preview FROM tracks t JOIN playlist_tracks pt ON pt.track_id=t.id WHERE pt.playlist_id=? ORDER BY pt.added DESC", arrayOf(id.toString()))
    private fun tracksQuery(sql: String, args: Array<String>?): List<Track> = readableDatabase.rawQuery(sql, args).use { c -> buildList { while (c.moveToNext()) add(c.track()) } }
    private fun Cursor.track() = Track(getLong(0), getString(1), getString(2), getLong(3), getString(4), getString(5))
    fun addToPlaylist(id: Long, track: Track): Boolean = writableDatabase.inTransaction { db ->
        val exists = db.rawQuery("SELECT 1 FROM playlists WHERE id=?", arrayOf(id.toString())).use { it.moveToFirst() }
        require(exists)
        saveTrack(db, track)
        db.insertWithOnConflict("playlist_tracks", null, ContentValues().apply {
            put("playlist_id", id); put("track_id", track.id); put("added", System.currentTimeMillis())
        }, SQLiteDatabase.CONFLICT_IGNORE) != -1L
    }
    fun removeTrack(playlistId: Long, trackId: Long) { writableDatabase.delete("playlist_tracks", "playlist_id=? AND track_id=?", arrayOf(playlistId.toString(), trackId.toString())) }
    fun deletePlaylist(id: Long) { writableDatabase.delete("playlists", "id=?", arrayOf(id.toString())) }
    fun mergePlaylists(source: Long, target: Long) = writableDatabase.inTransaction { db ->
        require(source != target)
        val ids = db.rawQuery("SELECT id FROM playlists WHERE id IN (?,?)", arrayOf(source.toString(), target.toString())).use { it.count }
        require(ids == 2)
        db.execSQL("INSERT OR IGNORE INTO playlist_tracks (playlist_id,track_id,added) SELECT ?,track_id,added FROM playlist_tracks WHERE playlist_id=?", arrayOf(target, source))
        db.delete("playlists", "id=?", arrayOf(source.toString()))
    }
}

private inline fun <T> SQLiteDatabase.inTransaction(block: (SQLiteDatabase) -> T): T {
    beginTransaction()
    return try { block(this).also { setTransactionSuccessful() } } finally { endTransaction() }
}
