package com.gr8.knowledgemanagersystem.dao;

import android.net.Uri;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.ListResult;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.gr8.knowledgemanagersystem.object.Group;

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
        return currentGroup.getGroupDbPath().child("children").child(newGroup.getGroupName()).setValue(newGroup.toMap());
    }
    public Task<Void> createDB(Group newGroup){
        //Map<String, Object> newGroupMap = newGroup.toMap();
        return dbGroup.child(newGroup.getGroupName()).setValue(newGroup.toMap());
    }
    public Task<Void> deleteGroupStorage(Group group){
        return group.getGroupStoragePath().delete();
    }
/*    public Task<Void> checkGroupStorageExist(Group group){
        StorageReference groupStorage = group.getGroupStoragePath();
        groupStorage.getMetadata().addOnSuccessListener(new OnSuccessListener<StorageMetadata>() {
            @Override
            public void onSuccess(StorageMetadata storageMetadata) {
                deleteStorageContents(groupStorage);
                return groupStorage.delete();
            }
        });
    }*/
    void deleteStorageContents(StorageReference storageReference){
        storageReference.listAll().addOnSuccessListener(new OnSuccessListener<ListResult>() {
            @Override
            public void onSuccess(ListResult listResult) {
                for (StorageReference item : listResult.getItems())
                    item.delete();
                for(StorageReference prefix:listResult.getPrefixes())
                    deleteStorageContents(prefix);
            }
        });
    }
    public Task<Void> deleteGroupDb(Group group){
        return group.getGroupDbPath().removeValue();
    }
    public DatabaseReference getDbGroup(){return dbGroup;}
    public UploadTask uploadFile(Uri fileUri, String fileExtension,String name){
       return storageGroup.child(name+"."+fileExtension).putFile(fileUri);
    }

}
