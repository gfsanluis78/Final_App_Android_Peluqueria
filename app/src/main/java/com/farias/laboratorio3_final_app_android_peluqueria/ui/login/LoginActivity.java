package com.farias.laboratorio3_final_app_android_peluqueria.ui.login;

import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.farias.laboratorio3_final_app_android_peluqueria.MainActivity;
import com.farias.laboratorio3_final_app_android_peluqueria.databinding.ActivityLoginBinding;
import com.farias.laboratorio3_final_app_android_peluqueria.modelo.Administrador;
import com.farias.laboratorio3_final_app_android_peluqueria.request.ApiClient;

import java.util.Objects;

public class LoginActivity extends AppCompatActivity {

    private LoginViewModel loginViewModel;
    private ActivityLoginBinding binding;
    private Administrador a;
    public static Context contextOfApplication;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loginViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication()).create(LoginViewModel.class);

        final EditText usernameEditText = binding.username;
        final EditText passwordEditText = binding.password;
        final Button loginButton = binding.login, ayudaButton = binding.btnAyuda;
        final ProgressBar loadingProgressBar = binding.loading;

        // Carga la direccion del servidor guardada y el boton para cambiarla (la que da Conveyor)
        ApiClient.getUrlBase(this);
        binding.servidor.setOnClickListener(v -> mostrarDialogoServidor());

        loginViewModel.getLoginFormState().observe(this, new Observer<LoginFormState>() {
            @Override
            public void onChanged(@Nullable LoginFormState loginFormState) {
                if (loginFormState == null) {
                    return;
                }
                loginButton.setEnabled(loginFormState.isDataValid());
                if (loginFormState.getUsernameError() != null) {
                    usernameEditText.setError(getString(loginFormState.getUsernameError()));
                }
                if (loginFormState.getPasswordError() != null) {
                    passwordEditText.setError(getString(loginFormState.getPasswordError()));
                }
            }
        });


        TextWatcher afterTextChangedListener = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // ignore
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // ignore
            }

            @Override
            public void afterTextChanged(Editable s) {
                loginViewModel.loginDataChanged(usernameEditText.getText().toString(),
                        passwordEditText.getText().toString());
            }
        };
        usernameEditText.addTextChangedListener(afterTextChangedListener);
        passwordEditText.addTextChangedListener(afterTextChangedListener);
        passwordEditText.setOnEditorActionListener(new TextView.OnEditorActionListener() {

            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    loginViewModel.login(usernameEditText.getText().toString(),
                            passwordEditText.getText().toString());
                }
                return false;
            }
        });

        loginViewModel.getSuceso().observe(this, elSuceso -> {
            if (elSuceso == "Exito") {
                Log.d("mensaje: ", "Login Exitoso");
            } else {
                Log.d("mensaje: ", "Login Fallido");
                loadingProgressBar.setVisibility(View.INVISIBLE);
                passwordEditText.setText("");
                usernameEditText.setText("");

            }

        });

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadingProgressBar.setVisibility(View.VISIBLE);
                loginViewModel.login(usernameEditText.getText().toString(),
                        passwordEditText.getText().toString());

                // para cerrar el teclado virtual
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(passwordEditText.getWindowToken(), 0);

                //loginViewModel.setPropietario();
                loginViewModel.getAdministrador().observe(LoginActivity.this, administrador -> {
                    a = administrador;

                    if (a != null) {

                        Intent MainIntent = new Intent(LoginActivity.this, MainActivity.class);
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("administrador", a);
                        MainIntent.putExtra("administrador", bundle);


                        startActivity(MainIntent);

                        String nombre = a.getNombre();

                        // TODO: se personaliza el saludo de acuerdo a la termincion del nombre para Todas y todos :)
                        char ultimo;
                        ultimo = nombre.charAt(nombre.length() - 1);

                        Log.d("mensaje", "updateUiWithUser: " + ultimo);

                        String welcome;
                        welcome = Objects.equals(ultimo, 'a') ? "Bienvenida " + a.getNombre() : "Bienvenido " + a.getNombre();
                        Toast.makeText(getApplicationContext(), welcome, Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        ayudaButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String help;
                help = "Usuario: juan@mail.com, password: 123456. Recordar ver el numero de puerto en Api en android y en Conveyor by keyoti";
                Toast.makeText(getApplicationContext(), help, Toast.LENGTH_LONG).show();
            }
        });
    }


    private void mostrarDialogoServidor() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setSingleLine(true);
        input.setText(ApiClient.getUrlBase(this));
        input.setSelectAllOnFocus(true);

        FrameLayout contenedor = new FrameLayout(this);
        int margen = (int) (20 * getResources().getDisplayMetrics().density);
        contenedor.setPadding(margen, 0, margen, 0);
        contenedor.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Direccion del servidor")
                .setMessage("Ingresa la direccion que muestra Conveyor en Visual Studio "
                        + "(Remote URL), por ejemplo https://192.168.1.111:45455/\n\n"
                        + "El celular y la PC tienen que estar en la misma red WiFi.")
                .setView(contenedor)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String url = ApiClient.guardarUrlBase(this, input.getText().toString());
                    if (url == null) {
                        Toast.makeText(this, "Direccion invalida", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Servidor: " + url, Toast.LENGTH_LONG).show();
                    }
                })
                .setNeutralButton("Restablecer", (dialog, which) -> {
                    ApiClient.restablecerUrlBase(this);
                    Toast.makeText(this, "Servidor: " + ApiClient.getUrlBasePorDefecto(), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

        private void showLoginFailed (@StringRes Integer errorString){
            Toast.makeText(getApplicationContext(), errorString, Toast.LENGTH_SHORT).show();
        }
    }


