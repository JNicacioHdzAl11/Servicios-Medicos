package com.example.servicios_medicos.vista

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.servicios_medicos.R
import com.example.servicios_medicos.presentador.clsEditarPerfilPresentadorN
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class EditarPerfilAlumnoN : Fragment() {

    private lateinit var presenter: clsEditarPerfilPresentadorN

    private lateinit var btnRegresar: ImageButton
    private lateinit var txtNombreAlumno: TextView
    private lateinit var txtMatricula: TextView
    private lateinit var txtTipoCuenta: TextView
    private lateinit var txtEdad: TextView
    private lateinit var txtCorreo: TextView
    private lateinit var tilTelefono: TextInputLayout
    private lateinit var etTelefono: TextInputEditText
    private lateinit var btnGuardarCambios: MaterialButton
    private lateinit var btnCancelar: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_editar_perfil_alumno_n, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        enlazarVistas(view)

        presenter = clsEditarPerfilPresentadorN(this)
        cargarDatosArgumentos()
        configurarListeners()
    }

    private fun enlazarVistas(view: View) {
        btnRegresar = view.findViewById(R.id.btnRegresar)
        txtNombreAlumno = view.findViewById(R.id.txtNombreAlumno)
        txtMatricula = view.findViewById(R.id.txtMatricula)
        txtTipoCuenta = view.findViewById(R.id.txtTipoCuenta)
        txtEdad = view.findViewById(R.id.txtEdad)
        txtCorreo = view.findViewById(R.id.txtCorreo)
        tilTelefono = view.findViewById(R.id.tilTelefono)
        etTelefono = view.findViewById(R.id.etTelefono)
        btnGuardarCambios = view.findViewById(R.id.btnGuardarCambios)
        btnCancelar = view.findViewById(R.id.btnCancelar)
    }

    private fun cargarDatosArgumentos() {
        val args = arguments

        var nombre = ""
        var matricula = ""
        var edad = "-"
        var correo = ""
        var telefono = ""

        if (args != null) {
            val nombreArg = args.getString("nombre_actual")
            if (nombreArg != null) {
                nombre = nombreArg
            }

            val matriculaArg = args.getString("matricula_actual")
            if (matriculaArg != null) {
                matricula = matriculaArg
            }

            val edadArg = args.getString("edad_actual")
            if (edadArg != null && edadArg.isNotEmpty()) {
                edad = edadArg
            }

            val correoArg = args.getString("correo_actual")
            if (correoArg != null) {
                correo = correoArg
            }

            val telefonoArg = args.getString("telefono_actual")
            if (telefonoArg != null) {
                telefono = telefonoArg
            }
        }

        txtNombreAlumno.text = nombre
        txtMatricula.text = matricula
        txtTipoCuenta.text = "Alumno · Cuenta institucional"
        txtEdad.text = edad
        txtCorreo.text = correo
        etTelefono.setText(telefono)
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnCancelar.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnGuardarCambios.setOnClickListener {
            guardarTelefonoActual()
        }
    }

    private fun guardarTelefonoActual() {
        val tokenExtra = requireActivity().intent.getStringExtra("token")
        var token = ""
        if (tokenExtra != null) {
            token = tokenExtra
        }

        if (token.isEmpty()) {
            mostrarError("Sesión no válida")
            return
        }

        var telefonoIngresado = ""
        val textoEdit = etTelefono.text
        if (textoEdit != null) {
            telefonoIngresado = textoEdit.toString()
        }

        presenter.guardarTelefono(token, telefonoIngresado)
    }

    fun mostrarErrorTelefono(mensaje: String) {
        tilTelefono.error = mensaje
    }

    fun limpiarErrorTelefono() {
        tilTelefono.error = null
    }

    fun mostrarCargando(cargando: Boolean) {
        btnGuardarCambios.isEnabled = !cargando
        btnCancelar.isEnabled = !cargando
    }

    fun mostrarGuardadoExitoso(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_SHORT).show()
        parentFragmentManager.popBackStack()
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
    }
}