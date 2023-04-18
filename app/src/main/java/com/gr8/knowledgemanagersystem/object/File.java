package com.gr8.knowledgemanagersystem.object;

import java.io.Serializable;

public class File implements Serializable {

    String fileName;
    String uploadUser;

    String parentGroupDBPath;
    String parentGroupStoragePath;
    //Group parentGroup;


    public File(){}
    public File(String fileName, String uploadUser, Group parentGroup) {
        this.fileName = fileName;
        this.uploadUser = uploadUser;
       // this.parentGroup=parentGroup;
    }
    public File(String fileName, String uploadUser,String parentGroupDBPath,String parentGroupStoragePath) {
        this.fileName = fileName;
        this.uploadUser = uploadUser;
        this.parentGroupDBPath = parentGroupDBPath;
        this.parentGroupStoragePath = parentGroupStoragePath;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getUploadUser() {
        return uploadUser;
    }

    public String getParentGroupDBPath(){return parentGroupDBPath;}
    public String getParentGroupStoragePath(){return parentGroupStoragePath;}

/*    public void setParentGroup(Group parentGroup){
        this.parentGroup = parentGroup;
    }
    public Group getParentGroup(){return parentGroup;}*/
}
