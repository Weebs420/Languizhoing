package com.example.banglatranslator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.banglatranslator.data.AppCheckProviderInstaller
import com.example.banglatranslator.ui.MainApp
import com.example.banglatranslator.ui.theme.BanglaTranslatorTheme
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.appCheck

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            FirebaseApp.initializeApp(this)
            AppCheckProviderInstaller.install(Firebase.appCheck)
        }
        enableEdgeToEdge()
        setContent {
            BanglaTranslatorTheme {
                MainApp()
            }
        }
    }
}
