package com.gr8.knowledgemanagersystem.dao;

import android.net.Uri;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.gr8.knowledgemanagersystem.object.Group;

public class DAOGroups {

    FirebaseDatabase db;
    DatabaseReference dbGroup;

    FirebaseStorage storage;
    StorageReference storageGroup;

    public DAOGroups(){
        db = FirebaseDatabase.getInstance();
        dbGroup = db.getReference("Groups");
        storage = FirebaseStorage.getInstance();
        storageGroup = storage.getReference("Groups");
    }
    public Task<Void> createDB(Group group){
        return dbGroup.child(group.getGroupName()).setValue(group);
    }
    public UploadTask uploadFile(Uri fileUri, String fileExtension,String name){
       return storageGroup.child(name+"."+fileExtension).putFile(fileUri);
    }

}
