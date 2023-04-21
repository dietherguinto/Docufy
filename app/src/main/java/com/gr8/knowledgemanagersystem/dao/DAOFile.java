package com.gr8.knowledgemanagersystem.dao;

import android.net.Uri;
import android.os.Environment;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;
import com.gr8.knowledgemanagersystem.tools.OnCallBacks;

import java.io.IOException;

public class DAOFile {

    StorageReference storageGroup;
    private static DAOFile instance =null;

    private DAOFile(){
        storageGroup = FirebaseStorage.getInstance().getReference("Groups");
    }
    public static DAOFile getInstance(){
        if(DAOFile.instance==null){
            DAOFile.instance = new DAOFile();
        }
        return DAOFile.instance;
    }
    DatabaseReference getParentDBReference(File file){
        return FirebaseDatabase.getInstance().getReferenceFromUrl(file.getParentGroupDBPath());
    }
    StorageReference getParentStorageReference(File file){
        return FirebaseStorage.getInstance().getReferenceFromUrl(file.getParentGroupStoragePath());
    }
    StorageReference getFileStorageReference(File file){
        return getParentStorageReference(file).child("files").child(file.getFileFullName());
    }
    public StorageReference getStorageGroup(){return storageGroup;}

    //Upload Methods
    public UploadTask uploadFileStorage(Uri fileUri, String fileExtension, String name,Group group){
        return group.getGroupStoragePath().child("files").child(name+"."+fileExtension).putFile(fileUri);
    }
    public Task<Void> uploadFileDB(File file, Group group){
        return group.getGroupDbPath().child("files").child(file.getFileName()).setValue(file);
    }
    //
    //Delete Methods
    public void DeleteFile(File file, OnCallBacks onCallBacks){
        deleteFileStorage(file).addOnSuccessListener(unused -> deleteFileDB(file)
                    .addOnSuccessListener(unused1 -> onCallBacks.OnSuccess())
                    .addOnFailureListener(e -> onCallBacks
                        .OnFailure()))
                .addOnFailureListener(e -> onCallBacks.OnFailure());
    }
    private Task<Void> deleteFileDB(File file){
        return getParentDBReference(file).child("files").child(file.getFileName()).removeValue();
    }
    private Task<Void> deleteFileStorage(File file){
        return getParentStorageReference(file).child("files").child(file.getFileFullName()).delete();
    }
    //
    //Download Methods
    public void DownloadFile(File file, OnCallBacks onCallBacks){
        String downloadsDirPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath();

        java.io.File localFile = new java.io.File(downloadsDirPath,file.getFileFullName());
        getFileStorageReference(file).getFile(localFile)
                .addOnSuccessListener(taskSnapshot -> {
                    // File downloaded successfully
                    onCallBacks.OnSuccess();
                })
                .addOnFailureListener(exception -> {
                    // Handle any errors
                    onCallBacks.OnFailure();
                });
    }
    //

}
