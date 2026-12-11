package com.medicerca.app

import android.net.Uri
import android.provider.OpenableColumns
import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.LocalAutofillHighlightBrush
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val Azul = Color(0xFF2B73B4)
private val AzulClaro = Color(0xFF42A5F5)
private val AzulOscuro = Color(0xFF1A4A7A)
private val Celeste = Color(0xFFEAF3FC)
private val dias = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
private val formatoHora = Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]")

private enum class DocumentoFarmacia(val etiqueta: String, val soloImagen: Boolean = false) {
    LICENCIA("Licencia sanitaria"),
    RUC("Ficha RUC / SUNAT"),
    DNI_ANVERSO("DNI del responsable · anverso"),
    DNI_REVERSO("DNI del responsable · reverso"),
    FACHADA("Foto de fachada", soloImagen = true)
}

private data class ArchivoFarmacia(val uri: Uri, val nombre: String)

@Composable
fun RegistroFarmaciaScreen(
    onVolver: () -> Unit,
    onIniciarSesion: () -> Unit,
    auth: FirebaseAuth = FirebaseAuth.getInstance(),
    db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    var paso by rememberSaveable { mutableIntStateOf(0) }
    var responsable by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var celular by rememberSaveable { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var aceptaTerminos by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var razonSocial by rememberSaveable { mutableStateOf("") }
    var ruc by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var autorizacion by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var departamento by rememberSaveable { mutableStateOf("") }
    var provincia by rememberSaveable { mutableStateOf("") }
    var distrito by rememberSaveable { mutableStateOf("") }
    var referencia by rememberSaveable { mutableStateOf("") }
    var diasAtencion by rememberSaveable { mutableStateOf("Lun – Sáb") }
    var abre by rememberSaveable { mutableStateOf("08:00") }
    var cierra by rememberSaveable { mutableStateOf("22:00") }
    var personalizado by rememberSaveable { mutableStateOf(false) }
    val aperturaPorDia = remember { mutableStateMapOf<String, String>() }
    val cierrePorDia = remember { mutableStateMapOf<String, String>() }
    var delivery by rememberSaveable { mutableStateOf(false) }
    var recojo by rememberSaveable { mutableStateOf(false) }
    var tarjeta by rememberSaveable { mutableStateOf(false) }
    var pagoConYape by rememberSaveable { mutableStateOf(false) }
    var todoElDia by rememberSaveable { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    var registrado by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val archivos = remember { mutableStateMapOf<DocumentoFarmacia, ArchivoFarmacia>() }
    var documentoEnSeleccion by rememberSaveable { mutableStateOf<DocumentoFarmacia?>(null) }
    val selectorArchivo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val documento = documentoEnSeleccion
        documentoEnSeleccion = null
        if (uri != null && documento != null) {
            val archivo = runCatching {
                context.contentResolver.query(
                    uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null
                )?.use { cursor ->
                    if (!cursor.moveToFirst() || cursor.isNull(1)) {
                        error("No se pudo verificar el tamaño del archivo.")
                    }
                    val bytes = cursor.getLong(1)
                    require(bytes in 1..10_000_000) { "El archivo debe pesar hasta 10 MB y contener datos." }
                    ArchivoFarmacia(uri, cursor.getString(0) ?: documento.etiqueta)
                } ?: error("No se pudo leer el archivo.")
            }
            archivo.onSuccess {
                archivos[documento] = it
                error = null
            }.onFailure {
                error = it.message ?: "No se pudo adjuntar el archivo."
            }
        }
    }

    fun retroceder() {
        if (ocupado) return
        error = null
        if (paso > 0) paso-- else onVolver()
    }

    fun guardarSolicitudEnFirebase() {
        val correoLimpio = correo.trim().lowercase()
        val celularLimpio = celular.trim()
        val telefonoLimpio = telefono.trim()
        val ahora = System.currentTimeMillis()
        val horariosPersonalizados = dias.associateWith { dia ->
            mapOf(
                "abre" to aperturaPorDia[dia].orEmpty().trim(),
                "cierra" to cierrePorDia[dia].orEmpty().trim()
            )
        }
        val documentosAdjuntos = archivos.mapKeys { it.key.name }.mapValues { it.value.nombre }

        ocupado = true
        error = null

        scope.launch {
            try {
                val authResult = auth.createUserWithEmailAndPassword(correoLimpio, clave).await()
                val uid = authResult.user?.uid
                    ?: throw IllegalStateException("No se obtuvo el identificador de usuario.")

                val usuarioData = mapOf(
                    "uid" to uid,
                    "responsable" to responsable.trim(),
                    "correo" to correoLimpio,
                    "celular" to "+51 $celularLimpio",
                    "perfil" to "farmacia",
                    "creadoEn" to ahora
                )

                val farmaciaData = mapOf(
                    "uid" to uid,
                    "responsable" to responsable.trim(),
                    "correo" to correoLimpio,
                    "celular" to "+51 $celularLimpio",
                    "nombreComercial" to nombre.trim(),
                    "razonSocial" to razonSocial.trim(),
                    "ruc" to ruc.trim(),
                    "tipoEstablecimiento" to tipo.trim(),
                    "telefono" to telefonoLimpio,
                    "autorizacionSanitaria" to autorizacion.trim(),
                    "direccion" to direccion.trim(),
                    "departamento" to departamento.trim(),
                    "provincia" to provincia.trim(),
                    "distrito" to distrito.trim(),
                    "referencia" to referencia.trim(),
                    "atencion24h" to todoElDia,
                    "horarioPersonalizado" to personalizado,
                    "diasAtencion" to if (todoElDia) "24 horas" else diasAtencion,
                    "abre" to if (todoElDia) "00:00" else abre.trim(),
                    "cierra" to if (todoElDia) "23:59" else cierra.trim(),
                    "horariosPorDia" to horariosPersonalizados,
                    "servicios" to mapOf(
                        "delivery" to delivery,
                        "recojoEnTienda" to recojo,
                        "pagoConTarjeta" to tarjeta,
                        "pagoConYape" to pagoConYape,
                        "atencion24h" to todoElDia
                    ),
                    "documentos" to documentosAdjuntos,
                    "estado" to "pendiente",
                    "creadoEn" to ahora
                )

                db.collection("usuarios").document(uid).set(usuarioData).await()
                db.collection("farmacias_registro").document(uid).set(farmaciaData).await()
                db.collection("farmacias").document(uid).set(farmaciaData).await()

                registrado = true
            } catch (_: FirebaseAuthUserCollisionException) {
                error = "Ya existe una cuenta registrada con ese correo electrónico."
            } catch (e: Exception) {
                error = e.message ?: "No se pudo completar el registro de la farmacia."
            } finally {
                ocupado = false
            }
        }
    }

    fun avanzar() {
        if (ocupado) return
        error = when {
            paso >= 0 && (responsable.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() ||
                    celular.length != 9 || clave.length < 8 || clave != confirmarClave || !aceptaTerminos) ->
                "Revisa el nombre, correo, celular y contraseña. La contraseña debe tener al menos 8 caracteres, coincidir con la confirmación y debes aceptar los términos."
            paso >= 1 && (nombre.isBlank() || razonSocial.isBlank() || ruc.length != 11 ||
                    tipo.isBlank() || autorizacion.isBlank()) ->
                "Completa los datos de la farmacia. El RUC debe tener 11 dígitos."
            paso >= 2 && DocumentoFarmacia.entries.any { it !in archivos } ->
                "Adjunta todos los documentos solicitados."
            paso == 3 && listOf(direccion, departamento, provincia, distrito).any { it.isBlank() } ->
                "Completa la dirección, el departamento, la provincia y el distrito."
            paso == 3 && !todoElDia && !personalizado &&
                    (!formatoHora.matches(abre) || !formatoHora.matches(cierra) || abre >= cierra) ->
                "Ingresa un horario válido en formato HH:mm. El cierre debe ser posterior a la apertura."
            paso == 3 && !todoElDia && personalizado && (
                    dias.none { !aperturaPorDia[it].isNullOrBlank() || !cierrePorDia[it].isNullOrBlank() } ||
                            dias.any {
                                val inicio = aperturaPorDia[it].orEmpty()
                                val fin = cierrePorDia[it].orEmpty()
                                (inicio.isNotBlank() || fin.isNotBlank()) &&
                                        (!formatoHora.matches(inicio) || !formatoHora.matches(fin) || inicio >= fin)
                            }
                    ) -> "Completa al menos un día con un horario válido en formato HH:mm."
            else -> null
        }
        if (error == null) {
            if (paso < 3) paso++ else guardarSolicitudEnFirebase()
        }
    }

    BackHandler { retroceder() }
    val scroll = rememberScrollState()
    LaunchedEffect(paso) { scroll.scrollTo(0) }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF4F9FE)) {
        Box(contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth()
                    .safeDrawingPadding().imePadding().verticalScroll(scroll)
                    .padding(horizontal = 22.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EncabezadoFarmacia(paso, onVolver = { retroceder() })
                when (paso) {
                    0 -> {
                        CampoFarmacia("Nombre del responsable", responsable, { responsable = it })
                        CampoFarmacia("Correo electrónico", correo, { correo = it }, teclado = KeyboardType.Email)
                        CampoFarmacia("Número de celular (+51)", celular, { celular = digitos(it, 9) }, teclado = KeyboardType.Phone)
                        CampoFarmacia("Contraseña", clave, { clave = it }, secreta = true)
                        CampoFarmacia("Confirmar contraseña", confirmarClave, { confirmarClave = it }, secreta = true)
                        OpcionFarmacia("Acepto los términos y condiciones y la política de privacidad.", aceptaTerminos) {
                            aceptaTerminos = it
                        }
                    }
                    1 -> {
                        CampoFarmacia("Nombre comercial", nombre, { nombre = it })
                        CampoFarmacia("Razón social", razonSocial, { razonSocial = it })
                        CampoFarmacia("RUC (11 dígitos)", ruc, { ruc = digitos(it, 11) }, teclado = KeyboardType.Number)
                        MenuFarmacia("Tipo de establecimiento", tipo, listOf("Farmacia", "Botica")) { tipo = it }
                        CampoFarmacia("Teléfono de la farmacia (opcional)", telefono, { telefono = it }, teclado = KeyboardType.Phone)
                        CampoFarmacia("Número de autorización sanitaria", autorizacion, { autorizacion = it })
                    }
                    2 -> {
                        for (documento in DocumentoFarmacia.entries) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White
                            ) {
                                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(documento.etiqueta, fontWeight = FontWeight.SemiBold, color = AzulOscuro)
                                        Text(
                                            archivos[documento]?.nombre ?: "Sin archivo seleccionado",
                                            color = AzulOscuro,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TextButton(
                                        enabled = !ocupado,
                                        onClick = {
                                            documentoEnSeleccion = documento
                                            val formatos = if (documento.soloImagen) {
                                                arrayOf("image/jpeg", "image/png")
                                            } else {
                                                arrayOf("application/pdf", "image/jpeg", "image/png")
                                            }
                                            selectorArchivo.launch(formatos)
                                        }
                                    ) {
                                        Text(if (documento in archivos) "Cambiar" else "Adjuntar", color = Azul)
                                    }
                                }
                            }
                        }
                        Text(
                            text = "PDF, JPG o PNG, hasta 10 MB por archivo. Para la fachada, usa JPG o PNG.",
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = AzulOscuro
                        )
                    }
                    3 -> {
                        MapaReferencialFarmacia()
                        CampoFarmacia("Dirección de la farmacia", direccion, { direccion = it })
                        CampoFarmacia("Departamento", departamento, { departamento = it })
                        CampoFarmacia("Provincia", provincia, { provincia = it })
                        CampoFarmacia("Distrito", distrito, { distrito = it })
                        CampoFarmacia("Referencia (opcional)", referencia, { referencia = it })
                        Text("Horario de atención", modifier = Modifier.align(Alignment.Start),
                            color = AzulOscuro, fontWeight = FontWeight.Bold)
                        if (!todoElDia) {
                            if (personalizado) {
                                Text("Deja ambos campos vacíos en los días que no atiendes.",
                                    style = MaterialTheme.typography.bodySmall, color = AzulOscuro)
                                for (dia in dias) {
                                    HorasFarmacia(dia, aperturaPorDia[dia].orEmpty(), cierrePorDia[dia].orEmpty(),
                                        { aperturaPorDia[dia] = it }, { cierrePorDia[dia] = it })
                                }
                            } else {
                                MenuFarmacia("Días de atención", diasAtencion, listOf("Lun – Vie", "Lun – Sáb", "Lun – Dom")) {
                                    diasAtencion = it
                                }
                                HorasFarmacia(null, abre, cierra, { abre = it }, { cierra = it })
                            }
                            TextButton(enabled = !ocupado, onClick = { personalizado = !personalizado }) {
                                Text(if (personalizado) "Usar un solo horario" else "Personalizar por día", color = Azul)
                            }
                        }
                        Text("Servicios", modifier = Modifier.align(Alignment.Start),
                            color = AzulOscuro, fontWeight = FontWeight.Bold)
                        OpcionFarmacia("Delivery", delivery) { delivery = it }
                        OpcionFarmacia("Recojo en tienda", recojo) { recojo = it }
                        OpcionFarmacia("Pago con tarjeta", tarjeta) { tarjeta = it }
                        OpcionFarmacia("Pago con Yape", pagoConYape) { pagoConYape = it }
                        OpcionFarmacia("Atención 24 h", todoElDia) { todoElDia = it }
                    }
                }

                error?.let { Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center) }
                Button(
                    onClick = { avanzar() },
                    enabled = !ocupado,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Azul, contentColor = Color.White)
                ) {
                    if (ocupado) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (paso == 3) "Registrar farmacia" else "Continuar")
                }
                TextButton(
                    enabled = !ocupado,
                    onClick = if (paso == 0) onIniciarSesion else ({ retroceder() })
                ) {
                    Text(if (paso == 0) "Inicia sesión" else "Volver", color = Azul)
                }
            }
        }
    }

    if (registrado) {
        AlertDialog(
            onDismissRequest = { registrado = false },
            title = { Text("Registro completado") },
            text = { Text("La cuenta y los datos de la farmacia se guardaron en Firebase y en las colecciones farmacias_registro y farmacias.") },
            confirmButton = {
                TextButton(onClick = {
                    registrado = false
                    onIniciarSesion()
                }) { Text("Ir a iniciar sesión") }
            }
        )
    }
}

