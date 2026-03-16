package io.github.martinschneider.baiyue.platform

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.martinschneider.baiyue.data.model.HikeDescription
import io.github.martinschneider.baiyue.ui.screen.map.MapViewModel
import io.github.martinschneider.baiyue.ui.theme.*
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import org.koin.compose.koinInject

@Composable
fun MapScreenContent(
    viewModel: MapViewModel = koinInject(),
    onMarkerClick: (Long) -> Unit,
    onTrackClick: (HikeDescription) -> Unit = {},
) {
    val context = LocalContext.current
    var locationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> locationGranted = isGranted }
    val showBaiyue by viewModel.showBaiyue.collectAsState()
    val showXiaobaiyue by viewModel.showXiaobaiyue.collectAsState()
    val showTracks by viewModel.showTracks.collectAsState()
    val climbed by viewModel.climbedPeaks.collectAsState()
    val photos by viewModel.photoPeaks.collectAsState()
    val mountains = remember(showBaiyue, showXiaobaiyue) {
        viewModel.getVisibleMountains(showBaiyue, showXiaobaiyue)
    }
    val tracks = remember { viewModel.getTracksForMap() }

    OsmMapContent(
        viewModel = viewModel,
        mountains = mountains,
        climbed = climbed,
        photos = photos,
        onMarkerClick = onMarkerClick,
        showBaiyue = showBaiyue,
        showXiaobaiyue = showXiaobaiyue,
        tracks = tracks,
        showTracks = showTracks,
        onTrackClick = onTrackClick,
        showMyLocation = locationGranted,
        onRequestLocationPermission = {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        },
    )
}

@Composable
internal fun MapOverlay(
    viewModel: MapViewModel,
    showBaiyue: Boolean,
    showXiaobaiyue: Boolean,
    showTracks: Boolean,
    onLocationButtonClick: () -> Unit = {},
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = showBaiyue,
                onClick = { viewModel.toggleShowBaiyue() },
                label = { Text("百岳") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BaiyuePrimary,
                    selectedLabelColor = Color.White
                )
            )
            FilterChip(
                selected = showXiaobaiyue,
                onClick = { viewModel.toggleShowXiaobaiyue() },
                label = { Text("小百岳") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = XiaobaiyuePrimary,
                    selectedLabelColor = Color.White
                )
            )
            FilterChip(
                selected = showTracks,
                onClick = { viewModel.toggleShowTracks() },
                label = { Text("Tracks") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFFF7043),
                    selectedLabelColor = Color.White
                )
            )
        }
        SmallFloatingActionButton(
            onClick = onLocationButtonClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 8.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = "My location")
        }
    }
}
