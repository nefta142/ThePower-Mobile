package com.thepower.app.ui

import android.os.Bundle
import androidx.activity.viewModels
import com.thepower.app.databinding.ActivityLoginBinding

class LoginActivity : BaseActivity() {
    private val vm: PowerViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);
        val b = ActivityLoginBinding.inflate(layoutInflater); setContentView(b.root)
        observe(vm, { b.login.isEnabled = !it }) { finish() }
        b.login.setOnClickListener {
            val e = b.email.text.toString().trim();
            val p =
                b.password.text.toString(); if (e.isBlank() || p.isBlank()) toast("Completa los campos") else vm.run {
            login(
                e,
                p
            )
        }
        }
        b.register.setOnClickListener { go(RegisterActivity::class.java) }
    }
}

