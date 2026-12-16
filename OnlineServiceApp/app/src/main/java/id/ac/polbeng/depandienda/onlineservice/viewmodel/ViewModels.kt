package id.ac.polbeng.depandienda.onlineservice.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class HomeViewModel : ViewModel() {
    private val _text = MutableLiveData<String>().apply { value = "Ini adalah halaman home Fragment" }
    val text: LiveData<String> = _text
}

class UserServiceViewModel : ViewModel() {
    private val _text = MutableLiveData<String>().apply { value = "Ini adalah halaman service Fragment" }
    val text: LiveData<String> = _text
}

class ProfileViewModel : ViewModel() {
    private val _text = MutableLiveData<String>().apply { value = "Ini adalah halaman profile Fragment" }
    val text: LiveData<String> = _text
}
