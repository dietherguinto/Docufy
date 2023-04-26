package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;

public class LogIn extends AppCompatActivity {

    FirebaseAuth mAuth;
    EditText inputEmail, inputPassword;
    Button btnLogIn, btnSignUp;
    ProgressBar progressBar;

    boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();
        inputEmail = this.findViewById(R.id.inputEmail);
        inputPassword = this.findViewById(R.id.inputPassword);
        progressBar = this.findViewById(R.id.progressBar);

        btnLogIn = this.findViewById(R.id.btnLogIn);
        btnSignUp = this.findViewById(R.id.btnSignUp);

        btnLogIn.setOnClickListener(v -> LogInButton(v));
        btnSignUp.setOnClickListener(v -> SignUpButton());
        GonnaLoad(false);
    }

    void SignUpButton(){
        //Load SignUp Screen
        Intent intent = new Intent(LogIn.this,SignUp.class);
        startActivity(intent);

    }
    void LogInButton(View view){
        if(isLoading)return;

        GonnaLoad(true);
        if(CheckInput(view)){
            LogInUser();
            return;
        }
        GonnaLoad(false);
    }
    void LogInUser(){
        String email = inputEmail.getText().toString();
        String password = inputPassword.getText().toString();

        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    GonnaLoad(false);
                    Intent intent = new Intent(LogIn.this,MainDashboard.class);
                    startActivity(intent);
                    LogIn.this.finish();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                GonnaLoad(false);
                if(e instanceof FirebaseAuthInvalidCredentialsException){
                    inputPassword.setError("Invalid password");
                }
                else if(e instanceof FirebaseAuthInvalidUserException){
                    inputEmail.setError("User doesn't exist");
                }
                else if(e instanceof FirebaseNetworkException){
                    Toast.makeText(LogIn.this,"Network Error",Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    boolean CheckInput(View v){
        if(TextUtils.isEmpty(inputEmail.getText())||TextUtils.isEmpty(inputPassword.getText())){
            ShowSnackbar("Please fill out all the text field",v);
            return false;
        }

        if(Patterns.EMAIL_ADDRESS.matcher(inputEmail.getText()).matches()){
            return true;
        }
        else{
            inputEmail.setError("Please enter a valid email");
            return false;
        }
    }
    void GonnaLoad(boolean gonnaLoad){
        isLoading = gonnaLoad;
        if(gonnaLoad){
            progressBar.setVisibility(View.VISIBLE);
            return;
        }
        progressBar.setVisibility(View.INVISIBLE);
    }

    void ShowSnackbar(String text, View view){
        Snackbar snackbar= Snackbar.make(view,text,Snackbar.LENGTH_SHORT);
        snackbar.show();
    }
}