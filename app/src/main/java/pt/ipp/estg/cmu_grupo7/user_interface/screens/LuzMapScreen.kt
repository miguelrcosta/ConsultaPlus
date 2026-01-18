package pt.ipp.estg.cmu_grupo7.user_interface.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.maps.android.compose.*
import pt.ipp.estg.cmu_grupo7.domain.LuzUnidade
import pt.ipp.estg.cmu_grupo7.user_interface.components.AppScaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuzMapScreen(
    aoVoltar: () -> Unit
) {
    val context = LocalContext.current
    val firestore = remember { FirebaseFirestore.getInstance() }

    var unidades by remember { mutableStateOf<List<LuzUnidade>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    val fallback = remember {
        listOf(
            LuzUnidade("Hospital da Luz Lisboa", "Lisboa", 38.75616, -9.19244, "Hospital"),
            LuzUnidade("Hospital da Luz Arrábida", "Vila Nova de Gaia", 41.141413, -8.636902, "Hospital"),
            LuzUnidade("Hospital da Luz Póvoa de Varzim", "Póvoa de Varzim", 41.39439, -8.76400, "Hospital"),
            LuzUnidade("Hospital da Luz Coimbra", "Coimbra", 40.2247616, -8.423695, "Hospital"),
            LuzUnidade("Hospital da Luz Aveiro", "Aveiro", 40.637570, -8.636250, "Hospital"),
            LuzUnidade("Hospital da Luz Vila Real", "Vila Real", 41.295880, -7.746419, "Hospital")
        )
    }

    DisposableEffect(Unit) {
        val reg = firestore.collection("luz_unidades")
            .addSnapshotListener { snap, err ->
                isLoading = false
                if (err != null || snap == null) return@addSnapshotListener
                unidades = snap.toObjects(LuzUnidade::class.java).filter { it.nome.isNotBlank() }
            }
        onDispose { reg.remove() }
    }

    val pontos = if (unidades.isNotEmpty()) unidades else fallback
    var selected by remember { mutableStateOf<LuzUnidade?>(null) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        hasLocationPermission =
            (res[Manifest.permission.ACCESS_FINE_LOCATION] == true) ||
                    (res[Manifest.permission.ACCESS_COARSE_LOCATION] == true)
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    var myPos by remember { mutableStateOf<LatLng?>(null) }

    LaunchedEffect(hasLocationPermission) {
        if (!hasLocationPermission) return@LaunchedEffect
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) myPos = LatLng(loc.latitude, loc.longitude)
        }
    }

    val defaultPortugal = LatLng(39.5, -8.0)
    val cameraPositionState = rememberCameraPositionState {
        position = com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(defaultPortugal, 6f)
    }

    AppScaffold(
        title = "Mapa — Hospitais da Luz",
        onNavigateBack = aoVoltar
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
                uiSettings = MapUiSettings(
                    myLocationButtonEnabled = hasLocationPermission,
                    zoomControlsEnabled = true
                )
            ) {
                pontos.forEach { u ->
                    val pos = LatLng(u.lat, u.lng)
                    Marker(
                        state = MarkerState(pos),
                        title = u.nome,
                        snippet = u.morada,
                        onClick = { selected = u; false }
                    )
                }
            }

            Surface(tonalElevation = 2.dp) {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Unidades", style = MaterialTheme.typography.titleMedium)
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 6.dp)
                    ) {
                        items(pontos) { u ->
                            Card(
                                shape = MaterialTheme.shapes.large,
                                onClick = { selected = u }
                            ) {
                                ListItem(
                                    leadingContent = {
                                        Surface(
                                            shape = MaterialTheme.shapes.large,
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Box(Modifier.padding(8.dp)) { Icon(Icons.Filled.Place, null) }
                                        }
                                    },
                                    headlineContent = { Text(u.nome) },
                                    supportingContent = { Text(u.morada) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selected?.let { u ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text(u.nome) },
            text = { Text(u.morada) },
            confirmButton = {
                TextButton(onClick = {
                    val uri = Uri.parse("google.navigation:q=${u.lat},${u.lng}")
                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                        setPackage("com.google.android.apps.maps")
                    }

                    if (intent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(intent)
                    } else {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("geo:${u.lat},${u.lng}?q=${u.lat},${u.lng}(${Uri.encode(u.nome)})")
                            )
                        )
                    }
                    selected = null
                }) {
                    Icon(Icons.Filled.Directions, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Direções")
                }
            },
            dismissButton = {
                TextButton(onClick = { selected = null }) { Text("Fechar") }
            }
        )
    }
}
