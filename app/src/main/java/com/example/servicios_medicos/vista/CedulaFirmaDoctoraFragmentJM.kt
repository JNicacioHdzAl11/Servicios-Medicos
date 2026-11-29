package com.example.servicios_medicos.vista

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.servicios_medicos.R
import com.example.servicios_medicos.presentador.clsCedulaFirmaDoctoraPresentadorJM
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class CedulaFirmaDoctoraFragmentJM : Fragment() {

    private lateinit var presentador: clsCedulaFirmaDoctoraPresentadorJM
    private lateinit var cedula: TextInputEditText
    private lateinit var firma: TextInputEditText
    private lateinit var boton: MaterialButton

    private var token = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.cedula_firma_doctora_jm,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        cedula = view.findViewById(R.id.etDialogCedula)
        firma = view.findViewById(R.id.etDialogFirma)
        boton = view.findViewById(R.id.btnGuardarCedulaFirma)

        token = arguments?.getString("token")
            ?: requireActivity().intent.getStringExtra("token").orEmpty()

        presentador = clsCedulaFirmaDoctoraPresentadorJM(this, requireContext())
        presentador.cargarDatos(token)

        configurarListeners(view)
    }

    private fun configurarListeners(view: View) {
        view.findViewById<View>(R.id.ibRegresar)
            .setOnClickListener(
                object : View.OnClickListener {
                    override fun onClick(v: View?) {
                        parentFragmentManager.popBackStack()
                    }
                }
            )

        boton.setOnClickListener(
            object : View.OnClickListener {
                override fun onClick(v: View?) {
                    val cedulaTexto = cedula.text.toString()
                    val firmaTexto = firma.text.toString()

                    presentador.guardar(
                        token,
                        cedulaTexto,
                        firmaTexto
                    )
                }
            }
        )
    }

    fun mostrarDatosActuales(cedulaActual: String, firmaActual: String) {
        if (!isAdded || view == null) {
            return
        }

        cedula.setText(cedulaActual)
        firma.setText(firmaActual)
    }

    fun mostrarCargando(cargando: Boolean) {
        if (!isAdded || view == null) {
            return
        }

        boton.isEnabled = !cargando

        if (cargando) {
            boton.text = "Guardando..."
        } else {
            boton.text = "Guardar cédula y firma"
        }
    }

    fun mostrarError(mensaje: String) {
        if (!isAdded || view == null) {
            return
        }

        Toast.makeText(
            requireContext(),
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    fun mostrarCedulaFirmaGuardada() {
        if (!isAdded || view == null) {
            return
        }

        Toast.makeText(
            requireContext(),
            "Cédula y firma guardadas correctamente",
            Toast.LENGTH_LONG
        ).show()

        (activity as? ConfiguracionDoctoraActivityJM)?.refrescarCedulaFirma()
        parentFragmentManager.popBackStack()
    }

    override fun onDestroyView() {
        if (::presentador.isInitialized) {
            presentador.cancelar()
        }

        super.onDestroyView()
    }
}