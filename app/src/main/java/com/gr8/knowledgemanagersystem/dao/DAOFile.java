package com.gr8.knowledgemanagersystem.dao;

import android.net.Uri;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;

public class DAOFile {

    DatabaseReference dbGroup;

    StorageReference storageGroup;
    private static DAOFile instance =null;

    private DAOFile(){
        dbGroup = FirebaseDatabase.getInstance().getReference("Groups");
        storageGroup = FirebaseStorage.getInstance().getReference("Groups");
    }
    public static DAOFile getInstance(){
        if(DAOFile.instance==null){
            DAOFile.instance = new DAOFile();
        }
        return DAOFile.instance;
    }
    public UploadTask uploadFileStorage(Uri fileUri, String fileExtension, String name,Group group){
        return storageGroup.child(group.getGroupName()).child(name+"."+fileExtension).putFile(fileUri);
    }
    public Task<Void> uploadFileDB(File file, Group group){
        return dbGroup.child(group.getGroupName()).child(file.getFileName()).setValue(file);
    }
    public DatabaseReference GetDBGroupReference(){
        return dbGroup;
    }
}
