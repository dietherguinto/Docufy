package com.gr8.knowledgemanagersystem.object;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.storage.StorageReference;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Group implements Serializable{

    Group parentGroup;
    String groupName;


    public Group(){}
    public Group(String groupName) {
        this.groupName = groupName;
    }
    public Group(String groupName,Group parentGroup) {
        this.groupName = groupName;
        this.parentGroup = parentGroup;
    }
    public String getGroupDbPathString(){
        return getGroupDbPath().toString();
    }
    public String getGroupStoragePathString(){
        return getGroupStoragePath().toString();
    }
    public DatabaseReference getGroupDbPath(){
        if(parentGroup==null)return DAOGroups.getInstance().getDbGroup().child(groupName);
        return parentGroup.getGroupDbPath(true).child(groupName);
    }
    private DatabaseReference getGroupDbPath(boolean recursive){
        if(parentGroup==null)return DAOGroups.getInstance().getDbGroup().child(groupName).child("children");
        return parentGroup.getGroupDbPath(true).child(groupName).child("children");
    }
    public StorageReference getGroupStoragePath(){
        if(parentGroup==null)return DAOFile.getInstance().getStorageGroup().child(groupName);
        return parentGroup.getGroupStoragePath(true).child(groupName);
    }
    private StorageReference getGroupStoragePath(boolean recursive){
        if(parentGroup==null)return DAOFile.getInstance().getStorageGroup().child(groupName).child("children");
        return parentGroup.getGroupStoragePath(true).child(groupName).child("children");
    }
    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Map<String, Object> toMap() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("groupName", groupName);

        // Serialize the Group object using its own toMap() method
        if (parentGroup != null) {
            result.put("parentGroup", parentGroup.toMap());
        }
        return result;
    }
    public static Group fromMap(Map<String, Object> map) {
        String groupName = (String) map.get("groupName");
        Group parentGroup = null;

        Map<String, Object> parentMap = (Map<String, Object>) map.get("parentGroup");
        if (parentMap != null) {
            parentGroup = Group.fromMap(parentMap);
        }
        return new Group(groupName,parentGroup);
    }
    public enum GroupRole{
        Editor,
        Viewer
    }

}

