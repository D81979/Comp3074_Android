package ca.gbc.comp3074.padsala.webservicecontacts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.padsala.webservicecontacts.model.User
import ca.gbc.comp3074.padsala.webservicecontacts.network.RetrofitInstance
import java.io.IOException
import retrofit2.HttpException

// The three possible results shown on the screen
sealed interface UsersUiState {
    data object Loading : UsersUiState
    data class Success(val users: List<User>) : UsersUiState
    data class Error(val message: String) : UsersUiState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(onContactClick: (Int) -> Unit) {
    var uiState by remember {
        mutableStateOf<UsersUiState>(UsersUiState.Loading)
    }

    // Load contacts when this screen opens
    LaunchedEffect(Unit) {
        uiState = try {
            UsersUiState.Success(RetrofitInstance.api.getUsers())
        } catch (e: IOException) {
            UsersUiState.Error("Unable to load contacts. Check your internet connection.")
        } catch (e: HttpException) {
            UsersUiState.Error("The server returned an error (${e.code()}).")
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Contacts") }) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                UsersUiState.Loading -> CircularProgressIndicator()

                is UsersUiState.Error -> Text(
                    text = state.message,
                    modifier = Modifier.padding(24.dp)
                )

                is UsersUiState.Success -> LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items = state.users, key = { it.id }) { user ->
                        ContactRow(user = user, onClick = { onContactClick(user.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun ContactRow(user: User, onClick: () -> Unit) {
    ListItem(
        headlineContent = {
            Text("☘ ${user.name}", fontWeight = FontWeight.SemiBold)
        },
        supportingContent = { Text(user.email) },
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    )
    HorizontalDivider()
}