package com.example.cuisine.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.cuisine.R;
import com.example.cuisine.databinding.ActivityLoginBinding;
import com.example.cuisine.ui.main.MainActivity;
import com.example.cuisine.util.SessionManager;
import com.example.cuisine.viewmodel.AuthViewModel;

/** F1 : connexion et inscription (deux modes sur le même écran). */
public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private AuthViewModel vm;
    private boolean registerMode = false;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        vm = new ViewModelProvider(this).get(AuthViewModel.class);

        if (vm.isLoggedIn()) { openMain(); return; }

        binding.btnLogin.setOnClickListener(v -> submit());
        binding.tvSwitchMode.setOnClickListener(v -> setRegisterMode(!registerMode));

        // Mode démo : accès sans serveur (compte cuisinier fictif)
        binding.btnDemo.setOnClickListener(v -> {
            new SessionManager(this).save("demo-token", 0, "COOK");
            openMain();
        });

        vm.isLoading().observe(this, l -> {
            binding.pbLoading.setVisibility(l ? View.VISIBLE : View.GONE);
            binding.btnLogin.setEnabled(!l);
        });
        vm.getError().observe(this, e -> {
            binding.tvError.setText(e);
            binding.tvError.setVisibility(e == null ? View.GONE : View.VISIBLE);
        });
        vm.getSuccess().observe(this, ok -> { if (Boolean.TRUE.equals(ok)) openMain(); });
    }

    private void setRegisterMode(boolean register) {
        registerMode = register;
        int visibility = register ? View.VISIBLE : View.GONE;
        binding.etName.setVisibility(visibility);
        binding.rgRole.setVisibility(visibility);
        binding.btnLogin.setText(register ? R.string.register_button : R.string.login_button);
        binding.tvSwitchMode.setText(register ? R.string.login_switch_to_login : R.string.login_switch_to_register);
        binding.tvError.setVisibility(View.GONE);
    }

    private void submit() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString();
        if (registerMode) {
            String role = binding.rgRole.getCheckedRadioButtonId() == R.id.rb_cook ? "COOK" : "CLIENT";
            vm.register(binding.etName.getText().toString().trim(), email, password, role);
        } else {
            vm.login(email, password);
        }
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
