package com.miempresa.usocontrolesv1



import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // Lista para ranking
    private val promediosAlumnos = mutableListOf<Pair<String, Double>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Campo nombre del alumno
        val nombreAlumno = findViewById<EditText>(R.id.nombre_alumno)

        // Referencias teoría
        val teoria = listOf<EditText>(
            findViewById(R.id.nota_teoria1),
            findViewById(R.id.nota_teoria2),
            findViewById(R.id.nota_teoria3),
            findViewById(R.id.nota_teoria4)
        )

        // Referencias laboratorio
        val laboratorio = listOf<EditText>(
            findViewById(R.id.nota_lab1),
            findViewById(R.id.nota_lab2),
            findViewById(R.id.nota_lab3),
            findViewById(R.id.nota_lab4),
            findViewById(R.id.nota_lab5),
            findViewById(R.id.nota_lab6),
            findViewById(R.id.nota_lab7),
            findViewById(R.id.nota_lab8)
        )

        val notaSustitutorio = findViewById<EditText>(R.id.nota_sustitutorio)

        val btnCalcular = findViewById<Button>(R.id.btn_calcular)
        val btnLimpiar = findViewById<Button>(R.id.btn_limpiar)
        val btnRanking = findViewById<Button>(R.id.btn_ranking)
        val txtResultado = findViewById<TextView>(R.id.txt_resultado)

        // Acción Calcular
        btnCalcular.setOnClickListener {
            try {
                val nombre = nombreAlumno.text.toString().trim()
                if (nombre.isEmpty()) {
                    Toast.makeText(this, "Ingrese el nombre del alumno", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val notasTeoria = teoria.map { it.text.toString().toDoubleOrNull() ?: -1.0 }
                val notasLab = laboratorio.map { it.text.toString().toDoubleOrNull() ?: -1.0 }

                if (notasTeoria.any { it !in 0.0..20.0 } || notasLab.any { it !in 0.0..20.0 }) {
                    Toast.makeText(this, "Las notas deben estar entre 0 y 20", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Calcular promedio teoría (3 mejores)
                var promedioTeoria = notasTeoria.sortedDescending().take(3).average()

                // Promedio laboratorio
                var promedioLab = notasLab.average()

                // Promedio final
                var promedioFinal = (promedioTeoria * 0.30) + (promedioLab * 0.70)

                // Si desaprobó, considerar sustitutorio
                if (promedioFinal < 10.5) {
                    val notaSusti = notaSustitutorio.text.toString().toDoubleOrNull()
                    if (notaSusti != null && notaSusti in 0.0..20.0) {
                        val todasNotas = notasTeoria + notasLab
                        val minNota = todasNotas.minOrNull()

                        if (minNota != null) {
                            val nuevasNotas = todasNotas.toMutableList()
                            nuevasNotas[nuevasNotas.indexOf(minNota)] = notaSusti

                            promedioTeoria = nuevasNotas.take(4).sortedDescending().take(3).average()
                            promedioLab = nuevasNotas.drop(4).average()
                            promedioFinal = (promedioTeoria * 0.30) + (promedioLab * 0.70)
                        }
                    }
                }

                // Mensaje aprobado/desaprobado
                val mensaje = if (promedioFinal >= 10.5) {
                    getString(R.string.mensaje_aprobado)
                } else {
                    getString(R.string.mensaje_desaprobado)
                }

                val resultadoTexto = "$nombre → Promedio Final: %.2f - %s"
                    .format(promedioFinal, mensaje)

                txtResultado.text = resultadoTexto

                // Guardar en lista de ranking
                promediosAlumnos.add(nombre to promedioFinal)

            } catch (e: Exception) {
                Toast.makeText(this, "Ingrese todas las notas correctamente", Toast.LENGTH_SHORT).show()
            }
        }

        // Acción Limpiar
        btnLimpiar.setOnClickListener {
            nombreAlumno.text.clear()
            teoria.forEach { it.text.clear() }
            laboratorio.forEach { it.text.clear() }
            notaSustitutorio.text.clear()
            txtResultado.text = getString(R.string.resultado_final)
        }

        // Acción Ranking
        btnRanking.setOnClickListener {
            if (promediosAlumnos.size < 3) {
                Toast.makeText(this, "Debe calcular mínimo 3 alumnos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val ranking = promediosAlumnos.sortedByDescending { it.second }
            val rankingTexto = ranking.joinToString("\n") { "${it.first}: ${"%.2f".format(it.second)}" }

            txtResultado.text = "🏆 Ranking de Alumnos:\n$rankingTexto"
        }
    }
}
