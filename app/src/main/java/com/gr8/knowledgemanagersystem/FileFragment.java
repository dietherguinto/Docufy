package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.pm.PackageManager;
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
import com.gr8.knowledgemanagersystem.tools.OnCallBacks;

public class FileFragment extends AppCompatActivity {

    private static final int PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE = 123;
    boolean willDownload = false;
    DAOFile daoFile;

    TextView txtFileName, txtOwnerName;
    Button btnDeleteFile,btnDownloadFile;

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
        btnDownloadFile = findViewById(R.id.btnDownload);

        currentFile = (File)getIntent().getSerializableExtra("file");
        parentFolderFragment = (FolderFragment) getIntent().getSerializableExtra("folderFragment");
        if (currentFile!= null) {
            txtFileName.setText(currentFile.getFileName());
            txtOwnerName.setText(currentFile.getUploadUser());
        }
        btnDeleteFile.setOnClickListener(v -> CreateDeleteDialog());
        btnDownloadFile.setOnClickListener(v->DownloadCurrentFile());
    }
    //Download Methods
    boolean CheckWritePermission(){
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            // Permission is not granted, show the permission request dialog
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE);
            return false;
        } else {
            return true;
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission is granted, start the download
            } else {
                // Permission is denied, show a message to the user
                Toast.makeText(this, "Download permission is required", Toast.LENGTH_SHORT).show();
            }
        }
    }
    void DownloadCurrentFile(){
        if(!CheckWritePermission())return;
        daoFile.DownloadFile(currentFile, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                CreateToast("Download Successfully");
            }

            @Override
            public void OnFailure() {
                CreateToast("Download Failed");
            }
        });
    }
    //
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
        daoFile.DeleteFile(currentFile, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                CreateToast("File is Deleted");
                Intent intent = new Intent();
                setResult(RESULT_OK,intent);
                dialogDelete.dismiss();
                finish();
            }

            @Override
            public void OnFailure() {
                CreateToast("Something wrong happen");
            }
        });
    }
    void CreateToast(String text){
        Toast.makeText(FileFragment.this,text,Toast.LENGTH_SHORT).show();
    }
}
