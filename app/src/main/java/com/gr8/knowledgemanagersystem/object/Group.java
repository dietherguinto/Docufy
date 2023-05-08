package com.gr8.knowledgemanagersystem.object;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.storage.StorageReference;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Group implements Serializable{

    Group parentGroup;
    String keyName;
    String groupName;
    String ownerEmail;

    boolean allAccess = true;

    List<String> emailList = new ArrayList<>();

    public Group(){}
    public Group(String groupName) {
        this.groupName = groupName;
    }
    public Group(String groupName,Group parentGroup,String ownerEmail, List<String>emailList) {
        this.groupName = groupName;
        this.parentGroup = parentGroup;
        this.ownerEmail = ownerEmail;
        this.emailList = emailList;
    }
    public String getGroupDbPathString(){
        return getGroupDbPath().toString();
    }
    public String getGroupStoragePathString(){
        return getGroupStoragePath().toString();
    }
    public DatabaseReference getGroupDbPath(){
        if(parentGroup==null)return DAOGroups.getInstance().getDbGroup().child(getKeyName());
        return parentGroup.getGroupDbPath(true).child(getKeyName());
    }
    private DatabaseReference getGroupDbPath(boolean recursive){
        if(parentGroup==null)return DAOGroups.getInstance().getDbGroup().child(getKeyName()).child("children");
        return parentGroup.getGroupDbPath(true).child(getKeyName()).child("children");
    }
    public StorageReference getGroupStoragePath(){
        if(parentGroup==null)return DAOFile.getInstance().getStorageGroup().child(getKeyName());
        return parentGroup.getGroupStoragePath(true).child(getKeyName());
    }
    private StorageReference getGroupStoragePath(boolean recursive){
        if(parentGroup==null)return DAOFile.getInstance().getStorageGroup().child(getKeyName()).child("children");
        return parentGroup.getGroupStoragePath(true).child(getKeyName()).child("children");
    }
    public String getGroupName() {
        return groupName;
    }
    public void setAllAccess(boolean allAccess){
        this.allAccess = allAccess;
    }
    public void setEmailList(List<String> emailList){
        this.emailList = emailList;
    }
    public String getOwnerEmail(){
        return ownerEmail;
    }

    public Group getParentGroup() {
        return parentGroup;
    }

    public boolean canBeAccessed(String email){
        if(allAccess)return true;
        if(ownerEmail.matches(email))return true;
        if(emailList==null)return false;
        return emailList.contains(email);
    }

    public void setKeyName(String keyName) {
        this.keyName = keyName;
    }

    public String getKeyName() {
        return keyName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Map<String, Object> toMap() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("groupName", groupName);
        result.put("keyName",keyName);
        result.put("ownerEmail",ownerEmail);
        result.put("emailList", emailList);
        result.put("groupAccessAll",allAccess);

        // Serialize the Group object using its own toMap() method
        if (parentGroup != null) {
            result.put("parentGroup", parentGroup.toMap());
        }
        return result;
    }
    public static Group fromMap(Map<String, Object> map) {
        String groupName = (String) map.get("groupName");
        Group parentGroup = null;
        String ownerEmail = (String) map.get("ownerEmail");
        String keyName = (String) map.get("keyName");
        List<String> emailList = (List<String>) map.get("emailList");
        boolean accessAll = (boolean) map.get("groupAccessAll");

        Map<String, Object> parentMap = (Map<String, Object>) map.get("parentGroup");
        if (parentMap != null) {
            parentGroup = Group.fromMap(parentMap);
        }
        Group group = new Group(groupName,parentGroup,ownerEmail,emailList);
        group.setAllAccess(accessAll);
        group.setKeyName(keyName);
        return group;
    }
    public List<String> getEmailList(){
        return emailList;
    }
    public boolean isOwner(String email){
        return ownerEmail.matches(email);
    }
    public boolean getAccess(){
        return allAccess;
    }
    public enum GroupRole{
        Editor,
        Viewer
    }

}

