import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "FinanzasPersonales.db"
        private const val DATABASE_VERSION = 1

        // Tablas
        const val TABLE_USERS = "users"
        const val TABLE_TRANSACTIONS = "transactions"

        // Columnas Transacciones
        const val COL_ID = "id"
        const val COL_USER_ID = "user_id"
        const val COL_AMOUNT = "amount"
        const val COL_TYPE = "type" // 'INCOME', 'EXPENSE'
        const val COL_CATEGORY = "category"
        const val COL_DATE = "date"
        const val COL_RECURRING = "is_recurring"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsers = "CREATE TABLE $TABLE_USERS (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, password TEXT)"

        val createTrans = """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_ID INTEGER,
                $COL_AMOUNT REAL,
                $COL_TYPE TEXT,
                $COL_CATEGORY TEXT,
                $COL_DATE TEXT,
                $COL_RECURRING INTEGER
            )
        """
        db.execSQL(createUsers)
        db.execSQL(createTrans)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // --- Función Principal: Agregar Operación ---
    fun addTransaction(t: Transaction): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COL_USER_ID, t.userId)
            put(COL_AMOUNT, t.amount)
            put(COL_TYPE, t.type)
            put(COL_CATEGORY, t.category)
            put(COL_DATE, t.date)
            put(COL_RECURRING, if (t.isRecurring) 1 else 0)
        }
        return db.insert(TABLE_TRANSACTIONS, null, values)
    }

    // --- Función Crítica: Obtener Resumen Mensual (Maestro) ---
    // Retorna una lista con: Año-Mes, Total Ingresos, Total Egresos, Saldo
    fun getMonthlySummary(userId: Int): Cursor {
        val db = this.readableDatabase
        // Usamos strftime para agrupar por Año-Mes
        val query = """
            SELECT 
                strftime('%Y-%m', $COL_DATE) as period,
                SUM(CASE WHEN $COL_TYPE = 'INCOME' THEN $COL_AMOUNT ELSE 0 END) as total_income,
                SUM(CASE WHEN $COL_TYPE = 'EXPENSE' THEN $COL_AMOUNT ELSE 0 END) as total_expense,
                (SUM(CASE WHEN $COL_TYPE = 'INCOME' THEN $COL_AMOUNT ELSE 0 END) - 
                 SUM(CASE WHEN $COL_TYPE = 'EXPENSE' THEN $COL_AMOUNT ELSE 0 END)) as balance
            FROM $TABLE_TRANSACTIONS
            WHERE $COL_USER_ID = ?
            GROUP BY period
            ORDER BY period DESC
        """
        return db.rawQuery(query, arrayOf(userId.toString()))
    }

    // --- Obtener Detalles de un Mes específico ---
    fun getTransactionsByMonth(userId: Int, yearMonth: String): List<Transaction> {
        // yearMonth formato: "2025-01"
        val list = ArrayList<Transaction>()
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_TRANSACTIONS WHERE $COL_USER_ID = ? AND strftime('%Y-%m', $COL_DATE) = ? ORDER BY $COL_DATE DESC"

        val cursor = db.rawQuery(query, arrayOf(userId.toString(), yearMonth))
        if (cursor.moveToFirst()) {
            do {
                // Mapear cursor a objeto Transaction
                // ... (código de mapeo estándar)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}
