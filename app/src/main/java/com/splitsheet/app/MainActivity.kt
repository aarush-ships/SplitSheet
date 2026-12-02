package com.splitsheet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import com.splitsheet.app.data.PrefsStore
import com.splitsheet.app.data.SplitSheetDatabase
import com.splitsheet.app.ui.SplitSheetApp
import com.splitsheet.app.ui.SplitSheetViewModel
import com.splitsheet.app.ui.theme.SplitSheetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = SplitSheetDatabase.getInstance(applicationContext)
        val prefs = PrefsStore(applicationContext)
        val vm = ViewModelProvider(this, SplitSheetViewModel.factory(db, prefs))[SplitSheetViewModel::class.java]

        setContent {
            val state by vm.uiState.collectAsState()
            SplitSheetTheme(themeMode = state.themeMode) {
                SplitSheetApp(viewModel = vm)
            }
        }
    }
}
