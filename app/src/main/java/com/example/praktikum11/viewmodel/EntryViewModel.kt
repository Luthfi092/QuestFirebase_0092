package com.example.praktikum11.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.praktikum11.modeldata.DetailSiswa
import com.example.praktikum11.modeldata.UIStateSiswa
import com.example.praktikum11.modeldata.toDataSiswa
import com.example.praktikum11.repositori.RepositorySiswa
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

class EntryViewModel(private val repositorySiswa: RepositorySiswa) : ViewModel() {
    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    var sedangMenyimpan by mutableStateOf(false)
        private set

    /* Fungsi untuk memvalidasi input */
    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa =
            UIStateSiswa(detailSiswa = detailSiswa, isEntryValid = validasiInput(detailSiswa))
    }

    /* Fungsi untuk menyimpan data yang di-entry */
    /* Mengembalikan null kalau berhasil, atau pesan error kalau gagal */
    suspend fun addSiswa(): String? {
        if (!validasiInput()) return "Data belum lengkap"
        sedangMenyimpan = true
        return try {
            withTimeout(15_000) {
                repositorySiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
            }
            null
        } catch (e: TimeoutCancellationException) {
            Log.e("EntryViewModel", "Simpan ke Firestore timeout", e)
            "Firebase tidak merespons. Cek internet dan pastikan Firestore Database sudah dibuat."
        } catch (e: Exception) {
            Log.e("EntryViewModel", "Gagal simpan ke Firestore", e)
            "Gagal menyimpan: ${e.message}"
        } finally {
            sedangMenyimpan = false
        }
    }
}
