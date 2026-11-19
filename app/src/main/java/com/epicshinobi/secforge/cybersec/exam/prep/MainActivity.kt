package com.epicshinobi.secforge.cybersec.exam.prep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.epicshinobi.secforge.cybersec.exam.prep.core.ui.theme.SecForgeTheme
import com.epicshinobi.secforge.cybersec.exam.prep.ui.SecForgeRootScreen
import com.epicshinobi.secforge.cybersec.exam.prep.ui.SecForgeViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: SecForgeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SecForgeTheme {
                SecForgeRootScreen(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppBackgrounded()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppForegrounded()
    }
}
