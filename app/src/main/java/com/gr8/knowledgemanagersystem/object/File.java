package com.gr8.knowledgemanagersystem.object;

public class File {

    String fileName;
    String uploadUser;

    public File(){}
    public File(String fileName, String uploadUser) {
        this.fileName = fileName;
        this.uploadUser = uploadUser;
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

    public void setUploadUser(String uploadUser) {
        this.uploadUser = uploadUser;
    }
}
