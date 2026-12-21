package com.mhlengi.busticketscompose


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginScreen(vm: LoginViewModel) {
    val s by vm.state.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier.fillMaxSize().background(Red).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Bus Tickets", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Column(
                modifier = Modifier.padding(top = 24.dp).fillMaxWidth()
                    .background(Cream, MaterialTheme.shapes.extraLarge)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    if (s.isSignUp) "Create account" else "Welcome back",
                    fontSize = 20.sp, fontWeight = FontWeight.Bold
                )
                if (s.isSignUp) {
                    OutlinedTextField(
                        value = s.name, onValueChange = vm::onName,
                        label = { Text("Full name") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = s.email, onValueChange = vm::onEmail,
                    label = { Text("Email") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = s.password, onValueChange = vm::onPassword,
                    label = { Text("Password") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                s.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Button(
                    onClick = vm::submit,
                    enabled = !s.loading,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (s.loading) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(if (s.isSignUp) "Sign up" else "Sign in")
                    }
                }
                TextButton(onClick = vm::toggleMode, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(if (s.isSignUp) "Have an account? Sign in" else "New here? Create account")
                }
            }
        }
    }
}