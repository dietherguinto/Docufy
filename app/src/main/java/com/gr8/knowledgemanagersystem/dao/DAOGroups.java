package com.gr8.knowledgemanagersystem.dao;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.ListResult;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.gr8.knowledgemanagersystem.object.Group;
import com.gr8.knowledgemanagersystem.tools.OnCallBacks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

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
        DatabaseReference groupRef =  currentGroup.getGroupDbPath().child("children").push();
        newGroup.setKeyName(groupRef.getKey());
        return groupRef.setValue(newGroup.toMap());
    }
    public Task<Void> createDB(Group newGroup){
        DatabaseReference groupRef =  dbGroup.push();
        newGroup.setKeyName(groupRef.getKey());
        return groupRef.setValue(newGroup.toMap());
    }
    public Task<Void> updateShareAccess(Group group){
        Map<String, Object> updates = new HashMap<>();
        updates.put("emailList",group.getEmailList());
        updates.put("groupAccessAll", group.getAccess());
        return group.getGroupDbPath().updateChildren(updates);
    }
    public void RenameGroupName(Group group, String newName, OnCallBacks callBacks){
        Map<String, Object> updatedValues = new HashMap<>();
        updatedValues.put("groupName", newName);
        group.getGroupDbPath().updateChildren(updatedValues).addOnSuccessListener(unused -> {
            group.getGroupDbPath().child("children")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    List<Group> groupList = new ArrayList<>();
                    for(DataSnapshot childSnapShot : snapshot.getChildren()){
                        Group group = Group.fromMap((HashMap<String, Object>)childSnapShot.getValue());
                        groupList.add(group);
                    }
                    if(groupList.isEmpty()){
                        callBacks.OnSuccess();
                    }
                    AtomicInteger groupCounter = new AtomicInteger(groupList.size());
                    for(Group group:groupList){
                        UpdateParentName(group, newName).addOnSuccessListener(unused1 -> {
                            if (groupCounter.decrementAndGet() == 0) {
                                callBacks.OnSuccess();
                            }
                        });
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        });
    }
    public Task<Void> UpdateParentName(Group group, String name){
        Map<String, Object> updatedValues = new HashMap<>();
        updatedValues.put("groupName", name);
        return group.getGroupDbPath().child("parentGroup").updateChildren(updatedValues);
    }
    void deleteStorageContents(StorageReference storageReference, OnCallBacks callBacks){
        storageReference.listAll().addOnSuccessListener(new OnSuccessListener<ListResult>() {
            @Override
            public void onSuccess(ListResult listResult) {
                if(listResult.getItems().isEmpty()&&listResult.getPrefixes().isEmpty()){
                    callBacks.OnSuccess();
                }
                else {
                    AtomicInteger count = new AtomicInteger(listResult.getItems().size()
                            + listResult.getPrefixes().size());
                    for (StorageReference item : listResult.getItems())
                        item.delete().addOnSuccessListener(unused -> {
                            if (count.decrementAndGet() == 0) {
                                callBacks.OnSuccess();
                            }
                        });
                    for (StorageReference prefix : listResult.getPrefixes())
                        deleteStorageContents(prefix, new OnCallBacks() {
                            @Override
                            public void OnSuccess() {
                                if(count.decrementAndGet()==0)
                                    callBacks.OnSuccess();
                            }

                            @Override
                            public void OnFailure() {
                                callBacks.OnSuccess();
                            }
                        });
                }
            }
        }).addOnFailureListener(e -> callBacks.OnFailure());
    }
    Task<Void> deleteGroupDb(Group group){
        return group.getGroupDbPath().removeValue();
    }
    public void DeleteGroup(Group group, OnCallBacks callBacks){
            StorageReference groupStorage = group.getGroupStoragePath();
            deleteStorageContents(groupStorage, new OnCallBacks() {
                @Override
                public void OnSuccess() {
                    deleteGroupDb(group).addOnSuccessListener(unused1 -> {
                        callBacks.OnSuccess();
                    }).addOnFailureListener(e -> {
                        callBacks.OnFailure();
                    });
                }
                @Override
                public void OnFailure() {
                }
            });
    }


    public DatabaseReference getDbGroup(){return dbGroup;}

}
