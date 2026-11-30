package com.thepower.app.ui

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.thepower.app.data.*
import com.thepower.app.databinding.ActivityProfileBinding

class ProfileActivity : BaseActivity() {
    private val vm: PowerViewModel by viewModels();
    private lateinit var b: ActivityProfileBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState); b =
            ActivityProfileBinding.inflate(layoutInflater); setContentView(b.root); setupSecondaryNav(
            b.navigation,
            com.thepower.app.R.id.nav_profile
        )
        observe(vm,
            { busy ->
                listOf(b.save, b.password, b.logout, b.delete).forEach {
                    it.isEnabled = !busy
                }
            }) {
            when (it) {
                is Usuario -> {
                    b.username.setText(it.nombreUsuario); b.email.setText(it.email); b.nombre.setText(
                        it.nombre
                    ); b.apellido1.setText(
                        it.apellido1
                    ); b.apellido2.setText(it.apellido2.orEmpty())
                }; "exit" -> loginRoot(); else -> toast("Cambios guardados")
            }
        }
        b.save.setOnClickListener {
            val p = Perfil(
                b.username.text.toString().trim(),
                b.email.text.toString().trim(),
                b.nombre.text.toString().trim(),
                b.apellido1.text.toString().trim(),
                b.apellido2.text.toString().trim()
            ); if (p.nombreUsuario.isBlank() || p.nombre.isBlank() || p.apellido1.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(
                p.email
            ).matches()
        ) toast("Revisa los datos") else vm.run { perfil(p) }
        }
        b.password.setOnClickListener {
            val a = secret("Contraseña actual");
            val n = secret("Nueva contraseña"); dialog(
            "Cambiar contraseña",
            listOf(a, n),
            "Guardar"
        ) {
            if (a.text.isBlank() || n.text.length !in 8..72) toast("La nueva contraseña debe tener entre 8 y 72 caracteres") else vm.run {
                password(
                    Password(a.text.toString(), n.text.toString())
                )
            }
        }
        }
        b.delete.setOnClickListener {
            val p = secret("Confirma tu contraseña"); dialog(
            "Eliminar cuenta definitivamente",
            listOf(p),
            "Eliminar"
        ) { if (p.text.isBlank()) toast("Introduce tu contraseña") else vm.run { cuenta(p.text.toString()); "exit" } }
        }
        b.logout.setOnClickListener { vm.run { logout(); "exit" } }; vm.run { me() }
    }

    private fun secret(h: String) = EditText(this).apply { hint = h; inputType = 129 }
    private fun dialog(
        title: String,
        fields: List<EditText>,
        action: String,
        callback: () -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(
            32,
            0,
            32,
            0
        ); fields.forEach { addView(it) }
        }; AlertDialog.Builder(this).setTitle(title).setView(box)
            .setNegativeButton("Cancelar", null).setPositiveButton(action) { _, _ -> callback() }
            .show()
    }
}
