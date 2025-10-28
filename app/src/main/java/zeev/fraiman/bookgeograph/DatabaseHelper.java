package zeev.fraiman.bookgeograph;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.HashMap;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "bookgeograph.db";
    private static final int DATABASE_VERSION = 3;

    private static final String TABLE_BOOKS = "books";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_AUTHOR = "author";
    private static final String COLUMN_URL = "url";
    private static final String COLUMN_LOCAL_PATH = "local_path";

    private static final String TABLE_PLACES = "places";
    private static final String COLUMN_BOOK_ID = "book_id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_LAT = "lat";
    private static final String COLUMN_LNG = "lng";
    private static final String COLUMN_MENTIONS = "mentions";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createBooksTable = "CREATE TABLE " + TABLE_BOOKS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_AUTHOR + " TEXT, " +
                COLUMN_URL + " TEXT, " +
                COLUMN_LOCAL_PATH + " TEXT)";
        db.execSQL(createBooksTable);

        String createPlacesTable = "CREATE TABLE " + TABLE_PLACES + " (" +
                COLUMN_BOOK_ID + " INTEGER, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_LAT + " REAL, " +
                COLUMN_LNG + " REAL, " +
                COLUMN_MENTIONS + " INTEGER)";
        db.execSQL(createPlacesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLACES);
        onCreate(db);
    }

    public long insertBook(Book book) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ID, book.getId());
        values.put(COLUMN_TITLE, book.getTitle());
        if (book.getAuthors() != null && !book.getAuthors().isEmpty()) {
            values.put(COLUMN_AUTHOR, book.getAuthors().get(0).getName());
        }
        values.put(COLUMN_URL, book.getUrl());
        values.put(COLUMN_LOCAL_PATH, book.getLocalPath());

        long id = db.insertWithOnConflict(TABLE_BOOKS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return id;
    }

    public Map<String, String> getBookInfo(int bookId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        Map<String, String> bookInfo = new HashMap<>();
        try {
            cursor = db.query(TABLE_BOOKS, new String[]{COLUMN_URL, COLUMN_LOCAL_PATH}, COLUMN_ID + "=?", new String[]{String.valueOf(bookId)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int urlColIndex = cursor.getColumnIndex(COLUMN_URL);
                int pathColIndex = cursor.getColumnIndex(COLUMN_LOCAL_PATH);
                if (urlColIndex != -1) {
                    bookInfo.put("url", cursor.getString(urlColIndex));
                }
                if (pathColIndex != -1) {
                    bookInfo.put("local_path", cursor.getString(pathColIndex));
                }
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        return bookInfo;
    }

    // Новый метод для обновления пути к локальному файлу
    public void updateBookLocalPath(int bookId, String path) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_LOCAL_PATH, path);
        db.update(TABLE_BOOKS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(bookId)});
        db.close();
    }

    public void insertPlace(Place place) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_BOOK_ID, place.getBookId());
        values.put(COLUMN_NAME, place.getName());
        values.put(COLUMN_LAT, place.getLat());
        values.put(COLUMN_LNG, place.getLng());
        values.put(COLUMN_MENTIONS, place.getMentions());
        db.insertWithOnConflict(TABLE_PLACES, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }
}
