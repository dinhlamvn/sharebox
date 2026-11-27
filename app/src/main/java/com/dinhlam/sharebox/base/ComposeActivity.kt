package com.dinhlam.sharebox.base

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import com.dinhlam.sharebox.components.ShareBoxTheme
import com.dinhlam.sharebox.di.DefaultFragmentFactoryEntryPoint
import dagger.hilt.android.EntryPointAccessors

abstract class ComposeActivity : AppCompatActivity() {

    @Composable
    abstract fun ContentView()

    override fun onCreate(savedInstanceState: Bundle?) {
        val entryPoint = EntryPointAccessors.fromActivity(
            this,
            DefaultFragmentFactoryEntryPoint::class.java
        )
        supportFragmentManager.fragmentFactory = entryPoint.getFragmentFactory()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ShareBoxTheme {
                ContentView()
            }
        }
    }
}
