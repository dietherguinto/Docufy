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
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.gr8.knowledgemanagersystem.dao.DAOProfile;
import com.gr8.knowledgemanagersystem.object.Profile;

import java.util.HashMap;

public class SignUp extends AppCompatActivity {

    FirebaseAuth mAuth;
    FirebaseDatabase mDatabase;
    DatabaseReference profileDbReference;

    DAOProfile daoProfile;

    EditText inputEmail, inputPassword, inputReconfirm,
            inputFirstName, inputLastName;
    Button btnLogIn, btnSignUp;
    ProgressBar progressBar;

    String userId;

    boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();
        daoProfile = new DAOProfile();

        inputEmail = this.findViewById(R.id.inputEmail);
        inputPassword = this.findViewById(R.id.inputPassword);
        inputReconfirm = this.findViewById(R.id.inputReconfirm);
        inputFirstName = this.findViewById(R.id.inputFirstName);
        inputLastName = this.findViewById(R.id.inputLastName);
        progressBar = this.findViewById(R.id.progressBar);

        btnSignUp = this.findViewById(R.id.btnSignUp);
        //btnLogIn = this.findViewById(R.id.btnLogIn);

        btnSignUp.setOnClickListener(v -> SignUpButton(v));
        //btnLogIn.setOnClickListener(v -> LogInButton());
        GonnaLoad(false);
    }

    void SignUpButton(View view){
        if(isLoading)return;
        GonnaLoad(true);

        if(CheckInput(view)){
            CreateAccount(new CreateCallBack() {
                @Override
                public void OnCallBack() {
                    CreateProfileDB();
                }
            });
            return;
        }
        GonnaLoad(false);
    }
    void CreateAccount(CreateCallBack callBack){
        String email = inputEmail.getText().toString();
        String password = inputPassword.getText().toString();

        mAuth.createUserWithEmailAndPassword(email,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    userId = mAuth.getCurrentUser().getUid();
                    callBack.OnCallBack();
                }
                else{
                    CreateToast("Something went wrong!");
                    GonnaLoad(false);
                }
            }
        });
    }
    interface CreateCallBack{
        void OnCallBack();
    }
    void CreateProfileDB(){

        Profile profile = new Profile(userId,GetString(inputEmail),GetString(inputFirstName),GetString(inputLastName));

        daoProfile.add(profile).addOnCompleteListener(task -> {
            mAuth.signOut();
            CreateToast("Account Created!");
            SignUp.this.finish();
            GonnaLoad(false);
        }).addOnFailureListener(e -> {
            mAuth.getCurrentUser().delete();
            CreateToast(e.getMessage());
            GonnaLoad(false);
        });

    }
    String GetString(EditText editText){
        return editText.getText().toString();
    }
    void LogInButton(){
        SignUp.this.finish();
    }

    boolean CheckInput(View v){
        if(TextUtils.isEmpty(inputEmail.getText())||TextUtils.isEmpty(inputPassword.getText())
        || TextUtils.isEmpty(inputReconfirm.getText())){
            ShowSnackbar("Please fill out all the text field",v);
            return false;
        }
        if(!TextUtils.equals(inputPassword.getText(),inputReconfirm.getText())){
            ShowSnackbar("Please make sure to have a same password",v);
            return false;
        }
        if(Patterns.EMAIL_ADDRESS.matcher(inputEmail.getText()).matches()){
            return true;
        }
        else{
            inputEmail.setError("Please enter a valid email");
            String text = "Please enter a valid email";
            ShowSnackbar(text,v);
            return false;
        }
    }
    void GonnaLoad(boolean gonnaLoad){
        isLoading=gonnaLoad;
        if(isLoading){
            progressBar.setVisibility(View.VISIBLE);
            return;
        }
        progressBar.setVisibility(View.INVISIBLE);
    }
    void ShowSnackbar(String text, View view){
        Snackbar snackbar= Snackbar.make(view,text,Snackbar.LENGTH_SHORT);
        snackbar.show();
    }
    void CreateToast(String text){
        Toast.makeText(SignUp.this,text,Toast.LENGTH_SHORT).show();
    }
}