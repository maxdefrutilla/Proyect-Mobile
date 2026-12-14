package com.example.proyecto_corpaliv.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.proyecto_corpaliv.CamaraUriFactory
import com.example.proyecto_corpaliv.ui.components.AvisoDatosFicticios
import com.example.proyecto_corpaliv.viewmodel.AuthViewModel
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.RadioButton

@Composable
fun RegistroScreen(
    onRegistroExitoso: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val nombre by viewModel.nombreRegistro.collectAsStateWithLifecycle()
    val rut by viewModel.rutRegistro.collectAsStateWithLifecycle()
    val telefono by viewModel.telefonoRegistro.collectAsStateWithLifecycle()
    val rolRegistro by viewModel.rolRegistro.collectAsStateWithLifecycle()
    val correo by viewModel.correoRegistro.collectAsStateWithLifecycle()
    val password by viewModel.passwordRegistro.collectAsStateWithLifecycle()
    val fotoUri by viewModel.fotoUriRegistro.collectAsStateWithLifecycle()

    val errores by viewModel.erroresRegistro.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()

    val sesionActiva by viewModel.sesionActiva.collectAsStateWithLifecycle()
    val correoAutenticado by viewModel.correoAutenticado.collectAsStateWithLifecycle()
    val usuarioActual by viewModel.usuarioActual.collectAsStateWithLifecycle()

    val errorNombre = errores.nombre
    val errorRut = errores.rut
    val errorTelefono = errores.telefono
    val errorCorreo = errores.correo
    val errorPassword = errores.password

    var uriTemporal by remember { mutableStateOf<Uri?>(null) }

    val lanzadorCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { fotoGuardada ->
        if (fotoGuardada) {
            uriTemporal?.let { viewModel.onFotoUriChange(it.toString()) }
        }
    }

    // Al entrar en modo edición, recupera el perfil local más reciente.
    LaunchedEffect(Unit) {
        if (viewModel.sesionActiva.value) {
            viewModel.refrescarPerfil()
        }
    }

    // Redirección automática al perfil cuando el registro/edición termina.
    LaunchedEffect(Unit) {
        viewModel.navegarAPerfil.collect {
            onRegistroExitoso()
        }
    }

    val enviar: () -> Unit = {
        focusManager.clearFocus()
        viewModel.registrarPerfil(
            nombre = nombre,
            rut = rut,
            telefono = telefono,
            correo = correo,
            password = if (sesionActiva) "" else password,
            fotoUri = fotoUri
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = when {
                sesionActiva && usuarioActual != null -> "Editar datos del perfil"
                sesionActiva -> "Completar datos del perfil"
                else -> "Crear cuenta"
            },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = if (sesionActiva) {
                "Actualiza los datos locales de tu empresa o donante. " +
                        "No necesitas volver a ingresar tu contraseña."
            } else {
                "Crea tu cuenta como Empresa, Donante o Voluntario para " +
                        "gestionar alianzas y programas de CORPALIV / Alba Lab."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (sesionActiva) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Sesión activa",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = correoAutenticado ?: "Correo no disponible",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (!fotoUri.isNullOrBlank()) {
                AsyncImage(
                    model = fotoUri,
                    contentDescription = "Foto o logo de la empresa",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Sin foto",
                    modifier = Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedButton(
            onClick = {
                try {
                    val nuevaUri = CamaraUriFactory.crearUriParaFoto(context)
                    uriTemporal = nuevaUri
                    lanzadorCamara.launch(nuevaUri)
                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "No se pudo abrir la cámara: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (fotoUri.isNullOrBlank()) {
                    "Tomar foto / logo"
                } else {
                    "Cambiar foto / logo"
                }
            )
        }

        OutlinedTextField(
            value = nombre,
            onValueChange = viewModel::onNombreRegistroChange,
            label = { Text("Nombre / Razón Social") },
            placeholder = { Text("Ej: Empresa Inclusiva SpA") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = errorNombre != null,
            supportingText = if (errorNombre != null) {
                { Text(errorNombre, color = MaterialTheme.colorScheme.error) }
            } else {
                null
            },
            trailingIcon = if (errorNombre != null) {
                {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Error en el nombre",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )

        OutlinedTextField(
            value = rut,
            onValueChange = viewModel::onRutRegistroChange,
            label = { Text("RUT") },
            placeholder = { Text("Ej: 12.345.678-9") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = errorRut != null,
            supportingText = if (errorRut != null) {
                { Text(errorRut, color = MaterialTheme.colorScheme.error) }
            } else {
                null
            },
            trailingIcon = if (errorRut != null) {
                {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Error en el RUT",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            )
        )

        OutlinedTextField(
            value = telefono,
            onValueChange = viewModel::onTelefonoRegistroChange,
            label = { Text("Teléfono de contacto") },
            placeholder = { Text("Ej: 912345678") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = errorTelefono != null,
            supportingText = if (errorTelefono != null) {
                { Text(errorTelefono, color = MaterialTheme.colorScheme.error) }
            } else {
                null
            },
            trailingIcon = if (errorTelefono != null) {
                {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Error en el teléfono",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            )
        )

        OutlinedTextField(
            value = correo,
            onValueChange = viewModel::onCorreoRegistroChange,
            label = { Text("Correo electrónico") },
            placeholder = { Text("Ej: contacto@empresa.cl") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = errorCorreo != null,
            supportingText = if (errorCorreo != null) {
                { Text(errorCorreo, color = MaterialTheme.colorScheme.error) }
            } else {
                null
            },
            trailingIcon = if (errorCorreo != null) {
                {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Error en el correo",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = if (sesionActiva) ImeAction.Done else ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (sesionActiva) enviar()
                }
            )
        )

        if (!sesionActiva) {
            Text(
                text = "Tipo de cuenta",
                style = MaterialTheme.typography.titleSmall
            )

            AuthViewModel.ROLES_PUBLICOS.forEach { rol ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = rolRegistro == rol,
                            onClick = { viewModel.onRolChange(rol) }
                        )
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = rolRegistro == rol,
                        onClick = { viewModel.onRolChange(rol) }
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(rol)
                }
            }
        }

        if (!sesionActiva) {
            OutlinedTextField(
                value = password,
                onValueChange = viewModel::onPasswordRegistroChange,
                label = { Text("Contraseña") },
                placeholder = { Text("Mínimo 6 caracteres") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                isError = errorPassword != null,
                supportingText = if (errorPassword != null) {
                    { Text(errorPassword, color = MaterialTheme.colorScheme.error) }
                } else {
                    null
                },
                trailingIcon = if (errorPassword != null) {
                    {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = "Error en la contraseña",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { enviar() }
                )
            )
        }

        error?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        mensaje?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Button(
            onClick = enviar,
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    text = if (sesionActiva) {
                        "Guardar cambios"
                    } else {
                        "Crear cuenta y continuar"
                    }
                )
            }
        }

        AvisoDatosFicticios()
    }
}