@Composable
private fun EncabezadoFarmacia(paso: Int, onVolver: () -> Unit) {
    Box(Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        IconButton(onClick = onVolver, modifier = Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = AzulOscuro)
        }
        Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(38.dp).background(Celeste, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.LocationOn, null, tint = Azul)
            }
            Text(buildAnnotatedString {
                withStyle(SpanStyle(color = Azul)) { append("Medi") }
                withStyle(SpanStyle(color = AzulClaro)) { append("Cerca") }
            }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        }
    }

    Surface(shape = CircleShape, color = Celeste) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Storefront, null, modifier = Modifier.size(18.dp), tint = Azul)
            Text("Perfil farmacéutico", color = AzulOscuro, fontWeight = FontWeight.SemiBold)
        }
    }
    Text("Paso ${paso + 1} de 4", color = AzulOscuro, style = MaterialTheme.typography.labelLarge)
    Row(Modifier.widthIn(max = 180.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(4) { indice ->
            Box(Modifier.weight(1f).height(5.dp).background(if (indice <= paso) Azul else Color(0xFFD3E3F2), CircleShape))
        }
    }
    val titulo = when (paso) {
        0 -> "Crea tu cuenta"
        1 -> "Datos de la farmacia"
        2 -> "Documentos de la farmacia"
        else -> "Ubicación y atención"
    }
    Text(titulo, color = AzulOscuro, textAlign = TextAlign.Center,
        style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
}

@Composable
private fun CampoFarmacia(
    etiqueta: String,
    valor: String,
    cambiar: (String) -> Unit,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text,
    secreta: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }
    CompositionLocalProvider(LocalAutofillHighlightBrush provides SolidColor(Color.Transparent)) {
        OutlinedTextField(
            value = valor, onValueChange = cambiar, modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp),
            label = { Text(etiqueta) }, singleLine = true, shape = RoundedCornerShape(13.dp),
            keyboardOptions = KeyboardOptions(keyboardType = if (secreta) KeyboardType.Password else teclado),
            visualTransformation = if (secreta && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (secreta) {
                {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            if (visible) "Ocultar contraseña" else "Mostrar contraseña")
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AzulOscuro,
                unfocusedTextColor = AzulOscuro,
                disabledTextColor = AzulOscuro,
                disabledContainerColor = Color.White,
                unfocusedLabelColor = AzulOscuro,
                focusedTrailingIconColor = AzulOscuro,
                unfocusedTrailingIconColor = AzulOscuro,
                focusedPrefixColor = AzulOscuro,
                unfocusedPrefixColor = AzulOscuro,
                cursorColor = Azul,
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                focusedBorderColor = Azul, unfocusedBorderColor = Color(0xFFB9CDDF),
                focusedLabelColor = AzulOscuro
            )
        )
    }
}

