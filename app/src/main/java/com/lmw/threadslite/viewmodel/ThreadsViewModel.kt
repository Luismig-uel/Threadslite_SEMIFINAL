package com.lmw.threadslite.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lmw.threadslite.models.Publicaciones
import com.lmw.threadslite.services.ConexionServiceData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class  ThreadsViewModel : ViewModel() {

    private val _datalistPublicaciones = MutableLiveData<MutableList<Publicaciones>>(mutableListOf())
    val datalistPublicaciones: LiveData<MutableList<Publicaciones>> = _datalistPublicaciones

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val apiService = ConexionServiceData.create()

    fun listarPublicaciones() {
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    apiService.getPublicaciones()
                }
                if (response.isSuccessful) {
                    val lista = response.body()?.toMutableList() ?: mutableListOf()
                    _datalistPublicaciones.postValue(lista)
                } else {
                    _errorMessage.postValue("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Error de red: ${e.message}")
            }
        }
    }

    fun agregarHilo(mPublicacion: Publicaciones) {
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    apiService.insertarPublicacion(mPublicacion)
                }
                if (response.isSuccessful) {
                    listarPublicaciones()
                } else {
                    _errorMessage.postValue("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Error de red: ${e.message}")
            }
        }
    }

    fun editPublicacion(hiloEditado: Publicaciones) {
        hiloEditado.publiId?.let { id ->
            viewModelScope.launch {
                try {
                    val response = withContext(Dispatchers.IO) {
                        apiService.actualizarPublicacion(id, hiloEditado)
                    }
                    if (response.isSuccessful) {
                        listarPublicaciones()
                    } else {
                        _errorMessage.postValue("Error: ${response.message()}")
                    }
                } catch (e: Exception) {
                    _errorMessage.postValue("Error de red: ${e.message}")
                }
            }
        } ?: run {
            _errorMessage.postValue("Error: ID de publicación inválido para editar")
        }
    }

    fun deleteHilo(id: Int) {
        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    apiService.eliminarPublicacion(id)
                }
                if (response.isSuccessful) {
                    listarPublicaciones()
                } else {
                    _errorMessage.postValue("Error: ${response.message()}")
                }
            } catch (e: Exception) {
                _errorMessage.postValue("Error de red: ${e.message}")
            }
        }
    }
}