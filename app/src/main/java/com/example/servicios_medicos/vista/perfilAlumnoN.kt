package com.example.servicios_medicos.vista

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import com.example.servicios_medicos.Data.PerfilData
import com.example.servicios_medicos.R
import com.example.servicios_medicos.presentador.clsPerfilPresentadorJM
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class perfilAlumnoN : Fragment() {

    private lateinit var btnRegresar: ImageButton
    private lateinit var btnAjustes: ImageButton
    private lateinit var txtNombreAlumno: TextView
    private lateinit var txtMatricula: TextView
    private lateinit var txtTipoCuenta: TextView
    private lateinit var txtCarrera: TextView
    private lateinit var txtGrupo: TextView
    private lateinit var txtTurno: TextView
    private lateinit var txtSemestre: TextView
    private lateinit var btnEditarDatos: MaterialButton
    private lateinit var txtEdad: TextView
    private lateinit var txtTelefono: TextView
    private lateinit var txtCorreo: TextView
    private lateinit var txtContactoNombre: TextView
    private lateinit var txtContactoTelefono: TextView

    private lateinit var presentador: clsPerfilPresentadorJM

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_perfil_alumno_n, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnRegresar = view.findViewById(R.id.btnRegresar)
        btnAjustes = view.findViewById(R.id.btnAjustes)
        txtNombreAlumno = view.findViewById(R.id.txtNombreAlumno)
        txtMatricula = view.findViewById(R.id.txtMatricula)
        txtTipoCuenta = view.findViewById(R.id.txtTipoCuenta)
        txtCarrera = view.findViewById(R.id.txtCarrera)
        txtGrupo = view.findViewById(R.id.txtGrupo)
        txtTurno = view.findViewById(R.id.txtTurno)
        txtSemestre = view.findViewById(R.id.txtSemestre)
        btnEditarDatos = view.findViewById(R.id.btnEditarDatos)
        txtEdad = view.findViewById(R.id.txtEdad)
        txtTelefono = view.findViewById(R.id.txtTelefono)
        txtCorreo = view.findViewById(R.id.txtCorreo)
        txtContactoNombre = view.findViewById(R.id.txtContactoNombre)
        txtContactoTelefono = view.findViewById(R.id.txtContactoTelefono)

        presentador = clsPerfilPresentadorJM(this)

        configurarListeners()
        configurarBotonAtras()

        val token = requireActivity().intent.getStringExtra("token") ?: ""
        val matriculaLogin = requireActivity().intent.getStringExtra("identificador") ?: ""

        if (matriculaLogin.isNotEmpty()) {
            txtMatricula.text = "Matrícula $matriculaLogin"
        }
        txtTipoCuenta.text = "Alumno · Cuenta institucional"

        if (token.isNotEmpty()) {
            presentador.cargarPerfil(token)
        } else {
            mostrarError("No se recibió token de sesión")
        }
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                if (parentFragmentManager.backStackEntryCount > 0) {
                    parentFragmentManager.popBackStack()
                } else {
                    val bnvNavegacion = requireActivity().findViewById<BottomNavigationView>(R.id.bnvNavegacion)
                    bnvNavegacion?.selectedItemId = R.id.nav_inicio
                }
            }
        })

        btnAjustes.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val destino = Intent(requireContext(), ConfiguracionActivityC::class.java)
                destino.putExtra("token", requireActivity().intent.getStringExtra("token"))
                destino.putExtra("correo", requireActivity().intent.getStringExtra("correo"))
                startActivity(destino)
            }
        })

        btnEditarDatos.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                val telLimpio = txtTelefono.text.toString().replace("No registrado", "").trim()

                val bundle = Bundle()
                bundle.putString("nombre_actual", txtNombreAlumno.text.toString())
                bundle.putString("matricula_actual", txtMatricula.text.toString())
                bundle.putString("edad_actual", txtEdad.text.toString())
                bundle.putString("correo_actual", txtCorreo.text.toString())
                bundle.putString("telefono_actual", telLimpio)

                val fragmentoEditar = EditarPerfilAlumnoN()
                fragmentoEditar.arguments = bundle

                val contenedorId = (view?.parent as? ViewGroup)?.id ?: return
                parentFragmentManager.beginTransaction()
                    .replace(contenedorId, fragmentoEditar)
                    .addToBackStack(null)
                    .commit()
            }
        })
    }

    private fun configurarBotonAtras() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val bnvNavegacion = requireActivity().findViewById<BottomNavigationView>(R.id.bnvNavegacion)
                    bnvNavegacion?.selectedItemId = R.id.nav_inicio
                }
            }
        )
    }

    fun mostrarCargando(cargando: Boolean) {
        btnEditarDatos.isEnabled = !cargando
    }

    fun mostrarDatosPerfil(perfil: PerfilData) {
        txtNombreAlumno.text = perfil.nombreCompleto ?: ""
        txtMatricula.text = "Matrícula ${perfil.matricula ?: ""}"
        txtTipoCuenta.text = "Alumno · Cuenta institucional"

        val areaSegura: String? = perfil.area
        txtCarrera.text = if (!areaSegura.isNullOrBlank()) areaSegura else "-"

        val grupoSeguro: String? = perfil.grupo
        txtGrupo.text = if (perfil.cuatrimestre > 0 && !grupoSeguro.isNullOrBlank()) {
            "${perfil.cuatrimestre}$grupoSeguro"
        } else if (!grupoSeguro.isNullOrBlank()) {
            grupoSeguro
        } else {
            "-"
        }

        txtTurno.text = "Matutino"
        txtSemestre.text = if (perfil.cuatrimestre > 0) "${perfil.cuatrimestre}° Cuatrimestre" else "-"

        val edadSegura: String? = perfil.edad
        txtEdad.text = if (!edadSegura.isNullOrBlank()) "$edadSegura años" else "-"

        val telefonoSeguro: String? = perfil.telefono
        txtTelefono.text = if (!telefonoSeguro.isNullOrBlank()) telefonoSeguro else "No registrado"

        txtCorreo.text = perfil.correo ?: ""

        val contacto = perfil.contactoEmergencia
        if (contacto != null && !contacto.nombre.isNullOrBlank()) {
            txtContactoNombre.text = "${contacto.nombre} · ${contacto.parentesco}"
            txtContactoTelefono.text = contacto.telefono
        } else {
            txtContactoNombre.text = "No registrado"
            txtContactoTelefono.text = "-"
        }
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()
    }

    override fun onResume() {
        super.onResume()
        val token = requireActivity().intent.getStringExtra("token") ?: ""
        if (token.isNotEmpty()) {
            presentador.cargarPerfil(token)
        }
    }
}