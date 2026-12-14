package com.example.proyecto_corpaliv.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyecto_corpaliv.data.content.ContenidoRepository
import com.example.proyecto_corpaliv.ui.screens.AuthScreen
import com.example.proyecto_corpaliv.ui.screens.FormularioAlianzaScreen
import com.example.proyecto_corpaliv.ui.screens.PerfilScreen
import com.example.proyecto_corpaliv.ui.screens.catalogo.CatalogoScreen
import com.example.proyecto_corpaliv.ui.screens.catalogo.DetalleOfertaScreen
import com.example.proyecto_corpaliv.ui.screens.impacto.DetalleCasoScreen
import com.example.proyecto_corpaliv.ui.screens.impacto.ImpactoScreen
import com.example.proyecto_corpaliv.ui.screens.inicio.InicioScreen
import com.example.proyecto_corpaliv.ui.screens.programas.DetalleProgramaScreen
import com.example.proyecto_corpaliv.ui.screens.programas.ProgramasScreen
import com.example.proyecto_corpaliv.ui.screens.solicitudes.SolicitudesScreen
import com.example.proyecto_corpaliv.viewmodel.CatalogoViewModel
import com.example.proyecto_corpaliv.ui.screens.RegistroScreen
import com.example.proyecto_corpaliv.viewmodel.AuthViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.compose.runtime.LaunchedEffect
import com.example.proyecto_corpaliv.ui.screens.RecuperarPasswordScreen

private fun puedeGestionarSolicitudes(rol: String?): Boolean =
    rol == "ADMIN" || rol == "EMPRESA"

