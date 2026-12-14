package com.example.proyecto_corpaliv.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_corpaliv.ui.components.EncabezadoSeccion
import com.example.proyecto_corpaliv.viewmodel.RecuperarPasswordViewModel

@Composable
fun RecuperarPasswordScreen(
    onVolverLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecuperarPasswordViewModel = viewModel()
) {
    val email by viewModel.email.collectAsStateWithLifecycle()
    val codigo by viewModel.codigo.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()
    val confirmacion by viewModel.confirmacion.collectAsStateWithLifecycle()
    val paso by viewModel.paso.collectAsStateWithLifecycle()
    val codigoDemo by viewModel.codigoDemo.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.volverLogin.collect { onVolverLogin() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        EncabezadoSeccion(
            titulo = "Recuperar contraseña",
            subtitulo = if (paso == 1) {
                "Paso 1 de 2: ingresa tu correo para recibir un código."
            } else {
                "Paso 2 de 2: usa el código recibido y define una nueva contraseña."
            }
        )

        if (paso == 1) {
            OutlinedTextField(
                value = email,
                onValueChange = viewModel::onEmailChange,
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Button(
                onClick = viewModel::enviarCodigo,
                modifier = Modifier.fillMaxWidth(),
                enabled = !cargando
            ) {
                Text(if (cargando) "Enviando..." else "Enviar código")
            }
        } else {
            codigoDemo?.let { demo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "Código demo",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = demo,
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            }

            OutlinedTextField(
                value = codigo,
                onValueChange = viewModel::onCodigoChange,
                label = { Text("Código") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            OutlinedTextField(
                value = password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text("Nueva contraseña") },
                placeholder = { Text("Mínimo 6 caracteres") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            OutlinedTextField(
                value = confirmacion,
                onValueChange = viewModel::onConfirmacionChange,
                label = { Text("Repetir nueva contraseña") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Button(
                onClick = viewModel::cambiarPassword,
                modifier = Modifier.fillMaxWidth(),
                enabled = !cargando
            ) {
                Text(if (cargando) "Guardando..." else "Cambiar contraseña")
            }

            TextButton(
                onClick = viewModel::volverPaso1,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Usar otro correo")
            }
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

        TextButton(
            onClick = onVolverLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al inicio de sesión")
        }
    }
}