package com.michealia0091.miniprojek3.ui.screen

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.michealia0091.miniprojek3.model.Bunga
import com.michealia0091.miniprojek3.network.ApiStatus
import com.michealia0091.miniprojek3.network.BungaApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    var data = mutableStateOf(emptyList<Bunga>())
        private set

    var status = MutableStateFlow(ApiStatus.LOADING)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    fun retrieveData() {
        viewModelScope.launch(Dispatchers.IO) {
            status.value = ApiStatus.LOADING
            try {
                data.value = BungaApi.service.getBunga()
                status.value = ApiStatus.SUCCESS
            } catch (e: Exception) {
                Log.e("MainViewModel", "Failure", e)
                status.value = ApiStatus.FAILED
                errorMessage.value = "error: ${e.message}"
            }
        }
    }

    fun saveData(
        nama: String,
        deskripsi: String,
        harga: String,
        gambar: String,
        userEmail: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val bunga = Bunga(
                    nama = nama,
                    deskripsi = deskripsi,
                    harga = harga,
                    gambar = gambar,
                    userEmail = userEmail
                )

                BungaApi.service.postBunga(bunga)
                retrieveData()

            } catch (e: Exception) {
                Log.e("MainViewModel", "Failure", e)
                errorMessage.value = "error: ${e.message}"
            }
        }
    }

    fun updateData(
        id: String,
        nama: String,
        deskripsi: String,
        harga: String,
        gambar: String,
        userEmail: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val bunga = Bunga(
                    id = id,
                    nama = nama,
                    deskripsi = deskripsi,
                    harga = harga,
                    gambar = gambar,
                    userEmail = userEmail
                )

                BungaApi.service.updateBunga(id, bunga)
                retrieveData()

            } catch (e: Exception) {
                Log.e("MainViewModel", "Failure", e)
                errorMessage.value = "error: ${e.message}"
            }
        }
    }

    fun deleteData(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                BungaApi.service.deleteBunga(id)
                retrieveData()

            } catch (e: Exception) {
                Log.e("MainViewModel", "Failure", e)
                errorMessage.value = "error: ${e.message}"
            }
        }
    }

    fun clearMessage() {
        errorMessage.value = null
    }
}