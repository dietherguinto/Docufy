package com.gr8.knowledgemanagersystem;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;

public class MainDashboard extends AppCompatActivity {

    TextView txtName;

    FirebaseAuth mAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_dashboard);

        mAuth = FirebaseAuth.getInstance();
        txtName = this.findViewById(R.id.txtName);
        txtName.setText(mAuth.getCurrentUser().getEmail());
    }
}