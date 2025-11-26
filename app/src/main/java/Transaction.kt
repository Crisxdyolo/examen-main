data class Transaction(
    val id: Int = 0,
    val userId: Int,
    val amount: Double,
    val type: String, // "INCOME" o "EXPENSE"
    val category: String, // "Salario", "Agua", etc.
    val date: String, // Formato ISO "YYYY-MM-DD"
    val isRecurring: Boolean,
    val note: String
)