@Composable
private fun MenuFarmacia(etiqueta: String, valor: String, opciones: List<String>, elegir: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp)) {
        OutlinedButton(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(13.dp)) {
            Text(if (valor.isBlank()) etiqueta else "$etiqueta · $valor", color = AzulOscuro)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }, containerColor = Color.White) {
            for (opcion in opciones) {
                DropdownMenuItem(text = { Text(opcion, color = AzulOscuro) }, onClick = {
                    elegir(opcion)
                    abierto = false
                })
            }
        }
    }
}

@Composable
private fun OpcionFarmacia(etiqueta: String, marcada: Boolean, cambiar: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(marcada, cambiar, colors = CheckboxDefaults.colors(checkedColor = Azul, checkmarkColor = Color.White))
        Text(etiqueta, color = AzulOscuro)
    }
}

@Composable
private fun HorasFarmacia(dia: String?, inicio: String, fin: String, cambiarInicio: (String) -> Unit, cambiarFin: (String) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        if (dia != null) Text(dia, color = AzulOscuro, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CampoFarmacia("Abre (HH:mm)", inicio, cambiarInicio, modifier = Modifier.weight(1f))
            CampoFarmacia("Cierra (HH:mm)", fin, cambiarFin, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun MapaReferencialFarmacia() {
    Surface(modifier = Modifier.fillMaxWidth().height(128.dp), shape = RoundedCornerShape(16.dp), color = Celeste) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val calle = Color.White
                val verde = Color(0xFFD1EAD9)
                drawRect(verde, Offset(w * 0.12f, h * 0.17f), Size(w * 0.19f, h * 0.33f))
                drawRect(verde, Offset(w * 0.73f, h * 0.55f), Size(w * 0.18f, h * 0.32f))
                for (indice in -1..8) {
                    val x = w * indice / 7f
                    drawLine(calle, Offset(x + h * 0.25f, 0f), Offset(x - h * 0.25f, h), 5.dp.toPx())
                }
                for (indice in 0..4) {
                    val y = h * indice / 4f
                    drawLine(calle, Offset(0f, y), Offset(w, y + h * 0.23f), 5.dp.toPx())
                }
            }
            Icon(Icons.Default.LocationOn, null, Modifier.size(38.dp), tint = Azul)
            Surface(
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                shape = CircleShape, color = Color.White
            ) {
                Text("Mapa referencial", Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall, color = AzulOscuro)
            }
        }
    }
}

private fun digitos(texto: String, maximo: Int) = texto.filter { it in '0'..'9' }.take(maximo)