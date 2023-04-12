package com.gr8.knowledgemanagersystem.manager;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Debug;
import android.webkit.MimeTypeMap;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.gr8.knowledgemanagersystem.MainDashboard;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;

public class UploadManager {

    ActivityResultLauncher<Intent> uploadActivityLauncher;
    DAOFile daoFile;
    DAOGroups daoGroups;

    FirebaseAuth mAuth;

    Uri fileUri;

    private static UploadManager instance;

    private UploadManager(){
        daoFile = DAOFile.getInstance();
        daoGroups = DAOGroups.getInstance();
        mAuth = FirebaseAuth.getInstance();
    }

    public ActivityResultLauncher<Intent> getUploadActivityLauncher( AppCompatActivity activity,String groupName, String fileName){
        return activity.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {

                            Intent data = result.getData();
                            fileUri = data.getData();
                            Group group = new Group(groupName);

                            daoFile.uploadFileStorage(fileUri,getFileExtension(fileUri,activity),fileName,group)
                                    .addOnCompleteListener(task -> {

                                        File file = new File(fileName,mAuth.getCurrentUser().getEmail());
                                        daoFile.uploadFileDB(file,group).addOnCompleteListener(task1 -> {
                                            CreateToast(activity,"Upload Success");
                                        });
                                    }).addOnFailureListener(exception -> {
                                        CreateToast(activity,exception.getMessage());
                                    });

                        }
                    }
                });
    }

    public static UploadManager getInstance(){
        if(UploadManager.instance == null){
            UploadManager.instance = new UploadManager();
        }
        return UploadManager.instance;
    }
    private String getFileExtension(Uri uriFile, AppCompatActivity activity){
        ContentResolver contentResolver = activity.getContentResolver();
        MimeTypeMap mime = MimeTypeMap.getSingleton();
        return mime.getExtensionFromMimeType(contentResolver.getType(uriFile));
    }
    void CreateToast(AppCompatActivity activity,String text){
        Toast.makeText(activity.getApplicationContext(),text,Toast.LENGTH_SHORT).show();

    }
}
