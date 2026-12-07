package com.example.ternakku.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.AppContainer
import com.example.ternakku.TernakApplication
import com.example.ternakku.ui.auth.AuthViewModel
import com.example.ternakku.ui.hewan.HewanDetailViewModel
import com.example.ternakku.ui.hewan.HewanFormViewModel
import com.example.ternakku.ui.hewan.HewanListViewModel

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication).container

object AppViewModelProvider {

    val AuthFactory = viewModelFactory {
        initializer { AuthViewModel(container().authRepository) }
    }

    val ListFactory = viewModelFactory {
        initializer { HewanListViewModel(container().hewanRepository, container().authRepository) }
    }

    val DetailFactory = viewModelFactory {
        initializer { HewanDetailViewModel(container().hewanRepository, createSavedStateHandle()) }
    }

    val FormFactory = viewModelFactory {
        initializer { HewanFormViewModel(container().hewanRepository, createSavedStateHandle()) }
    }
}