package dev.conrados.idatt2506.oving7.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

const val DATABASE_NAME = "MovieDatabase"
const val DATABASE_VERSION = 1
const val ID = "_id"

const val TABLE_MOVIE = "MOVIE"
const val MOVIE_TITLE = "title"
const val MOVIE_DIRECTOR = "director"

const val TABLE_ACTOR = "ACTOR"
const val ACTOR_NAME = "name"

const val TABLE_MOVIE_ACTOR = "MOVIE_ACTOR"
const val MOVIE_ID = "movie_id"
const val ACTOR_ID = "actor_id"

class DatabaseManager(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """create table $TABLE_MOVIE (
                $ID integer primary key autoincrement,
                $MOVIE_TITLE text unique not null,
                $MOVIE_DIRECTOR text not null
            );"""
        )

        db.execSQL(
            """create table $TABLE_ACTOR (
                $ID integer primary key autoincrement,
                $ACTOR_NAME text unique not null
            );"""
        )

        db.execSQL(
            """create table $TABLE_MOVIE_ACTOR (
                $ID integer primary key autoincrement,
                $MOVIE_ID integer,
                $ACTOR_ID integer,
                FOREIGN KEY($MOVIE_ID) REFERENCES $TABLE_MOVIE($ID),
                FOREIGN KEY($ACTOR_ID) REFERENCES $TABLE_ACTOR($ID)
            );"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MOVIE_ACTOR")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ACTOR")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MOVIE")
        onCreate(db)
    }

    fun clear() {
        writableDatabase.use {
            onUpgrade(it, 0, 0)
        }
    }

    private fun insertValue(
        database: SQLiteDatabase,
        table: String,
        field: String,
        value: String
    ): Long {
        val values = ContentValues()
        values.put(field, value.trim())
        return database.insert(table, null, values)
    }

    private fun insertValueIfNotExists(
        database: SQLiteDatabase,
        table: String,
        field: String,
        value: String
    ): Long {
        query(database, table, arrayOf(ID), "$field='${value.trim()}'").use { cursor ->
            return if (cursor.count != 0) {
                cursor.moveToFirst()
                cursor.getLong(0)
            } else {
                insertValue(database, table, field, value)
            }
        }
    }

    fun insertMovie(title: String, director: String, actors: List<String>) {
        writableDatabase.use { database ->
            val values = ContentValues()
            values.put(MOVIE_TITLE, title.trim())
            values.put(MOVIE_DIRECTOR, director.trim())
            val movieId = database.insert(TABLE_MOVIE, null, values)

            for (actorName in actors) {
                val actorId = insertValueIfNotExists(database, TABLE_ACTOR, ACTOR_NAME, actorName)
                linkMovieAndActor(database, movieId, actorId)
            }
        }
    }

    private fun linkMovieAndActor(
        database: SQLiteDatabase,
        movieId: Long,
        actorId: Long
    ) {
        val values = ContentValues()
        values.put(MOVIE_ID, movieId)
        values.put(ACTOR_ID, actorId)
        database.insert(TABLE_MOVIE_ACTOR, null, values)
    }

    private fun query(
        database: SQLiteDatabase,
        table: String,
        columns: Array<String>,
        selection: String? = null
    ): Cursor {
        return database.query(table, columns, selection, null, null, null, null)
    }

    private fun readFromCursor(cursor: Cursor, numberOfColumns: Int): ArrayList<String> {
        val result = ArrayList<String>()
        cursor.moveToFirst()
        while (!cursor.isAfterLast) {
            val item = StringBuilder("")
            for (i in 0 until numberOfColumns) {
                item.append("${cursor.getString(i)} ")
            }
            result.add("$item".trim())
            cursor.moveToNext()
        }
        return result
    }

    fun getAllMovies(): List<String> {
        readableDatabase.use { database ->
            query(database, TABLE_MOVIE, arrayOf(MOVIE_TITLE, MOVIE_DIRECTOR)).use { cursor ->
                val result = ArrayList<String>()
                cursor.moveToFirst()
                while (!cursor.isAfterLast) {
                    result.add("${cursor.getString(0)} - ${cursor.getString(1)}")
                    cursor.moveToNext()
                }
                return result
            }
        }
    }

    fun getAllDirectors(): List<String> {
        readableDatabase.use { database ->
            database.rawQuery(
                "SELECT DISTINCT $MOVIE_DIRECTOR FROM $TABLE_MOVIE ORDER BY $MOVIE_DIRECTOR",
                null
            ).use { cursor ->
                val result = ArrayList<String>()
                cursor.moveToFirst()
                while (!cursor.isAfterLast) {
                    result.add(cursor.getString(0))
                    cursor.moveToNext()
                }
                return result
            }
        }
    }

    fun getMoviesByDirector(director: String): List<String> {
        readableDatabase.use { database ->
            query(
                database,
                TABLE_MOVIE,
                arrayOf(MOVIE_TITLE),
                "$MOVIE_DIRECTOR='$director'"
            ).use { cursor ->
                return readFromCursor(cursor, 1)
            }
        }
    }

    fun getActorsByMovie(title: String): List<String> {
        readableDatabase.use { database ->
            val query = """
                SELECT $TABLE_ACTOR.$ACTOR_NAME 
                FROM $TABLE_ACTOR, $TABLE_MOVIE, $TABLE_MOVIE_ACTOR
                WHERE $TABLE_ACTOR.$ID = $TABLE_MOVIE_ACTOR.$ACTOR_ID
                AND $TABLE_MOVIE.$ID = $TABLE_MOVIE_ACTOR.$MOVIE_ID
                AND $TABLE_MOVIE.$MOVIE_TITLE = '$title'
            """
            database.rawQuery(query, null).use { cursor ->
                return readFromCursor(cursor, 1)
            }
        }
    }

    fun getAllMoviesWithActors(): List<String> {
        readableDatabase.use { database ->
            val query = """
                SELECT $TABLE_MOVIE.$MOVIE_TITLE, $TABLE_MOVIE.$MOVIE_DIRECTOR, $TABLE_ACTOR.$ACTOR_NAME
                FROM $TABLE_MOVIE, $TABLE_ACTOR, $TABLE_MOVIE_ACTOR
                WHERE $TABLE_MOVIE.$ID = $TABLE_MOVIE_ACTOR.$MOVIE_ID
                AND $TABLE_ACTOR.$ID = $TABLE_MOVIE_ACTOR.$ACTOR_ID
                ORDER BY $TABLE_MOVIE.$MOVIE_TITLE
            """
            database.rawQuery(query, null).use { cursor ->
                return readFromCursor(cursor, 3)
            }
        }
    }
}

