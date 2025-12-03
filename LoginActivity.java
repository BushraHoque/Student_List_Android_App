package edu.ewubd.lab_project;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {
    private EditText etUserId, etPassword;
    private CheckBox cbRememberUser, cbRemPassword;
    private String userId, password;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUserId = findViewById(R.id.etUserId);
        etPassword = findViewById(R.id.etPassword);
        cbRememberUser = findViewById(R.id.cbRememberUser);
        cbRemPassword = findViewById(R.id.cbRemPassword);

        Intent i = this.getIntent();
        if(i != null){
            userId = i.getStringExtra("USER_ID");
            password = i.getStringExtra("PASSWORD");
            boolean rememberUserId = i.getBooleanExtra("REMEMBER_USER_ID", false);
            if(rememberUserId){
                etUserId.setText(userId);
                cbRememberUser.setChecked(true);
            }
        }

        findViewById(R.id.btnExit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        findViewById(R.id.btnDontHaveAccount).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, SignupActivity.class));
                finishAffinity();
            }
        });
        findViewById(R.id.btnLogin).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processLogin();
            }
        });
    }
    private void processLogin(){
        String userId = etUserId.getText().toString();
        String pass = etPassword.getText().toString();
        boolean remUser = cbRememberUser.isChecked();
        boolean remPass = cbRemPassword.isChecked();
        if(userId.length() < 4){
            Toast.makeText(this, "User Id must have 4-8 characters", Toast.LENGTH_LONG).show();
            return;
        }
        if(pass.length() != 4){
            Toast.makeText(this, "Password must have 4 digits", Toast.LENGTH_LONG).show();
            return;
        }
        if(!this.userId.equals(userId)){
            Toast.makeText(this, "User Id didn't match", Toast.LENGTH_LONG).show();
            return;
        }
        if(!this.password.equals(pass)){
            Toast.makeText(this, "Password didn't match", Toast.LENGTH_LONG).show();
            return;
        }
        SharedPreferences sp = this.getSharedPreferences("signupinfo", MODE_PRIVATE);
        SharedPreferences.Editor se = sp.edit();
        se.putBoolean("REMEMBER_USER_ID", remUser);
        se.putBoolean("REMEMBER_PASSWORD", remPass);
        se.apply();
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finishAffinity();
    }
}