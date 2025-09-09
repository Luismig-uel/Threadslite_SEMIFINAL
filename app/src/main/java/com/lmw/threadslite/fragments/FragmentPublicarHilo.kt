package com.lmw.threadslite.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.gson.Gson
import com.lmw.threadslite.databinding.FragmentPublicarHiloBinding
import com.lmw.threadslite.models.Publicaciones
import com.lmw.threadslite.viewmodel.ThreadsViewModel
import java.util.UUID

class FragmentPublicarHilo : Fragment() {

    private var _binding: FragmentPublicarHiloBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ThreadsViewModel by activityViewModels()

    private var usuarioId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ✅ Recuperamos el usuarioId que se pasa desde el Login o donde crees el fragment
        usuarioId = arguments?.getInt(ARG_USUARIO_ID) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPublicarHiloBinding.inflate(inflater, container, false)
        binding.btnCrearHilo.setOnClickListener { publicarHilo() }
        return binding.root
    }

    private fun publicarHilo() {
        val titulo = binding.etTituloPublicacion.text.toString().trim()
        val contenido = binding.etContenidoPublicacion.text.toString().trim()
        val url = binding.etUrlImagen.text.toString().trim()

        if (titulo.isBlank() || contenido.isBlank()) {
            Toast.makeText(requireContext(), "El título y el contenido no pueden estar vacíos", Toast.LENGTH_SHORT).show()
            return
        }

        if (usuarioId <= 0) {
            Toast.makeText(requireContext(), "Error: usuarioId inválido", Toast.LENGTH_SHORT).show()
            return
        }

        // ✅ Generamos un ID único de publicación (aunque tu BD puede autogenerarlo)
        val publiId = UUID.randomUUID().hashCode()

        val hilo = Publicaciones(
            publiId = publiId,
            titulo = titulo,
            contenido = contenido,
            usuarioId = usuarioId, // ✅ Aquí va el usuarioId correcto
            url = if (url.isNotBlank()) url else null
        )
        Log.d("PublicacionDebug", Gson().toJson(hilo))
        viewModel.agregarHilo(hilo)
        Toast.makeText(requireContext(), "Hilo publicado", Toast.LENGTH_SHORT).show()
        parentFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_USUARIO_ID = "usuarioId"

        fun newInstance(usuarioId: Int): FragmentPublicarHilo {
            val fragment = FragmentPublicarHilo()
            fragment.arguments = Bundle().apply {
                putInt(ARG_USUARIO_ID, usuarioId) // ✅ se pasa como Int
            }
            return fragment
        }
    }
}