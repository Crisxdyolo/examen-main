package com.example.examen_denzel_tiffer

import android.content.Intent
import android.database.Cursor
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotalBalance: TextView

    // Este ID vendría del LoginActivity a través del Intent
    private var userId: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Inicializar Base de Datos y Vistas
        dbHelper = DatabaseHelper(this)
        recyclerView = findViewById(R.id.recyclerViewMonths)
        tvTotalBalance = findViewById(R.id.tvTotalBalance)
        val fabAdd: FloatingActionButton = findViewById(R.id.fabAdd)

        // 2. Configurar RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 3. Acción del Botón Flotante (+)
        fabAdd.setOnClickListener {
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("USER_ID", userId)
            startActivity(intent)
        }

        // 4. Cargar datos iniciales
        loadDashboardData()
    }

    override fun onResume() {
        super.onResume()
        // Recargar datos al volver de agregar una transacción
        loadDashboardData()
    }

    private fun loadDashboardData() {
        val cursor: Cursor = dbHelper.getMonthlySummary(userId)

        // Calcular Saldo Total Global (Suma de todos los meses)
        var globalBalance = 0.0
        if (cursor.moveToFirst()) {
            do {
                // La columna 3 es 'balance' en nuestra query
                globalBalance += cursor.getDouble(3)
            } while (cursor.moveToNext())
        }

        // Mostrar Saldo Global
        val format = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
        tvTotalBalance.text = format.format(globalBalance)

        // Reiniciar cursor y pasar al Adapter (Necesitas crear la clase MonthAdapter)
        // cursor.moveToFirst()
        // recyclerView.adapter = MonthAdapter(cursor)
    }
}
}