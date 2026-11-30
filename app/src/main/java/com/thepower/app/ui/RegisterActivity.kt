package com.thepower.app.ui

import android.os.Bundle
import androidx.activity.viewModels
import com.thepower.app.databinding.ActivityRegisterBinding
import com.thepower.app.data.Registro

class RegisterActivity : BaseActivity() {
    private val vm: PowerViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);
        val b = ActivityRegisterBinding.inflate(layoutInflater); setContentView(b.root)
        observe(vm, { b.save.isEnabled = !it }) { toast("Cuenta creada. Inicia sesión."); finish() }
        b.save.setOnClickListener {
            val r = Registro(
                b.username.text.toString().trim(),
                b.email.text.toString().trim(),
                b.password.text.toString(),
                b.nombre.text.toString().trim(),
                b.apellido1.text.toString().trim(),
                b.apellido2.text.toString().trim()
            ); if (r.nombreUsuario.isBlank() || r.nombreUsuario.length > 25 || !android.util.Patterns.EMAIL_ADDRESS.matcher(
                r.email
            )
                .matches() || r.email.length > 50 || r.contrasena.length !in 8..72 || r.nombre.isBlank() || r.apellido1.isBlank() || listOf(
                r.nombre,
                r.apellido1,
                r.apellido2
            ).any { it.length > 50 }
        ) toast("Revisa los campos y la contraseña") else vm.run { registro(r) }
        }
    }
}
