package com.gr8.knowledgemanagersystem.object;

import java.io.Serializable;

public class File implements Serializable {

    String keyName;
    String fileName;
    String fileExtension;
    String uploadUser;

    String parentGroupDBPath;
    String parentGroupStoragePath;
    //Group parentGroup;


    public File(){}

    public File(String fileName, String fileExtension, String uploadUser,String parentGroupDBPath,String parentGroupStoragePath) {
        this.fileName = fileName;
        this.fileExtension = fileExtension;
        this.uploadUser = uploadUser;
        this.parentGroupDBPath = parentGroupDBPath;
        this.parentGroupStoragePath = parentGroupStoragePath;
    }
    public String getFileFullName(){
        return fileName+"."+fileExtension;
    }

    public String getFileName() {
        return fileName;
    }
    public String getFileExtension(){return fileExtension;}

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public void setKeyName(String keyName){this.keyName = keyName;}
    public String getKeyName(){return keyName;}

    public String getUploadUser() {
        return uploadUser;
    }

    public String getParentGroupDBPath(){return parentGroupDBPath;}

    public void setParentGroupDBPath(String parentGroupDBPath) {
        this.parentGroupDBPath = parentGroupDBPath;
    }

    public String getParentGroupStoragePath(){return parentGroupStoragePath;}

    public void setParentGroupStoragePath(String parentGroupStoragePath) {
        this.parentGroupStoragePath = parentGroupStoragePath;
    }
    /*    public void setParentGroup(Group parentGroup){
        this.parentGroup = parentGroup;
    }
    public Group getParentGroup(){return parentGroup;}*/
}
