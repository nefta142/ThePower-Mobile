package com.thepower.app.ui

import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import kotlinx.coroutines.launch

open class BaseActivity : AppCompatActivity() {
    fun go(type: Class<*>) = startActivity(Intent(this, type))
    fun loginRoot() {
        startActivity(
            Intent(
                this,
                MainActivity::class.java
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        ); finish()
    }

    fun setupSecondaryNav(
        nav: com.google.android.material.bottomnavigation.BottomNavigationView,
        selected: Int
    ) {
        nav.selectedItemId = selected
        nav.setOnItemSelectedListener { item ->
            if (item.itemId == selected) true else {
                startActivity(
                    Intent(this, MainActivity::class.java).putExtra("tab", item.itemId)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                ); finish(); true
            }
        }
    }

    fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
    fun observe(vm: PowerViewModel, busy: (Boolean) -> Unit = {}, success: (Any) -> Unit) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.state.collect { state ->
                    busy(
                        state == Estado.Loading
                    ); when (state) {
                    is Estado.Ok -> {
                        vm.consume(); success(state.value)
                    }; is Estado.Error -> {
                        vm.consume(); toast(state.message)
                    }; else -> Unit
                }
                }
            }
        }
    }
}
