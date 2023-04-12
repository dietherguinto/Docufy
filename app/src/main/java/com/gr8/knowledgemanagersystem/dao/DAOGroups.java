package com.gr8.knowledgemanagersystem.dao;

import android.net.Uri;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.gr8.knowledgemanagersystem.object.Group;

import java.util.Map;

public class DAOGroups {

    FirebaseDatabase db;
    DatabaseReference dbGroup;

    FirebaseStorage storage;
    StorageReference storageGroup;

    private static DAOGroups instance;

    private DAOGroups(){
        db = FirebaseDatabase.getInstance();
        dbGroup = db.getReference("Groups");
        storage = FirebaseStorage.getInstance();
        storageGroup = storage.getReference("Groups");
    }
    public static DAOGroups getInstance(){
        if(DAOGroups.instance==null){
            DAOGroups.instance = new DAOGroups();
        }
        return DAOGroups.instance;
    }
     public Task<Void> createDB(Group newGroup,Group currentGroup){
        return currentGroup.getGroupPath().child("children").child(newGroup.getGroupName()).setValue(newGroup.toMap());
    }
    public Task<Void> createDB(Group newGroup){
        //Map<String, Object> newGroupMap = newGroup.toMap();
        return dbGroup.child(newGroup.getGroupName()).setValue(newGroup.toMap());
    }
    public DatabaseReference getDbGroup(){return dbGroup;}
    public UploadTask uploadFile(Uri fileUri, String fileExtension,String name){
       return storageGroup.child(name+"."+fileExtension).putFile(fileUri);
    }

}
