package com.example.servicios_medicos.vista

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.WindowInsetsCompat
import com.example.servicios_medicos.R
import com.example.servicios_medicos.modelo.dataCatalogosC
import com.example.servicios_medicos.modelo.dataOpcionCatalogoC
import com.example.servicios_medicos.presentador.clsCrearCuentaPresentadorC
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class CrearCuentaActivityC : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etMatricula: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var etContrasena: TextInputEditText
    private lateinit var etConfirmarContrasena: TextInputEditText

    private lateinit var spnCarrera: Spinner
    private lateinit var spnGrupo: Spinner
    private lateinit var spnCuatrimestre: Spinner

    private lateinit var etCurp: TextInputEditText
    private lateinit var etNss: TextInputEditText
    private lateinit var etEdad: TextInputEditText
    private lateinit var spnSexo: Spinner
    private lateinit var spnTipoSangre: Spinner
    private lateinit var etPeso: TextInputEditText
    private lateinit var etTalla: TextInputEditText
    private lateinit var etAlergias: TextInputEditText
    private lateinit var etEnfermedades: TextInputEditText
    private lateinit var etAntecedentes: TextInputEditText
    private lateinit var etRevisionOcular: TextInputEditText
    private lateinit var etMotivoConsulta: TextInputEditText

    private lateinit var btnCrearCuenta: MaterialButton
    private lateinit var presentador: clsCrearCuentaPresentadorC

    private var catalogosCargados = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crear_cuenta_c)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main),
            object : OnApplyWindowInsetsListener {
                override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
                    val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                    return insets
                }
            }
        )

        etNombre = findViewById(R.id.etNombre)
        etMatricula = findViewById(R.id.etMatricula)
        etTelefono = findViewById(R.id.etTelefono)
        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        etConfirmarContrasena = findViewById(R.id.etConfirmarContrasena)

        spnCarrera = findViewById(R.id.spnCarrera)
        spnGrupo = findViewById(R.id.spnGrupo)
        spnCuatrimestre = findViewById(R.id.spnCuatrimestre)

        etCurp = findViewById(R.id.etCurp)
        etNss = findViewById(R.id.etNss)
        etEdad = findViewById(R.id.etEdad)
        spnSexo = findViewById(R.id.spnSexo)
        spnTipoSangre = findViewById(R.id.spnTipoSangre)
        etPeso = findViewById(R.id.etPeso)
        etTalla = findViewById(R.id.etTalla)
        etAlergias = findViewById(R.id.etAlergias)
        etEnfermedades = findViewById(R.id.etEnfermedades)
        etAntecedentes = findViewById(R.id.etAntecedentes)
        etRevisionOcular = findViewById(R.id.etRevisionOcular)
        etMotivoConsulta = findViewById(R.id.etMotivoConsulta)
        llenarSpinnerMedico(spnSexo, arrayOf("Selecciona tu sexo", "Femenino", "Masculino", "Prefiero no indicar"))
        llenarSpinnerMedico(spnTipoSangre, arrayOf("Selecciona tu tipo de sangre", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "No lo sé"))

        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)

        presentador = clsCrearCuentaPresentadorC(this)

        configurarListeners()

        presentador.cargarCatalogos()
    }

    private fun configurarListeners() {

        btnCrearCuenta.setOnClickListener(
            object : View.OnClickListener {

                override fun onClick(v: View?) {

                    val nombre = etNombre.text.toString()
                    val matricula = etMatricula.text.toString()
                    val telefono = etTelefono.text.toString().trim()
                    val correo = etCorreo.text.toString()
                    val contrasena = etContrasena.text.toString()
                    val confirmar = etConfirmarContrasena.text.toString()

                    val carrera = spnCarrera.selectedItem as? dataOpcionCatalogoC
                    val grupo = spnGrupo.selectedItem as? dataOpcionCatalogoC
                    val cuatrimestre = spnCuatrimestre.selectedItem as? dataOpcionCatalogoC

                    if (carrera == null || grupo == null || cuatrimestre == null) {

                        mostrarError("Selecciona los campos académicos")
                        return
                    }
                    if (telefono.isNotEmpty() && !telefono.matches(Regex("[0-9]{10}"))) {
                        etTelefono.error = "El teléfono debe tener 10 dígitos"
                        return
                    }

                    val curp = etCurp.text.toString().trim().uppercase()
                    val nss = etNss.text.toString().trim()
                    val edad = etEdad.text.toString().trim().toIntOrNull()
                    if (curp.isNotEmpty() && !curp.matches(Regex("[A-Z0-9]{18}"))) {
                        etCurp.error = "La CURP debe tener 18 caracteres"
                        return
                    }
                    if (nss.isNotEmpty() && !nss.matches(Regex("[0-9]{11}"))) {
                        etNss.error = "El NSS debe tener 11 dígitos"
                        return
                    }
                    if (etEdad.text.toString().isNotBlank() && (edad == null || edad !in 1..120)) {
                        etEdad.error = "Edad no válida"
                        return
                    }
                    if (!validarDecimal(etPeso) || !validarDecimal(etTalla)) return

                    presentador.crearCuenta(
                        nombre,
                        matricula,
                        correo,
                        contrasena,
                        confirmar,
                        carrera.id,
                        grupo.id,
                        cuatrimestre.id,
                        if (telefono.isEmpty()) null else telefono,
                        if (curp.isEmpty()) null else curp,
                        if (nss.isEmpty()) null else nss,
                        edad,
                        if (spnSexo.selectedItemPosition in 1..2) spnSexo.selectedItem.toString() else null,
                        if (spnTipoSangre.selectedItemPosition in 1..8) spnTipoSangre.selectedItem.toString() else null,
                        textoOpcional(etPeso),
                        textoOpcional(etTalla),
                        textoOpcional(etAlergias),
                        textoOpcional(etEnfermedades),
                        textoOpcional(etAntecedentes),
                        textoOpcional(etRevisionOcular),
                        textoOpcional(etMotivoConsulta)
                    )
                }
            }
        )
    }

    private fun textoOpcional(campo: TextInputEditText): String? {
        val texto = campo.text.toString().trim()
        return if (texto.isEmpty()) null else texto
    }

    private fun validarDecimal(campo: TextInputEditText): Boolean {
        val texto = campo.text.toString().trim()
        if (texto.isEmpty()) return true
        val valor = texto.toDoubleOrNull()
        if (valor == null || !valor.isFinite() || valor <= 0) {
            campo.error = "Escribe un valor positivo"
            return false
        }
        return true
    }

    private fun llenarSpinnerMedico(spinner: Spinner, opciones: Array<String>) {
        val adaptador = ArrayAdapter(this, R.layout.item_spinner_c, opciones)
        adaptador.setDropDownViewResource(R.layout.item_spinner_lista)
        spinner.adapter = adaptador
    }

    private fun llenarSpinner(
        spinner: Spinner,
        datos: List<dataOpcionCatalogoC>,
        mensaje: String
    ) {

        val opciones = ArrayList<dataOpcionCatalogoC>()

        opciones.add(dataOpcionCatalogoC(0, mensaje))
        opciones.addAll(datos)

        val adaptador = ArrayAdapter(
            this,
            R.layout.item_spinner_c,
            opciones
        )

        adaptador.setDropDownViewResource(
            R.layout.item_spinner_c
        )

        spinner.adapter = adaptador
    }

    fun mostrarCatalogos(datos: dataCatalogosC) {

        llenarSpinner(
            spnCarrera,
            datos.carreras,
            "Selecciona tu carrera"
        )

        llenarSpinner(
            spnGrupo,
            datos.grupos,
            "Selecciona tu grupo"
        )

        llenarSpinner(
            spnCuatrimestre,
            datos.cuatrimestres,
            "Selecciona tu cuatrimestre"
        )

        catalogosCargados = datos.carreras.isNotEmpty() &&
                datos.grupos.isNotEmpty() &&
                datos.cuatrimestres.isNotEmpty()

        if (!catalogosCargados) {
            mostrarError("Faltan opciones académicas en el servidor")
        }
    }

    fun mostrarCargandoCatalogos(cargando: Boolean) {

        spnCarrera.isEnabled = !cargando
        spnGrupo.isEnabled = !cargando
        spnCuatrimestre.isEnabled = !cargando

        btnCrearCuenta.isEnabled = !cargando && catalogosCargados

        if (cargando) {

            btnCrearCuenta.text = "Cargando opciones..."

        } else {

            btnCrearCuenta.text = "Crear cuenta"
        }
    }

    fun mostrarCargando(cargando: Boolean) {

        btnCrearCuenta.isEnabled = !cargando && catalogosCargados

        spnCarrera.isEnabled = !cargando
        spnGrupo.isEnabled = !cargando
        spnCuatrimestre.isEnabled = !cargando

        if (cargando) {

            btnCrearCuenta.text = "Creando cuenta..."

        } else {

            btnCrearCuenta.text = "Crear cuenta"
        }
    }

    fun mostrarCuentaCreada() {

        Toast.makeText(
            this,
            "Cuenta creada correctamente",
            Toast.LENGTH_LONG
        ).show()

        finish()
    }

    fun mostrarError(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }
}