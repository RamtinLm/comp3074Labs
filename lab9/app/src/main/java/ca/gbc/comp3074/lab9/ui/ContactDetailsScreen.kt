package ca.gbc.comp3074.lab9.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.lab9.model.User
import ca.gbc.comp3074.lab9.network.RetrofitInstance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsScreen(userId: Int?, onBack: () -> Unit) {
    var user by remember { mutableStateOf<User?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    // keyed on userId so it refetches if a different id comes in
    LaunchedEffect(userId) {
        if (userId == null) {
            errorMessage = "Invalid user ID."
            loading = false
            return@LaunchedEffect
        }

        try {
            user = RetrofitInstance.api.getUser(userId)
        } catch (e: Exception) {
            errorMessage = e.message ?: "Unable to load contact."
        } finally {
            // finally so the spinner stops whether it worked or not
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contact Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {
                Text(
                    text = "Error: $errorMessage",
                    modifier = Modifier.padding(paddingValues).padding(24.dp)
                )
            }

            // let instead of !! since user is a delegated var and won't smart cast
            else -> user?.let {
                ContactDetails(user = it, modifier = Modifier.padding(paddingValues))
            }
        }
    }
}

@Composable
fun ContactDetails(user: User, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // scroll because the full record doesn't fit on smaller screens
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = user.name, style = MaterialTheme.typography.headlineMedium)

        DetailRow("ID", user.id.toString())
        DetailRow("Username", user.username)
        DetailRow("Email", user.email)

        Text(text = "Phone", fontWeight = FontWeight.Bold)
        Text(
            text = user.phone,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { dialPhoneNumber(context, user.phone) }
        )

        DetailRow("Website", user.website)

        HorizontalDivider()

        Text("Address", style = MaterialTheme.typography.titleMedium)
        DetailRow("Street", user.address.street)
        DetailRow("Suite", user.address.suite)
        DetailRow("City", user.address.city)
        DetailRow("Zip code", user.address.zipcode)
        DetailRow("Latitude", user.address.geo.lat)
        DetailRow("Longitude", user.address.geo.lng)

        HorizontalDivider()

        Text("Company", style = MaterialTheme.typography.titleMedium)
        DetailRow("Name", user.company.name)
        DetailRow("Catch phrase", user.company.catchPhrase)
        DetailRow("Business", user.company.bs)
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Text(text = value)
    }
}

fun dialPhoneNumber(context: Context, phoneNumber: String) {
    // DIAL just opens the dialer with the number filled in, user still presses call, so no CALL_PHONE permission
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phoneNumber"))

    // this only finds the dialer on Android 11+ because of the <queries> block in the manifest
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}
