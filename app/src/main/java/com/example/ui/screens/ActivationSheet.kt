package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.CALCULATION_METHODS
import com.example.domain.CityPreset
import com.example.domain.POPULAR_ARAB_CITIES
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.SuccessEmerald
import com.example.ui.viewmodel.SyncUiState
import com.google.android.gms.location.LocationServices
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MonthlyActivationSheet(
    initialCityQuery: String,
    initialCountryQuery: String,
    initialCityArabic: String,
    initialMethod: Int,
    isOnline: Boolean,
    syncState: SyncUiState,
    onDismiss: () -> Unit,
    onSyncByCity: (cityQuery: String, countryQuery: String, cityArabic: String, method: Int) -> Unit,
    onSyncByCoordinates: (lat: Double, lon: Double, cityArabic: String, method: Int) -> Unit,
    onClearSyncState: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCity by remember {
        mutableStateOf(
            POPULAR_ARAB_CITIES.firstOrNull { it.city.equals(initialCityQuery, ignoreCase = true) }
                ?: CityPreset(initialCityQuery, initialCountryQuery, initialCityArabic, initialMethod)
        )
    }
    var selectedMethod by remember { mutableIntStateOf(initialMethod) }
    var showCustomInputs by remember { mutableStateOf(false) }
    var customCity by remember { mutableStateOf(initialCityQuery) }
    var customCountry by remember { mutableStateOf(initialCountryQuery) }
    var locationHint by remember { mutableStateOf<String?>(null) }

    val filteredCities = remember(searchQuery) {
        if (searchQuery.isBlank()) POPULAR_ARAB_CITIES.take(12)
        else POPULAR_ARAB_CITIES.filter {
            it.arabicLabel.contains(searchQuery, ignoreCase = true) ||
                it.city.contains(searchQuery, ignoreCase = true) ||
                it.country.contains(searchQuery, ignoreCase = true)
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchCoarseLocationAndSync() {
        locationHint = "جاري تحديد موقعك..."
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    val label = try {
                        @Suppress("DEPRECATION")
                        val addresses = Geocoder(context, Locale("ar")).getFromLocation(loc.latitude, loc.longitude, 1)
                        addresses?.firstOrNull()?.locality
                            ?: addresses?.firstOrNull()?.adminArea
                            ?: "موقعي الحالي"
                    } catch (_: Exception) {
                        "موقعي الحالي"
                    }
                    locationHint = "تم التقاط الموقع: $label"
                    onSyncByCoordinates(loc.latitude, loc.longitude, label, selectedMethod)
                } else {
                    locationHint = "تعذّر الحصول على الموقع حالياً، يمكنك اختيار مدينتك من القائمة."
                }
            }
            .addOnFailureListener {
                locationHint = "تعذّر قراءة الموقع. يرجى اختيار مدينتك يدوياً."
            }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fetchCoarseLocationAndSync()
        } else {
            locationHint = "يمكنك اختيار مدينتك مباشرة من القائمة دون الحاجة لإذن الموقع."
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            onClearSyncState()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header artwork
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_monthly_sync)
            } else null
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
            ) {
                AsyncImage(
                    model = R.drawable.img_monthly_sync,
                    contentDescription = "تفعيل مواقيت الشهر",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "تفعيل مواقيت الشهر",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "يتصل ميقات بالإنترنت مرة واحدة فقط كل شهر لتحميل جدول الصلوات الكامل وحفظه على جهازك للعمل دون إنترنت.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Network state pill
            Surface(
                color = if (isOnline) SuccessEmerald.copy(alpha = 0.12f) else ErrorCrimson.copy(alpha = 0.12f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isOnline) Icons.Rounded.Wifi else Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = if (isOnline) SuccessEmerald else ErrorCrimson,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isOnline) "متصل بالإنترنت — جاهز للتحميل والتفعيل الشهري"
                        else "غير متصل بالإنترنت — يرجى تشغيل Wi-Fi أو البيانات للتفعيل",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOnline) SuccessEmerald else ErrorCrimson,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Auto GPS coarse location button
            OutlinedButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) fetchCoarseLocationAndSync()
                    else locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sync_gps_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("تحديد الموقع تلقائياً وتفعيل الشهر")
            }

            if (locationHint != null) {
                Text(
                    text = locationHint!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input"),
                label = { Text("ابحث عن مدينتك") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            // City preset chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredCities.forEach { preset ->
                    val isSelected = !showCustomInputs && selectedCity.city.equals(preset.city, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            showCustomInputs = false
                            selectedCity = preset
                            selectedMethod = preset.defaultMethod
                        },
                        label = { Text(preset.arabicLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
                FilterChip(
                    selected = showCustomInputs,
                    onClick = { showCustomInputs = !showCustomInputs },
                    label = { Text("مدينة أخرى...") }
                )
            }

            AnimatedVisibility(visible = showCustomInputs) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customCity,
                        onValueChange = { customCity = it },
                        label = { Text("اسم المدينة بالإنجليزية (مثال: Tripoli)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = customCountry,
                        onValueChange = { customCountry = it },
                        label = { Text("الدولة بالإنجليزية (مثال: Libya)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            // Calculation method picker
            Text(
                text = "طريقة الحساب الفقهية",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CALCULATION_METHODS.take(6).forEach { method ->
                    val isSelected = selectedMethod == method.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedMethod = method.id },
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = method.arabicName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "مختار",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Feedback banner
            when (syncState) {
                is SyncUiState.Error -> {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = syncState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                is SyncUiState.Success -> {
                    Surface(
                        color = SuccessEmerald.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = SuccessEmerald)
                            Text(
                                text = syncState.message,
                                color = SuccessEmerald,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                else -> Unit
            }

            // Primary activate CTA
            Button(
                onClick = {
                    if (showCustomInputs) {
                        val c = customCity.trim()
                        val co = customCountry.trim()
                        if (c.isNotEmpty() && co.isNotEmpty()) {
                            onSyncByCity(c, co, c, selectedMethod)
                        }
                    } else {
                        onSyncByCity(
                            selectedCity.city,
                            selectedCity.country,
                            selectedCity.arabicLabel,
                            selectedMethod
                        )
                    }
                },
                enabled = syncState !is SyncUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("activate_month_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                if (syncState is SyncUiState.Loading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("جاري تحميل مواقيت الشهر...")
                } else {
                    Text(
                        text = "تحميل وتفعيل الشهر الآن",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
