package com.lmw.threadslite

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.lmw.threadslite.databinding.PrincipalBinding
import com.lmw.threadslite.fragments.FragmentListaHilos
import com.lmw.threadslite.fragments.FragmentPublicarHilo
import com.lmw.threadslite.viewmodel.ThreadsViewModel

class Principal : AppCompatActivity() {

    private lateinit var binding: PrincipalBinding
    private val viewModel: ThreadsViewModel by viewModels()

    private var nombreUsuario: String = "Anónimo"
    private var usuarioId: Int = 0 // ✅ Ahora sí está definido

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = PrincipalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        inicializar()
        configurarEventos()
        cerrarSesion()
    }

    private fun inicializar() {
        usuarioId = intent.getIntExtra("usuario_id", 0)
        nombreUsuario = intent.getStringExtra("usuario") ?: "Anónimo"
        binding.tvUsuario.text = "Bienvenido $nombreUsuario"
        Log.d("PrincipalDebug", "ID recibido en Principal: $usuarioId")

        mostrarFragmentoListaHilos()
        viewModel.listarPublicaciones()
    }

    private fun configurarEventos() {
        binding.anadirHilo.setOnClickListener {
            val fragmentoPublicar = FragmentPublicarHilo.newInstance(usuarioId)
            mostrarFragmento(fragmentoPublicar)
        }
    }


    private fun cerrarSesion() {
        binding.btnCerrarsesion.setOnClickListener {
            mostrarDialogoConfirmacionCierreSesion()
        }
    }

    private fun mostrarDialogoConfirmacionCierreSesion() {
        AlertDialog.Builder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí") { _, _ -> cerrarSesionFinal() }
            .setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun cerrarSesionFinal() {
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, Login::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun mostrarFragmento(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerView, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun mostrarFragmentoListaHilos() {
        val fragmentoLista = FragmentListaHilos()
        mostrarFragmento(fragmentoLista)
    }
}