private fun esAdmin(rol: String?): Boolean = rol == "ADMIN"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CorpalivApp(
    navController: NavHostController = rememberNavController(),
    repositorio: ContenidoRepository = ContenidoRepository()
) {
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    // Compartido entre el listado y el detalle para que ambos vean la misma fuente de datos.
    val catalogoViewModel: CatalogoViewModel = viewModel()
    // Compartido entre AuthScreen, RegistroScreen y PerfilScreen.
    val authViewModel: AuthViewModel = viewModel()
    val rol by authViewModel.rol.collectAsStateWithLifecycle()

    // Si el token vence o hay 401/403, se cierra sesión y se vuelve al login
    // desde cualquier pantalla (no solo desde Perfil).
    LaunchedEffect(Unit) {
        authViewModel.navegarALogin.collect {
            navController.navigate(Rutas.AUTH) {
                launchSingleTop = true
            }
        }
    }
    val mostrarBarraInferior = !Rutas.esDetalle(rutaActual) &&
            rutaActual != Rutas.CONTACTO &&
            rutaActual != Rutas.SOLICITUDES &&
            rutaActual != Rutas.REGISTRO &&
            rutaActual != Rutas.RECUPERAR

    val mostrarRetroceso = Rutas.esDetalle(rutaActual) ||
            rutaActual == Rutas.CONTACTO ||
            rutaActual == Rutas.SOLICITUDES ||
            rutaActual == Rutas.REGISTRO ||
            rutaActual == Rutas.RECUPERAR
    var menuCuentaAbierto by remember { mutableStateOf(false) }

    val navegarDesdeMenu: (String) -> Unit = { ruta ->
        menuCuentaAbierto = false
        if (rutaActual != ruta) {
            navController.navigate(ruta) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = tituloDeRuta(rutaActual),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    if (mostrarRetroceso) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    } else {
                        Box {
                            IconButton(onClick = { menuCuentaAbierto = true }) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = "Abrir menú"
                                )
                            }

                            DropdownMenu(
                                expanded = menuCuentaAbierto,
                                onDismissRequest = { menuCuentaAbierto = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Acceso") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Login,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = { navegarDesdeMenu(Rutas.AUTH) }
                                )

                                DropdownMenuItem(
                                    text = { Text("Perfil") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Person,
                                            contentDescription = null
                                        )
                                    },
                                    onClick = { navegarDesdeMenu(Rutas.PERFIL) }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            if (mostrarBarraInferior) {
                BarraNavegacion(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.INICIO,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding).imePadding(),
            enterTransition = {
                fadeIn(tween(240)) + slideInHorizontally(tween(240)) { ancho -> ancho / 8 }
            },
            exitTransition = { fadeOut(tween(180)) },
            popEnterTransition = { fadeIn(tween(240)) },
            popExitTransition = {
                fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { ancho -> ancho / 8 }
            }
        ) {
            composable(Rutas.PERFIL) {
                PerfilScreen(
                    onOpenAuth = {
                        navController.navigate(Rutas.AUTH) {
                            launchSingleTop = true
                        }
                    },
                    onOpenRegistro = {
                        navController.navigate(Rutas.REGISTRO) {
                            launchSingleTop = true
                        }
                    },
                    viewModel = authViewModel
                )
            }

            composable(Rutas.AUTH) {
                AuthScreen(
                    onOpenPerfil = {
                        navController.navigate(Rutas.PERFIL) {
                            popUpTo(Rutas.AUTH) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenRegistro = {
                        navController.navigate(Rutas.REGISTRO) {
                            launchSingleTop = true
                        }
                    },
                    onOpenRecuperar = {
                        navController.navigate(Rutas.RECUPERAR) {
                            launchSingleTop = true
                        }
                    },
                    viewModel = authViewModel
                )
            }

            composable(Rutas.RECUPERAR) {
                RecuperarPasswordScreen(
                    onVolverLogin = {
                        navController.navigate(Rutas.AUTH) {
                            popUpTo(Rutas.RECUPERAR) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Rutas.REGISTRO) {
                RegistroScreen(
                    onRegistroExitoso = {
                        navController.navigate(Rutas.PERFIL) {
                            popUpTo(Rutas.REGISTRO) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    viewModel = authViewModel
                )
            }

            composable(Rutas.INICIO) {
                InicioScreen(
                    onOpenPrograma = { id -> navController.navigate(Rutas.detallePrograma(id)) },
                    onAbrirCatalogo = {
                        navController.navigate(Rutas.CATALOGO) {
                            popUpTo(Rutas.INICIO) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAbrirContacto = { navController.navigate(Rutas.CONTACTO) },
                    rol = rol
                )
            }

            composable(Rutas.PROGRAMAS) {
                ProgramasScreen(
                    onOpenPrograma = { id -> navController.navigate(Rutas.detallePrograma(id)) }
                )
            }


            composable(Rutas.IMPACTO) {
                ImpactoScreen(
                    onOpenCaso = { id -> navController.navigate(Rutas.detalleCaso(id)) }
                )
            }

            composable(Rutas.CATALOGO) {
                CatalogoScreen(
                    onOpenOferta = { id -> navController.navigate(Rutas.detalleOferta(id)) },
                    viewModel = catalogoViewModel
                )
            }

            composable(Rutas.CONTACTO) {
                FormularioAlianzaScreen(
                    onVerSolicitudes = { navController.navigate(Rutas.SOLICITUDES) },
                    puedeGestionarSolicitudes = puedeGestionarSolicitudes(rol),
                    rol = rol
                )
            }

            composable(Rutas.SOLICITUDES) {
                SolicitudesScreen(esAdmin = esAdmin(rol), rol = rol)
            }

            composable(
                route = Rutas.DETALLE_PROGRAMA,
                arguments = listOf(
                    navArgument("programaId") { type = NavType.StringType }
                )
            ) { entrada ->
                val id = entrada.arguments?.getString("programaId").orEmpty()
                DetalleProgramaScreen(
                    programa = repositorio.programa(id),
                    onContactar = { navController.navigate(Rutas.CONTACTO) },
                    rol = rol
                )
            }

            composable(
                route = Rutas.DETALLE_CASO,
                arguments = listOf(
                    navArgument("casoId") { type = NavType.StringType }
                )
            ) { entrada ->
                val id = entrada.arguments?.getString("casoId").orEmpty()
                DetalleCasoScreen(caso = repositorio.caso(id))
            }

            composable(
                route = Rutas.DETALLE_OFERTA,
                arguments = listOf(
                    navArgument("ofertaId") { type = NavType.StringType }
                )
            ) { entrada ->
                val id = entrada.arguments?.getString("ofertaId").orEmpty()
                DetalleOfertaScreen(
                    ofertaId = id,
                    viewModel = catalogoViewModel,
                    onContactar = { navController.navigate(Rutas.CONTACTO) },
                    rol = rol
                )
            }


        }
    }
}


private fun tituloDeRuta(ruta: String?): String = when {
    ruta == Rutas.PERFIL -> "Mi Perfil"
    ruta == Rutas.AUTH -> "Iniciar sesión"
    ruta == Rutas.REGISTRO -> "Registro de Empresa / Donante"
    ruta == Rutas.INICIO || ruta == null -> "CORPALIV"
    ruta == Rutas.PROGRAMAS -> "Programas"
    ruta == Rutas.IMPACTO -> "Impacto"
    ruta == Rutas.CATALOGO -> "Catálogo"
    ruta == Rutas.CONTACTO -> "Vinculación empresarial"
    ruta == Rutas.SOLICITUDES -> "Solicitudes enviadas"
    ruta == Rutas.RECUPERAR -> "Recuperar contraseña"
    ruta.startsWith("detalle/programa") -> "Detalle del programa"
    ruta.startsWith("detalle/caso") -> "Caso de impacto"
    ruta.startsWith("detalle/oferta") -> "Detalle de la oferta"
    else -> "CORPALIV"
}
