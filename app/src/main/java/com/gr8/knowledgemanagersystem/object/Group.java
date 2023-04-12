package com.gr8.knowledgemanagersystem.object;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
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
    public DatabaseReference getGroupPath(){
        if(parentGroup==null)return DAOGroups.getInstance().getDbGroup().child(groupName);
        return parentGroup.getGroupPath(true).child(groupName);
    }
    private DatabaseReference getGroupPath(boolean recursive){
        if(parentGroup==null)return DAOGroups.getInstance().getDbGroup().child(groupName).child("children");
        return parentGroup.getGroupPath(true).child(groupName).child("children");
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

