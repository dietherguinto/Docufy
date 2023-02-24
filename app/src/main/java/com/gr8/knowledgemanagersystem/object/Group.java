package com.gr8.knowledgemanagersystem.object;

public class Group {

    String groupName;

    public Group(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }


    public enum GroupRole{
        Editor,
        Viewer
    }

}

