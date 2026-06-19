package com.michealia0091.miniprojek3.ui.screen

import android.content.Context
import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.michealia0091.miniprojek3.BuildConfig
import com.michealia0091.miniprojek3.R
import com.michealia0091.miniprojek3.model.Bunga
import com.michealia0091.miniprojek3.model.User
import com.michealia0091.miniprojek3.network.ApiStatus
import com.michealia0091.miniprojek3.network.UserDataStore
import com.michealia0091.miniprojek3.ui.theme.MiniProjek3Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val dataStore = UserDataStore(context)
    val user by dataStore.userFlow.collectAsState(User())
    val viewModel: MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

    var showDialog by remember { mutableStateOf(false) }
    var showBungaDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var selectedBunga by remember { mutableStateOf<Bunga?>(null) }
    var isEditMode by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = {
                        if (user.email.isEmpty()) {
                            CoroutineScope(Dispatchers.IO).launch {
                                signIn(context, dataStore)
                            }
                        } else {
                            showDialog = true
                        }
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_account_circle_24),
                            contentDescription = stringResource(R.string.profil),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (user.email.isEmpty()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        signIn(context, dataStore)
                    }
                } else {
                    selectedBunga = null
                    isEditMode = false
                    showBungaDialog = true
                }
            }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(id = R.string.tambah_bunga)
                )
            }
        }
    ) { innerPadding ->

        ScreenContent(
            viewModel = viewModel,
            userEmail = user.email,
            modifier = Modifier.padding(innerPadding),
            onDeleteClick = {
                selectedBunga = it
                showDeleteDialog = true
            },
            onEditClick = {
                selectedBunga = it
                isEditMode = true
                showBungaDialog = true
            }
        )

        if (showDialog) {
            ProfilDialog(
                user = user,
                onDismissRequest = { showDialog = false },
                onConfirmation = {
                    CoroutineScope(Dispatchers.IO).launch {
                        signOut(context, dataStore)
                    }
                    showDialog = false
                }
            )
        }

        if (showBungaDialog) {
            BungaDialog(
                bunga = selectedBunga,
                onDismissRequest = { showBungaDialog = false },
                onConfirmation = { nama, deskripsi, harga, gambar ->
                    if (isEditMode && selectedBunga != null) {
                        viewModel.updateData(
                            id = selectedBunga!!.id,
                            nama = nama,
                            deskripsi = deskripsi,
                            harga = harga,
                            gambar = gambar,
                            userEmail = user.email
                        )
                    } else {
                        viewModel.saveData(
                            nama = nama,
                            deskripsi = deskripsi,
                            harga = harga,
                            gambar = gambar,
                            userEmail = user.email
                        )
                    }
                    showBungaDialog = false
                }
            )
        }

        if (showDeleteDialog && selectedBunga != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Hapus Data") },
                text = { Text("Yakin ingin menghapus ${selectedBunga!!.nama}?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteData(selectedBunga!!.id)
                        showDeleteDialog = false
                    }) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@Composable
fun ScreenContent(
    viewModel: MainViewModel,
    userEmail: String,
    modifier: Modifier = Modifier,
    onDeleteClick: (Bunga) -> Unit,
    onEditClick: (Bunga) -> Unit
) {
    val data by viewModel.data
    val status by viewModel.status.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.retrieveData()
    }

    when (status) {
        ApiStatus.LOADING -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        ApiStatus.SUCCESS -> {
            LazyVerticalGrid(
                modifier = modifier
                    .fillMaxSize()
                    .padding(4.dp),
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(data) { bunga ->
                    ListItem(
                        bunga = bunga,
                        userEmail = userEmail,
                        onDeleteClick = onDeleteClick,
                        onEditClick = onEditClick
                    )
                }
            }
        }

        ApiStatus.FAILED -> {
            Column(
                modifier = modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = stringResource(id = R.string.error))
                Button(
                    onClick = { viewModel.retrieveData() },
                    modifier = Modifier.padding(top = 16.dp),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp)
                ) {
                    Text(text = stringResource(id = R.string.try_again))
                }
            }
        }
    }
}

@Composable
fun ListItem(
    bunga: Bunga,
    userEmail: String,
    onDeleteClick: (Bunga) -> Unit,
    onEditClick: (Bunga) -> Unit
) {
    val isMine = userEmail.isNotEmpty() && bunga.userEmail == userEmail

    Box(
        modifier = Modifier
            .padding(4.dp)
            .border(1.dp, Color.Gray),
        contentAlignment = Alignment.BottomCenter
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(bunga.gambar)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(R.string.gambar, bunga.nama),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(id = R.drawable.loading),
            error = painterResource(id = R.drawable.baseline_broken_image_24),
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(4.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(4.dp)
        ) {
            Text(
                text = bunga.nama,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Rp ${bunga.harga}",
                fontSize = 13.sp,
                color = Color.White
            )

            Text(
                text = bunga.deskripsi,
                fontSize = 12.sp,
                maxLines = 2,
                color = Color.White
            )

            if (isMine) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = { onEditClick(bunga) }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color.White
                        )
                    }

                    IconButton(onClick = { onDeleteClick(bunga) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

private suspend fun signIn(context: Context, dataStore: UserDataStore) {
    val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(BuildConfig.API_KEY)
        .build()

    val request: GetCredentialRequest = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    try {
        val credentialManager = CredentialManager.create(context)
        val result = credentialManager.getCredential(context, request)
        handleSignIn(result, dataStore)
    } catch (e: androidx.credentials.exceptions.GetCredentialException) {
        Log.e("SIGN-IN", "Error: ${e.errorMessage}", e)
    }
}

private suspend fun handleSignIn(
    result: androidx.credentials.GetCredentialResponse,
    dataStore: UserDataStore
) {
    val credential = result.credential

    if (
        credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        try {
            val googleId = GoogleIdTokenCredential.createFrom(credential.data)
            dataStore.saveData(
                User(
                    name = googleId.displayName ?: "",
                    email = googleId.id,
                    photoUrl = googleId.profilePictureUri.toString()
                )
            )
        } catch (e: GoogleIdTokenParsingException) {
            Log.e("SIGN-IN", "Error: ${e.message}", e)
        }
    } else {
        Log.e("SIGN-IN", "Error: unrecognized custom credential type")
    }
}

private suspend fun signOut(context: Context, dataStore: UserDataStore) {
    try {
        val credentialManager = CredentialManager.create(context)
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
        dataStore.saveData(User())
    } catch (e: ClearCredentialException) {
        Log.e("SIGN-IN", "Error: ${e.errorMessage}", e)
    }
}

@Preview(showBackground = true)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
fun MainScreenPreview() {
    MiniProjek3Theme {
        MainScreen()
    }
}