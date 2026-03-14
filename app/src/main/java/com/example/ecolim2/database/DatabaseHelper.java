package com.example.ecolim2.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.ecolim2.models.Residuo;
import com.example.ecolim2.models.ReporteLugar;
import com.example.ecolim2.models.User;
import com.example.ecolim2.utils.HashUtils;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "ecolim.db";
    private static final int    DB_VERSION = 2;  // subir versión para migración

    // Tabla usuarios
    private static final String TABLE_USERS     = "users";
    private static final String COL_U_ID        = "id";
    private static final String COL_U_NAME      = "name";
    private static final String COL_U_EMAIL     = "email";
    private static final String COL_U_PASSWORD  = "password";
    private static final String COL_U_SPECIALTY = "specialty";

    // Tabla residuos
    private static final String TABLE_RESIDUOS  = "residuos";
    private static final String COL_R_ID        = "id";
    private static final String COL_R_NAME      = "name";
    private static final String COL_R_CATEGORY  = "category";
    private static final String COL_R_QUANTITY  = "quantity";
    private static final String COL_R_NOTES     = "notes";
    private static final String COL_R_DATE      = "date";
    private static final String COL_R_USER_ID   = "user_id";

    // Tabla reportes
    private static final String TABLE_REPORTES    = "reportes";
    private static final String COL_P_ID          = "id";
    private static final String COL_P_DESCRIPCION = "descripcion";
    private static final String COL_P_FOTO        = "foto_path";
    private static final String COL_P_ESTADO      = "estado";
    private static final String COL_P_FECHA       = "fecha";
    private static final String COL_P_USER_ID     = "user_id";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null)
            instance = new DatabaseHelper(context.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Usuarios
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_U_ID        + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_U_NAME      + " TEXT NOT NULL, "
                + COL_U_EMAIL     + " TEXT NOT NULL UNIQUE, "
                + COL_U_PASSWORD  + " TEXT NOT NULL, "
                + COL_U_SPECIALTY + " TEXT)");

        // Residuos
        db.execSQL("CREATE TABLE " + TABLE_RESIDUOS + " ("
                + COL_R_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_R_NAME     + " TEXT NOT NULL, "
                + COL_R_CATEGORY + " TEXT NOT NULL, "
                + COL_R_QUANTITY + " REAL NOT NULL, "
                + COL_R_NOTES    + " TEXT, "
                + COL_R_DATE     + " TEXT, "
                + COL_R_USER_ID  + " INTEGER, "
                + "FOREIGN KEY(" + COL_R_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COL_U_ID + "))");

        // Reportes de lugares
        db.execSQL("CREATE TABLE " + TABLE_REPORTES + " ("
                + COL_P_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_P_DESCRIPCION + " TEXT, "
                + COL_P_FOTO        + " TEXT, "
                + COL_P_ESTADO      + " TEXT DEFAULT 'Pendiente', "
                + COL_P_FECHA       + " TEXT, "
                + COL_P_USER_ID     + " INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPORTES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESIDUOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ═══════════════════════════════════════════════════════════════
    //  USUARIOS
    // ═══════════════════════════════════════════════════════════════

    public boolean registerUser(User user) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_U_NAME,      user.getName());
        cv.put(COL_U_EMAIL,     user.getEmail().toLowerCase().trim());
        cv.put(COL_U_PASSWORD,  HashUtils.sha256(user.getPassword()));
        cv.put(COL_U_SPECIALTY, user.getSpecialty());
        long result = db.insert(TABLE_USERS, null, cv);
        db.close();
        return result != -1;
    }

    public User loginUser(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COL_U_EMAIL + "=? AND " + COL_U_PASSWORD + "=?",
                new String[]{email.toLowerCase().trim(), HashUtils.sha256(password)},
                null, null, null);
        User user = null;
        if (cursor.moveToFirst()) user = cursorToUser(cursor);
        cursor.close();
        db.close();
        return user;
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_U_ID},
                COL_U_EMAIL + "=?",
                new String[]{email.toLowerCase().trim()},
                null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        db.close();
        return exists;
    }

    public boolean updateUser(User user) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_U_NAME,      user.getName());
        cv.put(COL_U_EMAIL,     user.getEmail().toLowerCase().trim());
        cv.put(COL_U_SPECIALTY, user.getSpecialty());
        int rows = db.update(TABLE_USERS, cv,
                COL_U_ID + "=?", new String[]{String.valueOf(user.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteUser(int userId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_REPORTES, COL_P_USER_ID + "=?", new String[]{String.valueOf(userId)});
        db.delete(TABLE_RESIDUOS, COL_R_USER_ID + "=?", new String[]{String.valueOf(userId)});
        int rows = db.delete(TABLE_USERS, COL_U_ID + "=?", new String[]{String.valueOf(userId)});
        db.close();
        return rows > 0;
    }

    private User cursorToUser(Cursor c) {
        User u = new User();
        u.setId(c.getInt(c.getColumnIndexOrThrow(COL_U_ID)));
        u.setName(c.getString(c.getColumnIndexOrThrow(COL_U_NAME)));
        u.setEmail(c.getString(c.getColumnIndexOrThrow(COL_U_EMAIL)));
        u.setSpecialty(c.getString(c.getColumnIndexOrThrow(COL_U_SPECIALTY)));
        return u;
    }

    // ═══════════════════════════════════════════════════════════════
    //  RESIDUOS
    // ═══════════════════════════════════════════════════════════════

    public boolean addResiduo(Residuo r) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_R_NAME,     r.getName());
        cv.put(COL_R_CATEGORY, r.getCategory());
        cv.put(COL_R_QUANTITY, r.getQuantity());
        cv.put(COL_R_NOTES,    r.getNotes());
        cv.put(COL_R_DATE,     r.getDate());
        cv.put(COL_R_USER_ID,  r.getUserId());
        long result = db.insert(TABLE_RESIDUOS, null, cv);
        db.close();
        return result != -1;
    }

    public List<Residuo> getResiduosByUser(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        List<Residuo> list = new ArrayList<>();
        Cursor c = db.query(TABLE_RESIDUOS, null,
                COL_R_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, COL_R_DATE + " DESC");
        while (c.moveToNext()) list.add(cursorToResiduo(c));
        c.close();
        db.close();
        return list;
    }

    public List<Residuo> searchResiduosByName(int userId, String query) {
        SQLiteDatabase db = getReadableDatabase();
        List<Residuo> list = new ArrayList<>();
        Cursor c = db.query(TABLE_RESIDUOS, null,
                COL_R_USER_ID + "=? AND " + COL_R_NAME + " LIKE ?",
                new String[]{String.valueOf(userId), "%" + query + "%"},
                null, null, COL_R_DATE + " DESC");
        while (c.moveToNext()) list.add(cursorToResiduo(c));
        c.close();
        db.close();
        return list;
    }

    public boolean updateResiduo(Residuo r) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_R_NAME,     r.getName());
        cv.put(COL_R_CATEGORY, r.getCategory());
        cv.put(COL_R_QUANTITY, r.getQuantity());
        cv.put(COL_R_NOTES,    r.getNotes());
        int rows = db.update(TABLE_RESIDUOS, cv,
                COL_R_ID + "=?", new String[]{String.valueOf(r.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteResiduo(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_RESIDUOS, COL_R_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public int countResiduosByUser(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_RESIDUOS
                        + " WHERE " + COL_R_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        db.close();
        return count;
    }

    public double totalKgByUser(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT SUM(" + COL_R_QUANTITY + ") FROM " + TABLE_RESIDUOS
                        + " WHERE " + COL_R_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        db.close();
        return total;
    }

    private Residuo cursorToResiduo(Cursor c) {
        Residuo r = new Residuo();
        r.setId(c.getInt(c.getColumnIndexOrThrow(COL_R_ID)));
        r.setName(c.getString(c.getColumnIndexOrThrow(COL_R_NAME)));
        r.setCategory(c.getString(c.getColumnIndexOrThrow(COL_R_CATEGORY)));
        r.setQuantity(c.getDouble(c.getColumnIndexOrThrow(COL_R_QUANTITY)));
        r.setNotes(c.getString(c.getColumnIndexOrThrow(COL_R_NOTES)));
        r.setDate(c.getString(c.getColumnIndexOrThrow(COL_R_DATE)));
        r.setUserId(c.getInt(c.getColumnIndexOrThrow(COL_R_USER_ID)));
        return r;
    }

    // ═══════════════════════════════════════════════════════════════
    //  REPORTES DE LUGARES
    // ═══════════════════════════════════════════════════════════════

    public boolean addReporte(ReporteLugar r) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_P_DESCRIPCION, r.getDescripcion());
        cv.put(COL_P_FOTO,        r.getFotoPath());
        cv.put(COL_P_ESTADO,      r.getEstado());
        cv.put(COL_P_FECHA,       r.getFecha());
        cv.put(COL_P_USER_ID,     r.getUserId());
        long result = db.insert(TABLE_REPORTES, null, cv);
        db.close();
        return result != -1;
    }

    public List<ReporteLugar> getReportesByUser(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        List<ReporteLugar> list = new ArrayList<>();
        Cursor c = db.query(TABLE_REPORTES, null,
                COL_P_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, COL_P_FECHA + " DESC");
        while (c.moveToNext()) list.add(cursorToReporte(c));
        c.close();
        db.close();
        return list;
    }

    public boolean updateEstadoReporte(int id, String nuevoEstado) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_P_ESTADO, nuevoEstado);
        int rows = db.update(TABLE_REPORTES, cv,
                COL_P_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public boolean deleteReporte(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_REPORTES, COL_P_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public int countReportesByUser(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_REPORTES
                        + " WHERE " + COL_P_USER_ID + "=?",
                new String[]{String.valueOf(userId)});
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        db.close();
        return count;
    }

    private ReporteLugar cursorToReporte(Cursor c) {
        ReporteLugar r = new ReporteLugar();
        r.setId(c.getInt(c.getColumnIndexOrThrow(COL_P_ID)));
        r.setDescripcion(c.getString(c.getColumnIndexOrThrow(COL_P_DESCRIPCION)));
        r.setFotoPath(c.getString(c.getColumnIndexOrThrow(COL_P_FOTO)));
        r.setEstado(c.getString(c.getColumnIndexOrThrow(COL_P_ESTADO)));
        r.setFecha(c.getString(c.getColumnIndexOrThrow(COL_P_FECHA)));
        r.setUserId(c.getInt(c.getColumnIndexOrThrow(COL_P_USER_ID)));
        return r;
    }
}