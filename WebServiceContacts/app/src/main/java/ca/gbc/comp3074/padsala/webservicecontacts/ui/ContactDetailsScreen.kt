package ca.gbc.comp3074.padsala.webservicecontacts.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.padsala.webservicecontacts.model.User
import ca.gbc.comp3074.padsala.webservicecontacts.network.RetrofitInstance
import java.io.IOException
import retrofit2.HttpException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailsScreen(userId: Int?, onBack: () -> Unit) {
    var user by remember(userId) { mutableStateOf<User?>(null) }
    var error by remember(userId) { mutableStateOf<String?>(null) }

    // Load the contact whose ID came from the list
    LaunchedEffect(userId) {
        if (userId == null) {
            error = "Invalid contact ID."
            return@LaunchedEffect
        }

        try {
            user = RetrofitInstance.api.getUser(userId)
        } catch (e: IOException) {
            error = "Unable to load this contact. Check your internet connection."
        } catch (e: HttpException) {
            error = "The server returned an error (${e.code()})."
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contact Details") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("← Back") }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center
        ) {
            val contact = user
            val message = error

            when {
                message != null -> Text(message, modifier = Modifier.padding(20.dp))
                contact != null -> ContactDetails(contact)
                else -> CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun ContactDetails(user: User) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(user.name, style = MaterialTheme.typography.headlineMedium)
        DetailRow("ID", user.id.toString())
        DetailRow("Username", user.username)
        DetailRow("Email", user.email)

        Text("Phone", fontWeight = FontWeight.Bold)
        Text(
            text = user.phone,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { dialPhoneNumber(context, user.phone) }
        )

        DetailRow("Website", user.website)
        HorizontalDivider()

        Text("Address", style = MaterialTheme.typography.titleLarge)
        DetailRow("Street", user.address.street)
        DetailRow("Suite", user.address.suite)
        DetailRow("City", user.address.city)
        DetailRow("Zip code", user.address.zipcode)
        DetailRow("Latitude", user.address.geo.lat)
        DetailRow("Longitude", user.address.geo.lng)
        HorizontalDivider()

        Text("Company", style = MaterialTheme.typography.titleLarge)
        DetailRow("Name", user.company.name)
        DetailRow("Catch phrase", user.company.catchPhrase)
        DetailRow("Business", user.company.bs)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, fontWeight = FontWeight.Bold)
        Text(value)
    }
}

private fun dialPhoneNumber(context: Context, phoneNumber: String) {
    val phoneUri = Uri.fromParts("tel", phoneNumber, null)
    val intent = Intent(Intent.ACTION_DIAL, phoneUri)

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No phone app is available.", Toast.LENGTH_SHORT).show()
    }
}