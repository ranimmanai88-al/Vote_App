package com.example.vote_app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.Random;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Informations de la base de données
    private static final String DATABASE_NAME = "VoteApp.db";
    private static final int DATABASE_VERSION = 2;

    // Table Users
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_FULLNAME = "fullname";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_VOTER_ID = "voter_id";
    private static final String COLUMN_VOTING_ZONE = "voting_zone";
    private static final String COLUMN_VERIFICATION_STATUS = "verification_status";
    private static final String COLUMN_REGISTRATION_DATE = "registration_date";

    // Création de la table Users
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + "("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_FULLNAME + " TEXT,"
                    + COLUMN_EMAIL + " TEXT UNIQUE,"
                    + COLUMN_USERNAME + " TEXT UNIQUE,"
                    + COLUMN_PASSWORD + " TEXT,"
                    + COLUMN_VOTER_ID + " TEXT UNIQUE,"
                    + COLUMN_VOTING_ZONE + " TEXT UNIQUE,"
                    + COLUMN_VERIFICATION_STATUS + " TEXT DEFAULT 'Pending',"
                    + COLUMN_REGISTRATION_DATE + " TEXT"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        addDefaultUser(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Migration vers la version 2 - Ajout des nouvelles colonnes
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_VOTER_ID + " TEXT UNIQUE");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_VOTING_ZONE + " TEXT UNIQUE");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_VERIFICATION_STATUS + " TEXT DEFAULT 'Pending'");
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_REGISTRATION_DATE + " TEXT");

            // Mettre à jour l'utilisateur admin existant
            updateExistingUsers(db);
        }
    }

    // Mettre à jour les utilisateurs existants
    private void updateExistingUsers(SQLiteDatabase db) {
        // Donner des valeurs par défaut aux utilisateurs existants
        ContentValues values = new ContentValues();
        values.put(COLUMN_VOTER_ID, generateUniqueVoterId());
        values.put(COLUMN_VOTING_ZONE, generateUniqueVotingZone(db));
        values.put(COLUMN_VERIFICATION_STATUS, "Verified");
        values.put(COLUMN_REGISTRATION_DATE, "2024-01-01"); // Date par défaut

        db.update(TABLE_USERS, values, null, null);
    }

    // Ajouter un utilisateur par défaut MODIFIÉ
    private void addDefaultUser(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULLNAME, "Admin User");
        values.put(COLUMN_EMAIL, "admin@voteapp.com");
        values.put(COLUMN_USERNAME, "admin");
        values.put(COLUMN_PASSWORD, "admin123");
        values.put(COLUMN_VOTER_ID, generateUniqueVoterId());
        values.put(COLUMN_VOTING_ZONE, generateUniqueVotingZone(db));
        values.put(COLUMN_VERIFICATION_STATUS, "Verified");
        values.put(COLUMN_REGISTRATION_DATE, java.text.SimpleDateFormat.getDateInstance().format(new java.util.Date()));

        db.insert(TABLE_USERS, null, values);
    }

    // === NOUVELLES MÉTHODES POUR LE SYSTÈME DE ZONES ===

    // Générer un ID électeur unique
    private String generateUniqueVoterId() {
        return "VTR-" + new java.text.SimpleDateFormat("yyyy").format(new java.util.Date()) +
                "-" + String.format("%05d", new Random().nextInt(100000));
    }

    // Générer une zone de vote UNIQUE
    private String generateUniqueVotingZone(SQLiteDatabase db) {
        String newZone;
        int attempt = 0;

        do {
            // Générer une zone unique : ZONE_X_XXX
            String prefix = "ZONE";
            char letter = (char) ('A' + (attempt % 26)); // A, B, C...
            int number = new Random().nextInt(900) + 100; // 100-999

            newZone = prefix + "_" + letter + "_" + number;
            attempt++;

        } while (isZoneExists(db, newZone) && attempt < 100);

        return newZone;
    }

    // Vérifier si une zone existe déjà
    private boolean isZoneExists(SQLiteDatabase db, String zone) {
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM " + TABLE_USERS + " WHERE " + COLUMN_VOTING_ZONE + " = ?",
                new String[]{zone}
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // === MÉTHODES EXISTANTES MODIFIÉES ===

    // Méthode pour ajouter un nouvel utilisateur (SIGN UP) MODIFIÉE
    public boolean addUser(String fullname, String email, String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FULLNAME, fullname);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);

        // NOUVEAUX CHAMPS - Zone unique pour chaque électeur
        values.put(COLUMN_VOTER_ID, generateUniqueVoterId());
        values.put(COLUMN_VOTING_ZONE, generateUniqueVotingZone(db));
        values.put(COLUMN_VERIFICATION_STATUS, "Pending");
        values.put(COLUMN_REGISTRATION_DATE, java.text.SimpleDateFormat.getDateInstance().format(new java.util.Date()));

        long result = db.insert(TABLE_USERS, null, values);
        db.close();

        return result != -1;
    }

    // === NOUVELLES MÉTHODES POUR RÉCUPÉRER LES DONNÉES ÉLECTEUR ===

    // Récupérer toutes les informations d'un électeur par email
    public Voter getVoterByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Voter voter = null;

        String query = "SELECT * FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});

        if (cursor.moveToFirst()) {
            voter = new Voter(
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VOTER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULLNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VOTING_ZONE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VERIFICATION_STATUS)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REGISTRATION_DATE))
            );
        }
        cursor.close();
        db.close();
        return voter;
    }

    // Récupérer la zone de vote d'un utilisateur
    public String getVotingZoneByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String votingZone = null;

        Cursor cursor = db.rawQuery(
                "SELECT " + COLUMN_VOTING_ZONE + " FROM " + TABLE_USERS + " WHERE " + COLUMN_EMAIL + " = ?",
                new String[]{email}
        );

        if (cursor.moveToFirst()) {
            votingZone = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return votingZone;
    }

    // Vérifier si une zone est déjà assignée
    public boolean isZoneAssigned(String zone) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM " + TABLE_USERS + " WHERE " + COLUMN_VOTING_ZONE + " = ?",
                new String[]{zone}
        );
        boolean assigned = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return assigned;
    }

    // Mettre à jour le statut de vérification
    public boolean updateVerificationStatus(String email, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_VERIFICATION_STATUS, status);

        int result = db.update(TABLE_USERS, values, COLUMN_EMAIL + " = ?", new String[]{email});
        db.close();
        return result > 0;
    }

    // === MÉTHODES EXISTANTES CONSERVÉES ===

    // Méthode pour vérifier les identifiants de connexion (LOGIN)
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_ID};
        String selection = COLUMN_USERNAME + " = ?" + " AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(
                TABLE_USERS,
                columns,
                selection,
                selectionArgs,
                null, null, null
        );

        int count = cursor.getCount();
        cursor.close();
        db.close();

        return count > 0;
    }

    // Méthode pour vérifier si un username existe déjà
    public boolean checkUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_ID};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = db.query(
                TABLE_USERS,
                columns,
                selection,
                selectionArgs,
                null, null, null
        );

        int count = cursor.getCount();
        cursor.close();
        db.close();

        return count > 0;
    }

    // Méthode pour vérifier si un email existe déjà
    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_ID};
        String selection = COLUMN_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(
                TABLE_USERS,
                columns,
                selection,
                selectionArgs,
                null, null, null
        );

        int count = cursor.getCount();
        cursor.close();
        db.close();

        return count > 0;
    }

    // Méthode pour récupérer les informations d'un utilisateur
    public User getUserInfo(String username) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_FULLNAME, COLUMN_EMAIL, COLUMN_USERNAME};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = db.query(
                TABLE_USERS,
                columns,
                selection,
                selectionArgs,
                null, null, null
        );

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FULLNAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USERNAME))
            );
            cursor.close();
        }

        db.close();
        return user;
    }

    // Méthode pour réinitialiser le mot de passe
    public boolean resetPassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);

        String whereClause = COLUMN_EMAIL + " = ?";
        String[] whereArgs = {email};

        int result = db.update(TABLE_USERS, values, whereClause, whereArgs);
        db.close();

        return result > 0;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);

        int rowsAffected = db.update(TABLE_USERS, values, COLUMN_EMAIL + " = ?", new String[]{email});
        return rowsAffected > 0;
    }

    public boolean updateUserPassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);

        int rowsAffected = db.update(TABLE_USERS, values, COLUMN_EMAIL + " = ?", new String[]{email});
        db.close();

        return rowsAffected > 0;
    }
}