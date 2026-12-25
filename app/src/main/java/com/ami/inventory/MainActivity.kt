package com.ami.inventory

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.ami.inventory.notifications.LowStockNotifier
import com.ami.inventory.ui.screens.LoginScreen
import com.ami.inventory.ui.screens.MainAppScaffold
import com.ami.inventory.ui.theme.AMIInventoryManagerTheme
import com.ami.inventory.ui.viewmodel.AuthState
import com.ami.inventory.ui.viewmodel.AuthViewModel
import com.ami.inventory.ui.viewmodel.InventoryViewModel

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val inventoryViewModel: InventoryViewModel by viewModels()

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        LowStockNotifier.ensureChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !LowStockNotifier.hasPermission(this)) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        handleResetIntent(intent)
        setContent {
            AMIInventoryManagerTheme {
                MainAppEntry(
                    authViewModel = authViewModel,
                    inventoryViewModel = inventoryViewModel
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleResetIntent(intent)
    }

    private fun handleResetIntent(intent: Intent?) {
        val data = intent?.data ?: return
        val mode = data.getQueryParameter("mode")
        val oobCode = data.getQueryParameter("oobCode")
        if (!oobCode.isNullOrBlank() && (mode == null || mode == "resetPassword")) {
            authViewModel.handlePasswordResetDeepLink(oobCode)
        }
    }
}

@Composable
fun MainAppEntry(
    authViewModel: AuthViewModel,
    inventoryViewModel: InventoryViewModel
) {
    val authState by authViewModel.authState.collectAsState()
    val rawMaterials by inventoryViewModel.rawMaterials.collectAsState()
    val finishedProducts by inventoryViewModel.finishedProducts.collectAsState()
    val context = LocalContext.current
    val notifiedLowStockIds = remember { mutableSetOf<String>() }

    LaunchedEffect(authState, rawMaterials, finishedProducts) {
        if (authState is AuthState.Authenticated && (rawMaterials.isNotEmpty() || finishedProducts.isNotEmpty())) {
            LowStockNotifier.notifyLowStockIfNeeded(
                context = context,
                rawMaterials = rawMaterials,
                finishedProducts = finishedProducts,
                alreadyNotifiedIds = notifiedLowStockIds
            )
        }
    }

    when (val state = authState) {
        is AuthState.Authenticated -> {
            MainAppScaffold(
                userProfile = state.profile,
                authViewModel = authViewModel,
                inventoryViewModel = inventoryViewModel
            )
        }
        is AuthState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        else -> {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {}
            )
        }
    }
}
