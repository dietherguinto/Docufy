package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.google.android.gms.auth.api.signin.internal.Storage;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.storage.FileDownloadTask;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.tools.OnCallBacks;

import java.io.IOException;

public class ImageFragment extends AppCompatActivity {

    private static final int PERMISSIONS_REQUEST_WRITE_EXTERNAL_STORAGE = 123;
    DAOFile daoFile;

    TextView txtFileName, txtOwnerName, txtFileSize;
    ImageView btnDeleteFile,btnDownloadFile;
    ImageView imgFilePreview;
    ImageButton btnBack;

    boolean isLoading =false;
    ProgressBar progressBar;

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
        setContentView(R.layout.activity_image_fragment);
        getSupportActionBar().hide();

        daoFile = DAOFile.getInstance();

        txtFileName = findViewById(R.id.txtFileName);
        txtOwnerName = findViewById(R.id.txtOwnerName);
        txtFileSize = findViewById(R.id.txtFileSize);
        btnDeleteFile = findViewById(R.id.btnDeleteFile);
        btnDownloadFile = findViewById(R.id.btnDownload);
        btnBack = findViewById(R.id.btnBack);
        imgFilePreview = findViewById(R.id.imgFileImage);
        progressBar = findViewById(R.id.progressBar);
        GonnaLoad(false);

        currentFile = (File)getIntent().getSerializableExtra("file");
        parentFolderFragment = (FolderFragment) getIntent().getSerializableExtra("folderFragment");
        if (currentFile!= null) {
            txtFileName.setText(currentFile.getFileName());
            txtOwnerName.setText(currentFile.getUploadUser());
        }
        btnDeleteFile.setOnClickListener(v -> CreateDeleteDialog());
        btnDownloadFile.setOnClickListener(v->DownloadCurrentFile());
        btnBack.setOnClickListener(v -> {finish();});
        try {
            GetImagePreview();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        SetFileSize();
    }
    //Get Image Preview
    void GetImagePreview() throws IOException {
        java.io.File tempFile = null;
        StorageReference fileRef = daoFile.getFileStorageReference(currentFile);
        tempFile = java.io.File.createTempFile("imagePreview",currentFile.getFileExtension());
        java.io.File finalTempFile = tempFile;
        fileRef.getFile(tempFile).addOnSuccessListener(new OnSuccessListener<FileDownloadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(FileDownloadTask.TaskSnapshot taskSnapshot) {
                DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
                int maxHeight = Math.round(100 * (displayMetrics.densityDpi / 160f));

                RequestOptions requestOptions = new RequestOptions()
                        .override(imgFilePreview.getWidth(), maxHeight)
                        .fitCenter();

                Glide.with(getApplicationContext())
                        .load(finalTempFile)
                        .apply(requestOptions)
                        .into(imgFilePreview);
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                CreateToast("Can't Load File");
            }
        });

    }
    void SetFileSize(){

        daoFile.getFileSize(currentFile).addOnSuccessListener(storageMetadata -> {
            long sizeBytes = storageMetadata.getSizeBytes();
            txtFileSize.setText("Size: "+convertBytes(sizeBytes));
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                txtFileSize.setVisibility(View.GONE);
            }
        });
    }
    String convertBytes(long sizeBytes){
        if(sizeBytes>800000){
            double sizeMB = (double) sizeBytes / (1024 * 1024);
            return String.format("%.2f", sizeMB) + " MB";
        }
        double sizeKB = (double) sizeBytes / 1024;
        return String.format("%.2f", sizeKB) + " KB";
    }
    //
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
        if(!CheckWritePermission()|isLoading)return;
        GonnaLoad(true);
        daoFile.DownloadFile(currentFile, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                CreateToast("Download Successfully");
                GonnaLoad(false);
            }

            @Override
            public void OnFailure() {

                CreateToast("Download Failed");
                GonnaLoad(false);
            }
        });
    }
    //
    void CreateDeleteDialog(){
        if(isLoading)return;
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
        if(isLoading)return;
        GonnaLoad(true);
        daoFile.DeleteFile(currentFile, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                GonnaLoad(false);
                CreateToast("File is Deleted");
                Intent intent = new Intent();
                setResult(RESULT_OK,intent);
                dialogDelete.dismiss();
                finish();
            }

            @Override
            public void OnFailure() {
                GonnaLoad(false);
                CreateToast("Something wrong happen");
            }
        });
    }
    void CreateToast(String text){
        Toast.makeText(ImageFragment.this,text,Toast.LENGTH_SHORT).show();
    }
    void GonnaLoad(boolean isLoading){
        this.isLoading = isLoading;
        if(isLoading){
            progressBar.setVisibility(View.VISIBLE);
            return;
        }
        progressBar.setVisibility(View.INVISIBLE);
    }
}