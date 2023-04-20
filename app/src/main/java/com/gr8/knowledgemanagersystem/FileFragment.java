package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.tools.ActivityInterface;
import com.gr8.knowledgemanagersystem.tools.ActivityInterfaceImplement;

public class FileFragment extends AppCompatActivity {

    DAOFile daoFile;

    TextView txtFileName, txtOwnerName;
    Button btnDeleteFile;

    File currentFile;
    FolderFragment parentFolderFragment;
    //Dialog
    AlertDialog.Builder dialogBuilder;

    //Delete Dialog
    AlertDialog dialogDelete;
    Button popDelete_btnConfirmDelete;
    Button popDelete_btnCancelDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_fragment);

        daoFile = DAOFile.getInstance();

        txtFileName = findViewById(R.id.txtFileName);
        txtOwnerName = findViewById(R.id.txtOwnerName);
        btnDeleteFile = findViewById(R.id.btnDeleteFile);

        currentFile = (File)getIntent().getSerializableExtra("file");
        parentFolderFragment = (FolderFragment) getIntent().getSerializableExtra("folderFragment");
        if (currentFile!= null) {
            txtFileName.setText(currentFile.getFileName());
            txtOwnerName.setText(currentFile.getUploadUser());
        }
        btnDeleteFile.setOnClickListener(v -> CreateDeleteDialog());
    }
    void CreateDeleteDialog(){
        dialogBuilder = new AlertDialog.Builder(this);
        final View filePopView = getLayoutInflater().inflate(R.layout.dialog_delete_confirmation,null);

        popDelete_btnConfirmDelete = filePopView.findViewById(R.id.btnConfirm);
        popDelete_btnCancelDelete = filePopView.findViewById(R.id.btnCancel);

        dialogBuilder.setView(filePopView);
        dialogDelete = dialogBuilder.create();
        dialogDelete.show();
        popDelete_btnCancelDelete.setOnClickListener(v -> {
            dialogDelete.hide();
        });
        popDelete_btnConfirmDelete.setOnClickListener(v -> {
            DeleteFile();
            dialogDelete.hide();
        });
    }

    void DeleteFile(){
        daoFile.deleteFileStorage(currentFile).addOnCompleteListener(
                new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        daoFile.deleteFileDB(currentFile).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                CreateToast("File is Deleted");
                                Intent intent = new Intent();
                                setResult(RESULT_OK,intent);
                                dialogDelete.dismiss();
                                finish();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                CreateToast("Something wrong happen");
                            }
                        });
                    }
                }
        ).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                CreateToast("File can't be deleted");
            }
        });
    }
    void CreateToast(String text){
        Toast.makeText(FileFragment.this,text,Toast.LENGTH_SHORT).show();
    }
}
