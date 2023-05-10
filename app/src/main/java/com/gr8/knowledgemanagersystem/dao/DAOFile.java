package com.gr8.knowledgemanagersystem.dao;

import android.net.Uri;
import android.os.Environment;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;
import com.gr8.knowledgemanagersystem.tools.OnCallBacks;

import java.util.HashMap;
import java.util.Map;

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
    public StorageReference getFileStorageReference(File file){
        return getParentStorageReference(file).child("files").child(file.getKeyName());
    }
    public DatabaseReference getFileDBReference(File file){
        return getParentDBReference(file).child("files").child(file.getKeyName());
    }
    public StorageReference getStorageGroup(){return storageGroup;}

    public Task<StorageMetadata> getFileSize(File file){
        return getFileStorageReference(file).getMetadata();
    }

    //Upload Methods
    public void uploadFile(Uri fileUri, File file,Group group, OnCallBacks callBacks){
         DatabaseReference fileRef = group.getGroupDbPath().child("files").push();
         String keyName = fileRef.getKey();
         StorageReference fileStorage = group.getGroupStoragePath().child("files").child(keyName);
         fileStorage.putFile(fileUri).addOnSuccessListener(taskSnapshot -> {
             file.setKeyName(keyName);
             fileRef.setValue(file).addOnSuccessListener(unused -> {
                 callBacks.OnSuccess();
             }).addOnFailureListener(e -> callBacks.OnFailure());
         }).addOnFailureListener(e -> callBacks.OnFailure());
    }
    public void MoveFile(File file, Group desiredGroup, OnCallBacks callBacks){
        CopyFile(file, desiredGroup, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                getFileDBReference(file).removeValue().addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        getFileStorageReference(file).delete().addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                callBacks.OnSuccess();
                            }
                        });
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callBacks.OnFailure();
                    }
                });
            }

            @Override
            public void OnFailure() {
                callBacks.OnFailure();
            }
        });
    }
    public void CopyFile(File file, Group desiredGroup, OnCallBacks callBacks){
        DatabaseReference fileDB = getFileDBReference(file);
        fileDB.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                DatabaseReference newPath = desiredGroup.getGroupDbPath().child("files").push();
                StorageReference newStorage = desiredGroup.getGroupStoragePath().child("files")
                        .child(newPath.getKey());
                File newFile = snapshot.getValue(File.class);
                newFile.setKeyName(newPath.getKey());
                newFile.setParentGroupDBPath(desiredGroup.getGroupDbPathString());
                newFile.setParentGroupStoragePath(desiredGroup.getGroupStoragePathString());
                newPath.setValue(newFile).addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        getFileStorageReference(file).getBytes(Long.MAX_VALUE).addOnSuccessListener(bytes -> {
                            newStorage.putBytes(bytes).addOnSuccessListener(taskSnapshot -> {
                               callBacks.OnSuccess();
                            });
                        });
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callBacks.OnFailure();
                    }
                });
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
/*  UploadTask uploadFileStorage(Uri fileUri, String fileExtension, String name,Group group){
        return group.getGroupStoragePath().child("files").child(name+"."+fileExtension).putFile(fileUri);
    }
    Task<Void> uploadFileDB(File file, Group group){
        return group.getGroupDbPath().child("files").child(file.getFileName()).setValue(file);
    }*/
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
        return getParentDBReference(file).child("files").child(file.getKeyName()).removeValue();
    }
    private Task<Void> deleteFileStorage(File file){
        return getParentStorageReference(file).child("files").child(file.getKeyName()).delete();
    }
    //
    public Task<Void> RenameFile(File file, String newName){
        Map<String, Object> updatedValues = new HashMap<>();
        updatedValues.put("fileName", newName);
        return getFileDBReference(file).updateChildren(updatedValues);
    }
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
