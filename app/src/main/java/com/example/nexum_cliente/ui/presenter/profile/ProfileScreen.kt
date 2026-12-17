package com.example.nexum_cliente.ui.presenter.profile

import android.content.res.Configuration
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.OnlinePrediction
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.nexum_cliente.R
import com.example.nexum_cliente.common.formatToReadableDate
import com.example.nexum_cliente.common.toLocalDateTime
import com.example.nexum_cliente.domain.model.Client
import com.example.nexum_cliente.ui.presenter.home.HomeViewModel
import com.example.nexum_cliente.ui.theme.Nexum_clienteTheme


/**
 * @author Santiago Varela Daza
 * @email svarela03@uan.edu.co
 * @github https://github.com/sanvarela03
 * @since 8/5/2025
 * @version 1.0
 */
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalGlideComposeApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val state = homeViewModel.state
    val client: Client? = state.client
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Mi Perfil",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileScreenContent(client)
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ProfileScreenContent(
    client: Client? = Client(
        id = 132131,
        firstName = "John",
        lastName = "Doe",
        profilePictureUrl = "https://http.cat/images/200.jpg",
        email = "william.paterson@my-own-personal-domain.com",
        username = "johndoe",
        phone = "1234567890",
        isEnabled = true,
        profileVerified = true,
        verificationCode = "123456",
        verificationCodeTimestamp = "2022-01-01 00:00:00",
        firebaseToken = "abc123",
        dateJoined = "2022-01-01 00:00:00",
        lastLogin = "2022-01-01 12:00:00"
    )
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (client != null && client.profilePictureUrl.isNotEmpty() && client.profilePictureUrl.isNotBlank() && client.profilePictureUrl.contains(
                    "https"
                )
            ) {
                GlideImage(
                    model = client.profilePictureUrl ?: "https://http.cat/images/200.jpg",
                    contentDescription = "Profile Image",
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .size(100.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        modifier = Modifier.size(80.dp),
                        contentDescription = "Default avatar",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Text("Hola,")
            Text(
                "${client?.firstName} ${client?.lastName}",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(20.dp))
            InLineItem(
                name = "Número de trabajador",
                value = client?.id.toString(),
                painter = painterResource(R.drawable.vector_back),
            )
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            InLineItem(
                name = "Usuario",
                value = client?.username ?: "",
                painter = painterResource(R.drawable.vector_back),
            )
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            InLineItem(
                name = "Documento de identidad o NIT:",
                value = client?.id.toString(),
                icon = Icons.Outlined.Shield
            )
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            InLineItem(
                name = "Teléfono celular",
                value = client?.phone ?: "",
                icon = Icons.Outlined.PhoneAndroid
            )
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            InLineItem(
                name = "Correo electrónico",
                value = client?.email ?: "",
                icon = Icons.Outlined.Email
            )
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            InLineItem(
                name = "Miembro desde:",
                value = client?.dateJoined?.toLocalDateTime()?.formatToReadableDate() ?: "",
                icon = Icons.Outlined.PersonAdd
            )
            HorizontalDivider(modifier = Modifier.fillMaxWidth())
            if (client != null) {
                val formattedDate = client.lastLogin.toLocalDateTime().formatToReadableDate()

                InLineItem(
                    name = "Última conexión: ",
                    value = formattedDate,
                    icon = Icons.Outlined.OnlinePrediction
                )
            }
        }
    }
}

@Composable
private fun InLineItem(
    name: String,
    value: String,
    icon: ImageVector? = null,
    painter: Painter? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        IconButton(
            onClick = { /*TODO*/ }
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = "Edit Profile",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (painter != null) {
                Icon(
                    painter = painter,
                    contentDescription = "Edit Profile",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "${name}",
                fontWeight = FontWeight.ExtraLight,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${value}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Preview(name = "Profile - Light", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "Profile - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileScreenPreview() {
    Nexum_clienteTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            ProfileScreenContent()
        }
    }
}
