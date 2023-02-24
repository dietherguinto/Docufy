package com.gr8.knowledgemanagersystem;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;

public class MainDashboard extends AppCompatActivity {
    FirebaseAuth mAuth;
    FirebaseDatabase db;
    DatabaseReference dbGroup;
    FirebaseStorage storage;

    DAOGroups daoGroups;
    DAOFile daoFile;
    TextView txtName;
    EditText inputGroupName, inputFileName;
    Button btnCreateGroup, btnUploadFile;

    Uri fileUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance();
        storage = FirebaseStorage.getInstance();

        daoGroups = new DAOGroups();
        daoFile = new DAOFile();

        inputGroupName = this.findViewById(R.id.inputFolderName);
        inputFileName = this.findViewById(R.id.inputFileName);
        btnUploadFile = this.findViewById(R.id.btnUpload);
        btnCreateGroup = this.findViewById(R.id.btnCreateTeam);

        txtName = this.findViewById(R.id.txtName);
        txtName.setText(mAuth.getCurrentUser().getEmail());

        btnCreateGroup.setOnClickListener(view -> {
            CreateGroup(inputGroupName.getText().toString());
        });
        btnUploadFile.setOnClickListener(view ->{
            UploadFile();
        });
    }
    void CreateGroup(String groupName){

        Group group = new Group(groupName);
        daoGroups.createDB(group).addOnCompleteListener(task -> {
            CreateToast("Group created!");

        }).addOnFailureListener(e -> {
           CreateToast(e.getMessage());
        });
    }
    void UploadFile(){
        Intent uploadIntent = new Intent();
        uploadIntent.setAction(Intent.ACTION_GET_CONTENT);

        // We will be redirected to choose pdf
        uploadIntent.setType("*/*");

        uploadActivityLauncher.launch(uploadIntent);
    }
    ActivityResultLauncher<Intent> uploadActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {

                        Intent data = result.getData();
                        fileUri = data.getData();
                        Group group = new Group(inputGroupName.getText().toString());
                        String fileName = inputFileName.getText().toString();

                        daoFile.uploadFileStorage(fileUri,getFileExtension(fileUri),fileName,group)
                                .addOnCompleteListener(task -> {

                                    File file = new File(fileName,mAuth.getCurrentUser().getEmail());
                                    daoFile.uploadFileDB(file,group).addOnCompleteListener(task1 -> {
                                        CreateToast("Upload Success");
                            });
                        }).addOnFailureListener(exception -> {
                            CreateToast(exception.getMessage());
                        });

                    }
                }
            });
    void CreateToast(String text){
        Toast.makeText(MainDashboard.this,text,Toast.LENGTH_SHORT).show();

    }
    private String getFileExtension(Uri uriFile){
        ContentResolver contentResolver = getContentResolver();
        MimeTypeMap mime = MimeTypeMap.getSingleton();
        return mime.getExtensionFromMimeType(contentResolver.getType(uriFile));
    }
}