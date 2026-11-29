package com.example.clap

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.clap.model.Categoria
import com.example.clap.model.Negocio
import com.example.clap.network.RetrofitClient
import com.example.clap.ui.theme.ClapTheme
import kotlinx.coroutines.launch

class DetalleNegocioActivity : ComponentActivity() {

    private var negocio by mutableStateOf<Negocio?>(null)

    private var idNegocio: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        idNegocio = intent.getIntExtra("idNegocio", -1)

        if (idNegocio == -1) {
            finish()
            return
        }

        setContent {
            ClapTheme {
                DetalleNegocioScreen(
                    negocio = negocio,
                    onVolverClick = { finish() },
                    onEditarClick = {
                        val intent = Intent(
                            this@DetalleNegocioActivity,
                            EditarNegocioActivity::class.java
                        )

                        intent.putExtra("idNegocio", idNegocio)

                        startActivity(intent)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (idNegocio != -1) {
            cargarNegocio()
        }
    }

    private fun cargarNegocio() {

        lifecycleScope.launch {
            try {
                negocio = RetrofitClient.negocioApi
                    .obtenerNegocioPorId(idNegocio)

                Log.d("CLAP_API", "Negocio: ${negocio?.nombreNegocio}")
                Log.d("CLAP_API", "Dirección: ${negocio?.direccion}")
                Log.d("CLAP_API", "Teléfono: ${negocio?.telefono}")

            } catch (e: Exception) {
                Log.e("CLAP_API", "Error al obtener el negocio", e)
            }
        }
    }

}

@Composable
fun DetalleNegocioScreen(
    negocio: Negocio?,
    onVolverClick: () -> Unit,
    onEditarClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolverClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_left),
                    contentDescription = "Volver"
                )
            }

            Text(
                text = "Detalle Negocio",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.width(48.dp))
        }

        if (negocio == null) {
            Text(text = "Cargando negocio...")
        } else {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .background(
                        color = colorResource(R.color.background_blue),
                        shape = RoundedCornerShape(15.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    painter = painterResource(R.drawable.ic_store),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = negocio.nombreNegocio,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(
                        8.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    negocio.categorias.orEmpty().forEach { categoria ->
                        Text(
                            text = categoria.nombreCategoria,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1264A0),
                            modifier = Modifier
                                .background(
                                    color = Color(0xFFCDE4F5),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Descripción",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = negocio.descripcion
                        ?.ifBlank { "Sin descripción" }
                        ?: "Sin descripción",
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Información de contacto",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                InformacionContacto(
                    R.drawable.ic_location,
                    "Dirección",
                    negocio.direccion
                )

                Spacer(modifier = Modifier.height(16.dp))

                InformacionContacto(
                    R.drawable.ic_phone,
                    "Teléfono",
                    negocio.telefono
                )

                Spacer(modifier = Modifier.height(16.dp))

                InformacionContacto(
                    R.drawable.ic_web,
                    "Página web",
                    negocio.web
                )

                Spacer(modifier = Modifier.height(16.dp))

                InformacionContacto(
                    R.drawable.ic_schedule,
                    "Horario",
                    negocio.horario
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Servicios y accesibilidad",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ServicioNegocio(
                        icono = R.drawable.ic_parking,
                        titulo = "Parking",
                        disponible = negocio.parking,
                        modifier = Modifier.weight(1f)
                    )

                    ServicioNegocio(
                        icono = R.drawable.ic_accessibility,
                        titulo = "Acceso PMR",
                        disponible = negocio.accesoPmr,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Acciones de administración",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onEditarClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0CA6DC),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(text = "Editar negocio")
                }
            }


        }
    }
}


@Composable
fun InformacionContacto(
    icono: Int,
    titulo: String,
    valor: String?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = titulo,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = valor?.ifBlank { "No disponible" }
                    ?: "No disponible",
                fontSize = 14.sp
            )
        }
    }
}


@Composable
fun ServicioNegocio(
    icono: Int,
    titulo: String,
    disponible: Boolean?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = if (disponible == true)
                    colorResource(R.color.background_blue)
                else
                    Color(0xFFF0EDF1),
                shape = RoundedCornerShape(15.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(icono),
            contentDescription = null,
            tint = if (disponible == true)
                Color.Unspecified
            else
                Color.Gray,
            modifier = Modifier.size(36.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = titulo,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = when (disponible) {
                true -> "Disponible"
                false -> "No disponible"
                null -> "Sin información"
            },
            fontSize = 12.sp,
            color = if (disponible == true)
                Color(0xFF16803D)
            else
                Color.DarkGray,
            textAlign = TextAlign.Center
        )
    }
}


@Preview(showBackground = true)
@Composable
fun DetalleNegocioPreview() {
    val negocioPrueba = Negocio(
        idNegocio = 1,
        nombreNegocio = "Boutique A",
        descripcion = "Boutique especializada en moda y complementos.",
        direccion = "Calle Mayor, 12, Las Palmas de Gran Canaria",
        telefono = "928 00 00 00",
        web = "https://example.com",
        horario = "L-V: 10:00 - 20:00",
        parking = false,
        accesoPmr = true,
        imagenPortada = null,
        longitud = null,
        latitud = null,
        categorias = listOf(
            Categoria(1, "Ropa mujer"),
            Categoria(2, "Complementos")
        )
    )

    ClapTheme {
        DetalleNegocioScreen(
            negocio = negocioPrueba,
            onVolverClick = {},
            onEditarClick = {}
        )
    }
}
