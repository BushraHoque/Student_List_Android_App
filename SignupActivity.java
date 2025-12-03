package edu.ewubd.lab_project;


import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

public class SignupActivity extends AppCompatActivity {

    private EditText etUserId, etPassword, etRePassword;
    private CheckBox cbRememberUser, cbRemPassword;
    private SharedPreferences sp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sp = this.getSharedPreferences("signupinfo", MODE_PRIVATE);
        String userId = sp.getString("USER_ID", "NOT_CREATED");

      /*  if(!userId.equals("NOT_CREATED")){
            boolean isPasswordRemembered = sp.getBoolean("REMEMBER_PASSWORD", false);
            if(isPasswordRemembered){
                this.moveToMainActivity();
                return;
            }
            String pass = sp.getString("PASSWORD", "");
            boolean isUserIdRemembered = sp.getBoolean("REMEMBER_USER_ID", false);
            this.moveToLoginPage(userId, pass, isUserIdRemembered);
            return;
        }*/
        setContentView(R.layout.activity_signup);
        etUserId = findViewById(R.id.etUserId);
        etPassword = findViewById(R.id.etPassword);
        etRePassword = findViewById(R.id.etRePassword);
        cbRememberUser = findViewById(R.id.cbRememberUser);
        cbRemPassword = findViewById(R.id.cbRemPassword);
        findViewById(R.id.btnExit).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btnAlreadyHaveAccount).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                moveToLoginPage("", "", false);
            }
        });
        findViewById(R.id.btnSignup).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processSignup();
            }
        });
    }
    private void processSignup(){
        String userId = etUserId.getText().toString();
        String pass = etPassword.getText().toString();
        String rePass = etRePassword.getText().toString();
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
        if(!pass.equals(rePass)){
            Toast.makeText(this, "Re-Password didn't match", Toast.LENGTH_LONG).show();
            return;
        }
        SharedPreferences.Editor se = sp.edit();
        se.putString("USER_ID", userId);
        se.putString("PASSWORD", pass);
        se.putBoolean("REMEMBER_USER_ID", remUser);
        se.putBoolean("REMEMBER_PASSWORD", remPass);
        se.apply();
        moveToMainActivity();
    }
    private void moveToMainActivity(){
        Intent i = new Intent(this, MainActivity.class);
        startActivity(i);
        finishAffinity();
    }
    private void moveToLoginPage(String userId, String pass, boolean remUser){
        Intent i = new Intent(this, LoginActivity.class);
        i.putExtra("USER_ID", userId);
        i.putExtra("PASSWORD", pass);
        i.putExtra("REMEMBER_USER_ID", remUser);
        startActivity(i);
        finishAffinity();
    }
}