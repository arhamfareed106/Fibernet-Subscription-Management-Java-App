package com.mobileapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.mobileapp.model.User;
import com.mobileapp.model.Order;
import com.mobileapp.model.SubscriptionPlan;
import com.mobileapp.model.Commission;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "MobileApp.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_ORDERS = "orders";
    private static final String TABLE_PLANS = "plans";
    private static final String TABLE_COMMISSIONS = "commissions";

    // Users table columns
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_FULL_NAME = "full_name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PHONE = "phone_number";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_ROLE = "role";
    private static final String COLUMN_USER_IS_ACTIVE = "is_active";

    // Orders table columns
    private static final String COLUMN_ORDER_ID = "id";
    private static final String COLUMN_ORDER_USER_ID = "user_id";
    private static final String COLUMN_ORDER_CUSTOMER_NAME = "customer_name";
    private static final String COLUMN_ORDER_CUSTOMER_MOBILE = "customer_mobile";
    private static final String COLUMN_ORDER_CUSTOMER_ADDRESS = "customer_address";
    private static final String COLUMN_ORDER_SUBSCRIPTION_PLAN = "subscription_plan";
    private static final String COLUMN_ORDER_ADDITIONAL_NOTES = "additional_notes";
    private static final String COLUMN_ORDER_STATUS = "status";
    private static final String COLUMN_ORDER_DATE = "order_date";
    private static final String COLUMN_ORDER_ADMIN_NOTES = "admin_notes";
    private static final String COLUMN_ORDER_COMMISSION = "commission";

    // Plans table columns
    private static final String COLUMN_PLAN_ID = "id";
    private static final String COLUMN_PLAN_NAME = "plan_name";
    private static final String COLUMN_PLAN_PRICE = "price";
    private static final String COLUMN_PLAN_DESCRIPTION = "description";
    private static final String COLUMN_PLAN_COMMISSION_RATE = "commission_rate";

    // Commissions table columns
    private static final String COLUMN_COMMISSION_ID = "id";
    private static final String COLUMN_COMMISSION_ORDER_ID = "order_id";
    private static final String COLUMN_COMMISSION_ADMIN_ID = "admin_id";
    private static final String COLUMN_COMMISSION_USER_ID = "user_id";
    private static final String COLUMN_COMMISSION_AMOUNT = "amount";
    private static final String COLUMN_COMMISSION_DATE = "date";
    private static final String COLUMN_COMMISSION_DESCRIPTION = "description";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_FULL_NAME + " TEXT NOT NULL,"
                + COLUMN_USER_EMAIL + " TEXT UNIQUE NOT NULL,"
                + COLUMN_USER_PHONE + " TEXT NOT NULL,"
                + COLUMN_USER_PASSWORD + " TEXT NOT NULL,"
                + COLUMN_USER_ROLE + " TEXT NOT NULL,"
                + COLUMN_USER_IS_ACTIVE + " INTEGER DEFAULT 1"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create orders table
        String CREATE_ORDERS_TABLE = "CREATE TABLE " + TABLE_ORDERS + "("
                + COLUMN_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_ORDER_USER_ID + " INTEGER NOT NULL,"
                + COLUMN_ORDER_CUSTOMER_NAME + " TEXT NOT NULL,"
                + COLUMN_ORDER_CUSTOMER_MOBILE + " TEXT NOT NULL,"
                + COLUMN_ORDER_CUSTOMER_ADDRESS + " TEXT NOT NULL,"
                + COLUMN_ORDER_SUBSCRIPTION_PLAN + " TEXT NOT NULL,"
                + COLUMN_ORDER_ADDITIONAL_NOTES + " TEXT,"
                + COLUMN_ORDER_STATUS + " TEXT NOT NULL DEFAULT 'pending',"
                + COLUMN_ORDER_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + COLUMN_ORDER_ADMIN_NOTES + " TEXT,"
                + COLUMN_ORDER_COMMISSION + " REAL DEFAULT 0.0,"
                + "FOREIGN KEY(" + COLUMN_ORDER_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")"
                + ")";
        db.execSQL(CREATE_ORDERS_TABLE);

        // Create plans table
        String CREATE_PLANS_TABLE = "CREATE TABLE " + TABLE_PLANS + "("
                + COLUMN_PLAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_PLAN_NAME + " TEXT NOT NULL,"
                + COLUMN_PLAN_PRICE + " REAL NOT NULL,"
                + COLUMN_PLAN_DESCRIPTION + " TEXT,"
                + COLUMN_PLAN_COMMISSION_RATE + " REAL NOT NULL"
                + ")";
        db.execSQL(CREATE_PLANS_TABLE);

        // Create commissions table
        String CREATE_COMMISSIONS_TABLE = "CREATE TABLE " + TABLE_COMMISSIONS + "("
                + COLUMN_COMMISSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_COMMISSION_ORDER_ID + " INTEGER NOT NULL,"
                + COLUMN_COMMISSION_ADMIN_ID + " INTEGER NOT NULL,"
                + COLUMN_COMMISSION_USER_ID + " INTEGER NOT NULL,"
                + COLUMN_COMMISSION_AMOUNT + " REAL NOT NULL,"
                + COLUMN_COMMISSION_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + COLUMN_COMMISSION_DESCRIPTION + " TEXT,"
                + "FOREIGN KEY(" + COLUMN_COMMISSION_ORDER_ID + ") REFERENCES " + TABLE_ORDERS + "(" + COLUMN_ORDER_ID + "),"
                + "FOREIGN KEY(" + COLUMN_COMMISSION_ADMIN_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + "),"
                + "FOREIGN KEY(" + COLUMN_COMMISSION_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")"
                + ")";
        db.execSQL(CREATE_COMMISSIONS_TABLE);

        // Insert default subscription plans
        insertDefaultPlans(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if they exist
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMMISSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PLANS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        // Create tables again
        onCreate(db);
    }

    // Insert default subscription plans
    private void insertDefaultPlans(SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        
        // Fibernet Home 27 OMR
        values.put(COLUMN_PLAN_NAME, "Fibernet Home 27 OMR");
        values.put(COLUMN_PLAN_PRICE, 27.0);
        values.put(COLUMN_PLAN_DESCRIPTION, "Basic fiber internet plan");
        values.put(COLUMN_PLAN_COMMISSION_RATE, 2.0); // 2 OMR commission per order
        db.insert(TABLE_PLANS, null, values);

        // Fibernet Home 28 OMR
        values.put(COLUMN_PLAN_NAME, "Fibernet Home 28 OMR");
        values.put(COLUMN_PLAN_PRICE, 28.0);
        values.put(COLUMN_PLAN_DESCRIPTION, "Standard fiber internet plan");
        values.put(COLUMN_PLAN_COMMISSION_RATE, 2.5); // 2.5 OMR commission per order
        db.insert(TABLE_PLANS, null, values);

        // Fibernet Home 30 OMR
        values.put(COLUMN_PLAN_NAME, "Fibernet Home 30 OMR");
        values.put(COLUMN_PLAN_PRICE, 30.0);
        values.put(COLUMN_PLAN_DESCRIPTION, "Enhanced fiber internet plan");
        values.put(COLUMN_PLAN_COMMISSION_RATE, 3.0); // 3 OMR commission per order
        db.insert(TABLE_PLANS, null, values);

        // Fibernet Home 35 OMR
        values.put(COLUMN_PLAN_NAME, "Fibernet Home 35 OMR");
        values.put(COLUMN_PLAN_PRICE, 35.0);
        values.put(COLUMN_PLAN_DESCRIPTION, "Premium fiber internet plan");
        values.put(COLUMN_PLAN_COMMISSION_RATE, 3.5); // 3.5 OMR commission per order
        db.insert(TABLE_PLANS, null, values);

        // Fibernet Home 40 OMR
        values.put(COLUMN_PLAN_NAME, "Fibernet Home 40 OMR");
        values.put(COLUMN_PLAN_PRICE, 40.0);
        values.put(COLUMN_PLAN_DESCRIPTION, "High-speed fiber internet plan");
        values.put(COLUMN_PLAN_COMMISSION_RATE, 4.0); // 4 OMR commission per order
        db.insert(TABLE_PLANS, null, values);

        // Fibernet Home 45 OMR
        values.put(COLUMN_PLAN_NAME, "Fibernet Home 45 OMR");
        values.put(COLUMN_PLAN_PRICE, 45.0);
        values.put(COLUMN_PLAN_DESCRIPTION, "Ultra-fast fiber internet plan");
        values.put(COLUMN_PLAN_COMMISSION_RATE, 4.5); // 4.5 OMR commission per order
        db.insert(TABLE_PLANS, null, values);
    }

    // User operations
    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PHONE, user.getPhoneNumber());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_ROLE, user.getRole());
        values.put(COLUMN_USER_IS_ACTIVE, user.isActive() ? 1 : 0);

        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, 
                new String[]{COLUMN_USER_ID, COLUMN_USER_FULL_NAME, COLUMN_USER_EMAIL, 
                           COLUMN_USER_PHONE, COLUMN_USER_PASSWORD, COLUMN_USER_ROLE, COLUMN_USER_IS_ACTIVE}, 
                COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_FULL_NAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)));
            user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)));
            user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE)));
            user.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_IS_ACTIVE)) == 1);
            cursor.close();
        }
        db.close();
        return user;
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, 
                new String[]{COLUMN_USER_ID, COLUMN_USER_FULL_NAME, COLUMN_USER_EMAIL, 
                           COLUMN_USER_PHONE, COLUMN_USER_PASSWORD, COLUMN_USER_ROLE, COLUMN_USER_IS_ACTIVE}, 
                COLUMN_USER_EMAIL + "=?",
                new String[]{email}, null, null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
            user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_FULL_NAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)));
            user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)));
            user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE)));
            user.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_IS_ACTIVE)) == 1);
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PHONE, user.getPhoneNumber());
        values.put(COLUMN_USER_PASSWORD, user.getPassword());
        values.put(COLUMN_USER_ROLE, user.getRole());
        values.put(COLUMN_USER_IS_ACTIVE, user.isActive() ? 1 : 0);

        int result = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(user.getId())});
        db.close();
        return result > 0;
    }

    public boolean checkUserExists(String email) {
        User user = getUserByEmail(email);
        return user != null;
    }

    public boolean validateUser(String email, String password) {
        User user = getUserByEmail(email);
        return user != null && user.getPassword().equals(password);
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_USERS;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                User user = new User();
                user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)));
                user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_FULL_NAME)));
                user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)));
                user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)));
                user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)));
                user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_ROLE)));
                user.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_IS_ACTIVE)) == 1);
                users.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return users;
    }

    // Order operations
    public long addOrder(Order order) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_USER_ID, order.getUserId());
        values.put(COLUMN_ORDER_CUSTOMER_NAME, order.getCustomerName());
        values.put(COLUMN_ORDER_CUSTOMER_MOBILE, order.getCustomerMobile());
        values.put(COLUMN_ORDER_CUSTOMER_ADDRESS, order.getCustomerAddress());
        values.put(COLUMN_ORDER_SUBSCRIPTION_PLAN, order.getSubscriptionPlan());
        values.put(COLUMN_ORDER_ADDITIONAL_NOTES, order.getAdditionalNotes());
        values.put(COLUMN_ORDER_STATUS, order.getStatus());
        values.put(COLUMN_ORDER_DATE, order.getOrderDate().getTime());
        values.put(COLUMN_ORDER_ADMIN_NOTES, order.getAdminNotes());
        values.put(COLUMN_ORDER_COMMISSION, order.getCommission());

        long id = db.insert(TABLE_ORDERS, null, values);
        db.close();
        return id;
    }

    public boolean updateOrderStatus(int orderId, String status, String adminNotes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_STATUS, status);
        values.put(COLUMN_ORDER_ADMIN_NOTES, adminNotes);

        int result = db.update(TABLE_ORDERS, values, COLUMN_ORDER_ID + " = ?",
                new String[]{String.valueOf(orderId)});
        db.close();
        return result > 0;
    }

    public Order getOrderById(int orderId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ORDERS, 
                new String[]{COLUMN_ORDER_ID, COLUMN_ORDER_USER_ID, COLUMN_ORDER_CUSTOMER_NAME, 
                           COLUMN_ORDER_CUSTOMER_MOBILE, COLUMN_ORDER_CUSTOMER_ADDRESS, 
                           COLUMN_ORDER_SUBSCRIPTION_PLAN, COLUMN_ORDER_ADDITIONAL_NOTES, 
                           COLUMN_ORDER_STATUS, COLUMN_ORDER_DATE, COLUMN_ORDER_ADMIN_NOTES, 
                           COLUMN_ORDER_COMMISSION}, 
                COLUMN_ORDER_ID + "=?",
                new String[]{String.valueOf(orderId)}, null, null, null, null);

        Order order = null;
        if (cursor != null && cursor.moveToFirst()) {
            order = new Order();
            order.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ID)));
            order.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_USER_ID)));
            order.setCustomerName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_NAME)));
            order.setCustomerMobile(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_MOBILE)));
            order.setCustomerAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_ADDRESS)));
            order.setSubscriptionPlan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_SUBSCRIPTION_PLAN)));
            order.setAdditionalNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ADDITIONAL_NOTES)));
            order.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_STATUS)));
            order.setOrderDate(new java.util.Date(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ORDER_DATE))));
            order.setAdminNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ADMIN_NOTES)));
            order.setCommission(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ORDER_COMMISSION)));
            cursor.close();
        }
        db.close();
        return order;
    }

    public boolean updateOrderCommission(int orderId, double commission) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ORDER_COMMISSION, commission);

        int result = db.update(TABLE_ORDERS, values, COLUMN_ORDER_ID + " = ?",
                new String[]{String.valueOf(orderId)});
        db.close();
        return result > 0;
    }

    public boolean addCommissionForOrder(int orderId, int adminId, int userId, double amount, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COMMISSION_ORDER_ID, orderId);
        values.put(COLUMN_COMMISSION_ADMIN_ID, adminId);
        values.put(COLUMN_COMMISSION_USER_ID, userId);
        values.put(COLUMN_COMMISSION_AMOUNT, amount);
        values.put(COLUMN_COMMISSION_DESCRIPTION, description);

        long result = db.insert(TABLE_COMMISSIONS, null, values);
        db.close();
        return result != -1;
    }

    public List<Order> getOrdersByUserId(int userId) {
        List<Order> orders = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ORDERS + " WHERE " + 
                           COLUMN_ORDER_USER_ID + " = ? ORDER BY " + COLUMN_ORDER_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                Order order = new Order();
                order.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ID)));
                order.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_USER_ID)));
                order.setCustomerName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_NAME)));
                order.setCustomerMobile(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_MOBILE)));
                order.setCustomerAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_ADDRESS)));
                order.setSubscriptionPlan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_SUBSCRIPTION_PLAN)));
                order.setAdditionalNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ADDITIONAL_NOTES)));
                order.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_STATUS)));
                order.setOrderDate(new java.util.Date(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ORDER_DATE))));
                order.setAdminNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ADMIN_NOTES)));
                order.setCommission(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ORDER_COMMISSION)));
                orders.add(order);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return orders;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_ORDERS + " ORDER BY " + 
                           COLUMN_ORDER_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Order order = new Order();
                order.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ID)));
                order.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ORDER_USER_ID)));
                order.setCustomerName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_NAME)));
                order.setCustomerMobile(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_MOBILE)));
                order.setCustomerAddress(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_CUSTOMER_ADDRESS)));
                order.setSubscriptionPlan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_SUBSCRIPTION_PLAN)));
                order.setAdditionalNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ADDITIONAL_NOTES)));
                order.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_STATUS)));
                order.setOrderDate(new java.util.Date(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ORDER_DATE))));
                order.setAdminNotes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ORDER_ADMIN_NOTES)));
                order.setCommission(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_ORDER_COMMISSION)));
                orders.add(order);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return orders;
    }

    public int getOrdersCount() {
        String countQuery = "SELECT * FROM " + TABLE_ORDERS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    public int getOrdersCountByStatus(String status) {
        String countQuery = "SELECT * FROM " + TABLE_ORDERS + " WHERE " + COLUMN_ORDER_STATUS + " = ?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, new String[]{status});
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    // Plan operations
    public List<SubscriptionPlan> getAllPlans() {
        List<SubscriptionPlan> plans = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_PLANS;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                SubscriptionPlan plan = new SubscriptionPlan();
                plan.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PLAN_ID)));
                plan.setPlanName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PLAN_NAME)));
                plan.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PLAN_PRICE)));
                plan.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PLAN_DESCRIPTION)));
                plan.setCommissionRate(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PLAN_COMMISSION_RATE)));
                plans.add(plan);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return plans;
    }

    // Commission operations
    public long addCommission(Commission commission) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COMMISSION_ORDER_ID, commission.getOrderId());
        values.put(COLUMN_COMMISSION_ADMIN_ID, commission.getAdminId());
        values.put(COLUMN_COMMISSION_USER_ID, commission.getUserId());
        values.put(COLUMN_COMMISSION_AMOUNT, commission.getAmount());
        values.put(COLUMN_COMMISSION_DATE, commission.getDate().getTime());
        values.put(COLUMN_COMMISSION_DESCRIPTION, commission.getDescription());

        long id = db.insert(TABLE_COMMISSIONS, null, values);
        db.close();
        return id;
    }

    public double getTotalCommissionByAdmin(int adminId) {
        String selectQuery = "SELECT SUM(" + COLUMN_COMMISSION_AMOUNT + ") FROM " + 
                           TABLE_COMMISSIONS + " WHERE " + COLUMN_COMMISSION_ADMIN_ID + " = ?";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(adminId)});
        
        double total = 0.0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public int getUserOrdersCount(int userId) {
        String countQuery = "SELECT * FROM " + TABLE_ORDERS + " WHERE " + COLUMN_ORDER_USER_ID + " = ?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, new String[]{String.valueOf(userId)});
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }
}