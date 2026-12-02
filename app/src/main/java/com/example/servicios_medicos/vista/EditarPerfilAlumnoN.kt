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

    private lateinit var presentador: clsEditarPerfilPresentadorN

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_editar_perfil_alumno_n, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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

        presentador = clsEditarPerfilPresentadorN(this)

        // Llenar la tarjeta superior de solo lectura y precargar el teléfono actual
        txtNombreAlumno.text = arguments?.getString("nombre_actual") ?: ""
        txtMatricula.text = arguments?.getString("matricula_actual") ?: ""
        txtTipoCuenta.text = "Alumno · Cuenta institucional"
        txtEdad.text = arguments?.getString("edad_actual") ?: "-"
        txtCorreo.text = arguments?.getString("correo_actual") ?: ""
        etTelefono.setText(arguments?.getString("telefono_actual") ?: "")

        btnRegresar.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                parentFragmentManager.popBackStack()
            }
        })

        btnCancelar.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                parentFragmentManager.popBackStack()
            }
        })

        btnGuardarCambios.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val token = requireActivity().intent.getStringExtra("token") ?: ""
                if (token.isEmpty()) {
                    mostrarError("Sesión no válida")
                    return
                }
                presentador.guardarTelefono(token, etTelefono.text.toString())
            }
        })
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