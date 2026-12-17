package com.example.unistayy;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "unistay.db";
    private static final int DB_VERSION = 6;

    private final Context appContext;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.appContext = context.getApplicationContext();
    }

    // ==========================================
    // DATABASE CREATION
    // ==========================================

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "student_id TEXT," +
                        "email TEXT NOT NULL UNIQUE," +
                        "password_hash TEXT NOT NULL," +
                        "salt TEXT NOT NULL," +
                        "role TEXT NOT NULL," +
                        "phone TEXT," +
                        "account_status TEXT DEFAULT 'ACTIVE')"
        );

        db.execSQL(
                "CREATE TABLE accommodations (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "owner_id INTEGER," +
                        "name TEXT NOT NULL," +
                        "location TEXT NOT NULL," +
                        "room_type TEXT NOT NULL," +
                        "price INTEGER NOT NULL," +
                        "deposit INTEGER DEFAULT 0," +
                        "description TEXT," +
                        "facilities TEXT," +
                        "phone TEXT," +
                        "availability TEXT DEFAULT 'Available'," +
                        "image_path TEXT," +
                        "status TEXT DEFAULT 'APPROVED')"
        );

        db.execSQL(
                "CREATE TABLE favourites (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "accommodation_id INTEGER," +
                        "UNIQUE(user_id, accommodation_id))"
        );

        db.execSQL(
                "CREATE TABLE comparisons (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "accommodation_id INTEGER," +
                        "UNIQUE(user_id, accommodation_id))"
        );

        db.execSQL(
                "CREATE TABLE reports (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "property_name TEXT," +
                        "report_type TEXT," +
                        "description TEXT," +
                        "status TEXT DEFAULT 'SUBMITTED')"
        );

        db.execSQL(
                "CREATE TABLE notifications (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "title TEXT," +
                        "message TEXT," +
                        "is_read INTEGER DEFAULT 0)"
        );

        db.execSQL(
                "CREATE TABLE messages (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "sender_id INTEGER," +
                        "receiver_id INTEGER," +
                        "accommodation_id INTEGER," +
                        "sender_name TEXT," +
                        "property_name TEXT," +
                        "message TEXT," +
                        "is_read INTEGER DEFAULT 0)"
        );

        createDemoAccount(
                db,
                "Demo Landlord",
                "landlord@unistay.local",
                "Landlord@12345",
                "Landlord"
        );
    }

    // ==========================================
    // DATABASE UPGRADE
    // ==========================================

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        if (oldVersion < 3) {
            db.execSQL(
                    "ALTER TABLE users ADD COLUMN phone TEXT"
            );

            db.execSQL(
                    "ALTER TABLE users ADD COLUMN account_status TEXT DEFAULT 'ACTIVE'"
            );
        }

        if (oldVersion < 4) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS messages (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "sender_id INTEGER," +
                            "receiver_id INTEGER," +
                            "accommodation_id INTEGER," +
                            "sender_name TEXT," +
                            "property_name TEXT," +
                            "message TEXT," +
                            "is_read INTEGER DEFAULT 0)"
            );
        }

        if (oldVersion < 5) {
            db.execSQL(
                    "ALTER TABLE accommodations ADD COLUMN deposit INTEGER DEFAULT 0"
            );
        }

        if (oldVersion < 6) {
            db.execSQL(
                    "ALTER TABLE accommodations ADD COLUMN image_path TEXT"
            );
        }
    }

    // ==========================================
    // PASSWORD SECURITY
    // ==========================================

    private String generateSalt() throws Exception {

        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);

        return Base64.encodeToString(
                bytes,
                Base64.NO_WRAP
        );
    }

    private String hashPassword(
            String password,
            String salt) throws Exception {

        byte[] saltBytes = Base64.decode(
                salt,
                Base64.NO_WRAP
        );

        KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                saltBytes,
                120000,
                256
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance(
                        "PBKDF2WithHmacSHA256"
                );

        byte[] hash = factory
                .generateSecret(spec)
                .getEncoded();

        return Base64.encodeToString(
                hash,
                Base64.NO_WRAP
        );
    }

    // ==========================================
    // DEMO LANDLORD ACCOUNT
    // ==========================================

    private void createDemoAccount(
            SQLiteDatabase db,
            String name,
            String email,
            String password,
            String role) {

        Cursor cursor = db.query(
                "users",
                new String[]{"id"},
                "email=?",
                new String[]{email},
                null, null, null
        );

        boolean exists = cursor.moveToFirst();
        cursor.close();

        if (exists) {
            return;
        }

        try {

            String salt = generateSalt();
            String hash = hashPassword(password, salt);

            ContentValues values = new ContentValues();

            values.put("name", name);
            values.put("email", email);
            values.put("password_hash", hash);
            values.put("salt", salt);
            values.put("role", role);
            values.put("account_status", "ACTIVE");

            long landlordId = db.insert(
                    "users",
                    null,
                    values
            );

            if (landlordId != -1) {

                ContentValues welcomeNotif =
                        new ContentValues();

                welcomeNotif.put(
                        "user_id",
                        landlordId
                );

                welcomeNotif.put(
                        "title",
                        "Landlord Portal Ready"
                );

                welcomeNotif.put(
                        "message",
                        "Add accommodations, manage availability, and reply to student enquiries."
                );

                welcomeNotif.put("is_read", 0);

                db.insert(
                        "notifications",
                        null,
                        welcomeNotif
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // USER REGISTRATION
    // ==========================================

    public boolean registerUser(
            String name,
            String studentID,
            String email,
            String password,
            String role) {

        SQLiteDatabase db = getWritableDatabase();

        try {

            String salt = generateSalt();
            String hash = hashPassword(password, salt);

            ContentValues values = new ContentValues();

            values.put("name", name);
            values.put("student_id", studentID);
            values.put("email", email.toLowerCase().trim());
            values.put("password_hash", hash);
            values.put("salt", salt);
            values.put("role", role);
            values.put("account_status", "ACTIVE");

            return db.insert(
                    "users",
                    null,
                    values
            ) != -1;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean registerLandlord(
            String name,
            String phone,
            String email,
            String password) {

        SQLiteDatabase db = getWritableDatabase();

        try {

            String salt = generateSalt();
            String hash = hashPassword(password, salt);

            ContentValues values = new ContentValues();

            values.put("name", name);
            values.put("phone", phone);
            values.put("email", email.toLowerCase().trim());
            values.put("password_hash", hash);
            values.put("salt", salt);
            values.put("role", "Landlord");
            values.put("account_status", "ACTIVE");

            long id = db.insert(
                    "users",
                    null,
                    values
            );

            if (id != -1) {

                addNotification(
                        (int) id,
                        "Welcome to UniStay Landlord",
                        "Publish your accommodation listings and view student enquiries.",
                        false
                );

                return true;
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==========================================
    // USER LOGIN
    // ==========================================

    public boolean authenticateUser(
            String email,
            String password,
            String role) {

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.query(
                "users",
                new String[]{"password_hash", "salt"},
                "email=? AND role=?",
                new String[]{
                        email.toLowerCase().trim(),
                        role
                },
                null, null, null
        );

        try {

            if (!cursor.moveToFirst()) {
                return false;
            }

            String savedHash = cursor.getString(0);
            String salt = cursor.getString(1);

            String enteredHash = hashPassword(
                    password,
                    salt
            );

            return MessageDigest.isEqual(
                    savedHash.getBytes("UTF-8"),
                    enteredHash.getBytes("UTF-8")
            );

        } catch (Exception e) {

            e.printStackTrace();
            return false;

        } finally {
            cursor.close();
        }
    }

    // ==========================================
    // USER INFORMATION
    // ==========================================

    public Cursor getUser(String email) {

        return getReadableDatabase().query(
                "users",
                null,
                "email=?",
                new String[]{email.toLowerCase().trim()},
                null, null, null
        );
    }

    public Cursor getUserById(int userId) {

        return getReadableDatabase().query(
                "users",
                null,
                "id=?",
                new String[]{String.valueOf(userId)},
                null, null, null
        );
    }

    public String getUserPhone(int userId) {

        Cursor c = getUserById(userId);

        String phone = "";

        if (c != null) {

            if (c.moveToFirst()) {

                int idx = c.getColumnIndex("phone");

                if (idx != -1 && !c.isNull(idx)) {
                    phone = c.getString(idx);
                }
            }

            c.close();
        }

        return phone;
    }

    public boolean updateLandlordProfile(
            int userId,
            String name,
            String phone) {

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("phone", phone);

        return getWritableDatabase().update(
                "users",
                values,
                "id=?",
                new String[]{String.valueOf(userId)}
        ) > 0;
    }

    public boolean updateUserPassword(
            int userId,
            String newPassword) {

        SQLiteDatabase db = getWritableDatabase();

        try {

            String newSalt = generateSalt();
            String newHash = hashPassword(
                    newPassword,
                    newSalt
            );

            ContentValues values = new ContentValues();

            values.put("salt", newSalt);
            values.put("password_hash", newHash);

            return db.update(
                    "users",
                    values,
                    "id=?",
                    new String[]{String.valueOf(userId)}
            ) > 0;

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }

    // ==========================================
    // ADD ACCOMMODATION
    // ==========================================

    // Original method retained for compatibility.
    public long addAccommodation(
            int ownerID,
            String name,
            String location,
            String roomType,
            int price,
            int deposit,
            String description,
            String facilities,
            String phone,
            String availability) {

        return addAccommodation(
                ownerID,
                name,
                location,
                roomType,
                price,
                deposit,
                description,
                facilities,
                phone,
                availability,
                null
        );
    }

    // New method supports accommodation image path.
    public long addAccommodation(
            int ownerID,
            String name,
            String location,
            String roomType,
            int price,
            int deposit,
            String description,
            String facilities,
            String phone,
            String availability,
            String imagePath) {

        SQLiteDatabase db = getWritableDatabase();

        String avail =
                (availability == null ||
                        availability.trim().isEmpty())
                        ? "Available"
                        : availability.trim();

        ContentValues values = new ContentValues();

        values.put("owner_id", ownerID);
        values.put("name", name);
        values.put("location", location);
        values.put("room_type", roomType);
        values.put("price", price);
        values.put("deposit", deposit);
        values.put("description", description);
        values.put("facilities", facilities);
        values.put("phone", phone);
        values.put("availability", avail);
        values.put("image_path", imagePath);
        values.put("status", "APPROVED");

        long inserted = db.insert(
                "accommodations",
                null,
                values
        );

        if (inserted != -1) {

            notifyUsersOfNewAccommodation(
                    ownerID,
                    name,
                    location,
                    price,
                    avail
            );
        }

        return inserted;
    }

    // ==========================================
    // NEW ACCOMMODATION NOTIFICATIONS
    // ==========================================

    private void notifyUsersOfNewAccommodation(
            int ownerID,
            String propertyName,
            String location,
            int price,
            String availability) {

        String title = "New Accommodation: " + propertyName;

        String msg = location +
                " • RM " + price +
                "/month (" + availability + ")";

        addNotification(
                ownerID,
                title,
                msg,
                false
        );

        Cursor students = getReadableDatabase().query(
                "users",
                new String[]{"id"},
                "role=?",
                new String[]{"Student"},
                null, null, null
        );

        if (students != null) {

            while (students.moveToNext()) {

                int studentId = students.getInt(0);

                addNotification(
                        studentId,
                        title,
                        msg,
                        false
                );
            }

            students.close();
        }

        NotificationHelper.triggerNotification(
                appContext,
                (int) (System.currentTimeMillis() % 100000),
                title,
                msg
        );
    }

    // ==========================================
    // UPDATE ACCOMMODATION
    // ==========================================

    // Original method retained for compatibility.
    public boolean updateAccommodation(
            int id,
            String name,
            String location,
            String roomType,
            int price,
            int deposit,
            String description,
            String facilities,
            String phone,
            String availability) {

        return updateAccommodation(
                id,
                name,
                location,
                roomType,
                price,
                deposit,
                description,
                facilities,
                phone,
                availability,
                null
        );
    }

    // New method supports updating image path.
    public boolean updateAccommodation(
            int id,
            String name,
            String location,
            String roomType,
            int price,
            int deposit,
            String description,
            String facilities,
            String phone,
            String availability,
            String imagePath) {

        ContentValues values = new ContentValues();

        values.put("name", name);
        values.put("location", location);
        values.put("room_type", roomType);
        values.put("price", price);
        values.put("deposit", deposit);
        values.put("description", description);
        values.put("facilities", facilities);
        values.put("phone", phone);
        values.put("availability", availability);

        // Only replace the image when a new path is provided.
        if (imagePath != null && !imagePath.trim().isEmpty()) {
            values.put("image_path", imagePath);
        }

        boolean updated = getWritableDatabase().update(
                "accommodations",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;

        if (updated) {

            notifyAvailabilityUpdate(
                    id,
                    name,
                    availability
            );
        }

        return updated;
    }

    // ==========================================
    // ACCOMMODATION LISTINGS
    // ==========================================

    public Cursor getApprovedListings() {

        return getReadableDatabase().query(
                "accommodations",
                null,
                "status=? AND availability=?",
                new String[]{"APPROVED", "Available"},
                null, null, "id DESC"
        );
    }

    public Cursor getOwnerListings(int ownerID) {

        return getReadableDatabase().query(
                "accommodations",
                null,
                "owner_id=?",
                new String[]{String.valueOf(ownerID)},
                null, null, "id DESC"
        );
    }

    public Cursor getAllListings() {

        return getReadableDatabase().query(
                "accommodations",
                null, null, null,
                null, null, "id DESC"
        );
    }

    public int getLandlordListingCount(int ownerId) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM accommodations WHERE owner_id=?",
                new String[]{String.valueOf(ownerId)}
        );

        int count = 0;

        if (cursor != null) {

            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }

            cursor.close();
        }

        return count;
    }

    public int getLandlordAvailableCount(int ownerId) {

        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM accommodations " +
                        "WHERE owner_id=? " +
                        "AND LOWER(availability)='available'",
                new String[]{String.valueOf(ownerId)}
        );

        int count = 0;

        if (cursor != null) {

            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }

            cursor.close();
        }

        return count;
    }

    // ==========================================
    // UPDATE AVAILABILITY
    // ==========================================

    public boolean updateAvailability(
            int id,
            String availability) {

        ContentValues values = new ContentValues();

        values.put("availability", availability);

        boolean updated = getWritableDatabase().update(
                "accommodations",
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;

        if (updated) {

            String propName = getAccommodationName(id);

            notifyAvailabilityUpdate(
                    id,
                    propName,
                    availability
            );
        }

        return updated;
    }

    private String getAccommodationName(int accommodationId) {

        Cursor c = getReadableDatabase().query(
                "accommodations",
                new String[]{"name"},
                "id=?",
                new String[]{String.valueOf(accommodationId)},
                null, null, null
        );

        String name = "Accommodation";

        if (c != null) {

            if (c.moveToFirst()) {
                name = c.getString(0);
            }

            c.close();
        }

        return name;
    }

    private void notifyAvailabilityUpdate(
            int accommodationId,
            String propertyName,
            String availability) {

        String title = "Availability Update: " + propertyName;

        String msg = "Status is now " + availability + ".";

        Cursor favs = getReadableDatabase().query(
                "favourites",
                new String[]{"user_id"},
                "accommodation_id=?",
                new String[]{String.valueOf(accommodationId)},
                null, null, null
        );

        if (favs != null) {

            while (favs.moveToNext()) {

                addNotification(
                        favs.getInt(0),
                        title,
                        msg,
                        false
                );
            }

            favs.close();
        }

        NotificationHelper.triggerNotification(
                appContext,
                (int) (System.currentTimeMillis() % 100000),
                title,
                msg
        );
    }

    // ==========================================
    // DELETE ACCOMMODATION
    // ==========================================

    public boolean deleteAccommodation(int id) {

        return getWritableDatabase().delete(
                "accommodations",
                "id=?",
                new String[]{String.valueOf(id)}
        ) > 0;
    }

    // ==========================================
    // FAVOURITES
    // ==========================================

    public boolean addFavourite(
            int userID,
            int accommodationID) {

        ContentValues values = new ContentValues();

        values.put("user_id", userID);
        values.put("accommodation_id", accommodationID);

        return getWritableDatabase().insertWithOnConflict(
                "favourites",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        ) != -1;
    }

    public void removeFavourite(
            int userID,
            int accommodationID) {

        getWritableDatabase().delete(
                "favourites",
                "user_id=? AND accommodation_id=?",
                new String[]{
                        String.valueOf(userID),
                        String.valueOf(accommodationID)
                }
        );
    }

    // ==========================================
    // REPORTS
    // ==========================================

    public boolean addReport(
            int userID,
            String property,
            String type,
            String description) {

        ContentValues values = new ContentValues();

        values.put("user_id", userID);
        values.put("property_name", property);
        values.put("report_type", type);
        values.put("description", description);

        return getWritableDatabase().insert(
                "reports",
                null,
                values
        ) != -1;
    }

    // ==========================================
    // NOTIFICATIONS
    // ==========================================

    public void addNotification(
            int userID,
            String title,
            String message) {

        addNotification(
                userID,
                title,
                message,
                false
        );
    }

    public void addNotification(
            int userID,
            String title,
            String message,
            boolean triggerSystemAlert) {

        ContentValues values = new ContentValues();

        values.put("user_id", userID);
        values.put("title", title);
        values.put("message", message);
        values.put("is_read", 0);

        getWritableDatabase().insert(
                "notifications",
                null,
                values
        );

        if (triggerSystemAlert) {

            NotificationHelper.triggerNotification(
                    appContext,
                    (int) (System.currentTimeMillis() % 100000),
                    title,
                    message
            );
        }
    }

    public Cursor getNotifications(int userID) {

        return getReadableDatabase().query(
                "notifications",
                null,
                "user_id=?",
                new String[]{String.valueOf(userID)},
                null, null, "id DESC"
        );
    }

    public int getUnreadNotificationCount(int userID) {

        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM notifications " +
                        "WHERE user_id=? AND is_read=0",
                new String[]{String.valueOf(userID)}
        );

        int count = 0;

        if (c.moveToFirst()) {
            count = c.getInt(0);
        }

        c.close();

        return count;
    }

    public void markNotificationsAsRead(int userID) {

        ContentValues values = new ContentValues();

        values.put("is_read", 1);

        getWritableDatabase().update(
                "notifications",
                values,
                "user_id=?",
                new String[]{String.valueOf(userID)}
        );
    }

    // ==========================================
    // MESSAGES AND ENQUIRIES
    // ==========================================

    public boolean sendMessage(
            int senderID,
            int receiverID,
            int accommodationID,
            String senderName,
            String propertyName,
            String message) {

        return sendEnquiryOrMessage(
                senderID,
                receiverID,
                accommodationID,
                senderName,
                propertyName,
                message,
                false
        );
    }

    public boolean sendEnquiryOrMessage(
            int senderID,
            int receiverID,
            int accommodationID,
            String senderName,
            String propertyName,
            String message,
            boolean isLandlordReply) {

        ContentValues values = new ContentValues();

        values.put("sender_id", senderID);
        values.put("receiver_id", receiverID);
        values.put("accommodation_id", accommodationID);
        values.put("sender_name", senderName);
        values.put("property_name", propertyName);
        values.put("message", message);
        values.put("is_read", 0);

        long inserted = getWritableDatabase().insert(
                "messages",
                null,
                values
        );

        if (inserted != -1) {

            String notifTitle = isLandlordReply
                    ? "Enquiry Response from " + senderName
                    : "New Enquiry from " + senderName;

            String notifBody = propertyName + ": " + message;

            addNotification(
                    receiverID,
                    notifTitle,
                    notifBody,
                    true
            );

            return true;
        }

        return false;
    }

    public Cursor getReceivedMessages(int receiverID) {

        return getReadableDatabase().query(
                "messages",
                null,
                "receiver_id=?",
                new String[]{String.valueOf(receiverID)},
                null, null, "id DESC"
        );
    }

    public Cursor getConversationMessages(
            int userId,
            int otherUserId,
            int accommodationId) {

        return getReadableDatabase().query(
                "messages",
                null,
                "accommodation_id=? AND " +
                        "((sender_id=? AND receiver_id=?) OR " +
                        "(sender_id=? AND receiver_id=?))",
                new String[]{
                        String.valueOf(accommodationId),
                        String.valueOf(userId),
                        String.valueOf(otherUserId),
                        String.valueOf(otherUserId),
                        String.valueOf(userId)
                },
                null,
                null,
                "id ASC"
        );
    }

    public void markConversationAsRead(
            int receiverId,
            int senderId,
            int accommodationId) {

        ContentValues values = new ContentValues();

        values.put("is_read", 1);

        getWritableDatabase().update(
                "messages",
                values,
                "receiver_id=? AND sender_id=? AND accommodation_id=?",
                new String[]{
                        String.valueOf(receiverId),
                        String.valueOf(senderId),
                        String.valueOf(accommodationId)
                }
        );
    }

    public int getUnreadMessageCount(int receiverID) {

        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM messages " +
                        "WHERE receiver_id=? AND is_read=0",
                new String[]{String.valueOf(receiverID)}
        );

        int count = 0;

        if (c.moveToFirst()) {
            count = c.getInt(0);
        }

        c.close();

        return count;
    }

    public void markMessagesAsRead(int receiverID) {

        ContentValues values = new ContentValues();

        values.put("is_read", 1);

        getWritableDatabase().update(
                "messages",
                values,
                "receiver_id=?",
                new String[]{String.valueOf(receiverID)}
        );
    }
}






