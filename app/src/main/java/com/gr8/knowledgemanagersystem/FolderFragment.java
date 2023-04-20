package com.gr8.knowledgemanagersystem;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.StorageException;
import com.gr8.knowledgemanagersystem.adapter.FileAdapter;
import com.gr8.knowledgemanagersystem.adapter.FolderAdapter;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class FolderFragment extends AppCompatActivity{

    //Singletons
    DAOGroups daoGroups;
    DAOFile daoFile;
    FirebaseAuth mAuth;
    //
    //Class properties
    Group currentGroup;
    String folderName;
    TextView txtFolderName,txtEmpty;
    Button btnOpenFolder;
    //
    //Recyclerview File Variables
    FileAdapter fileAdapter;
    ArrayList<File> fileList;
    //
    // Recyclerview Group Variables
    RecyclerView recyclerViewLayout;
    FolderAdapter folderAdapter;
    ArrayList<Group> groupList;
    //
    //File Upload Variables
    AlertDialog fileDialog;
    EditText popFile_inputFileName;
    Button popFile_btnUpload, popFile_btnCancel;

    //
    //GroupDialog Variables
    AlertDialog.Builder dialogBuilder;
    AlertDialog groupDialog;
    EditText popGroup_inputGroupName;
    Button popGroup_btnCreateGroup, popGroup_btnCancel;
    //
    //Delete Dialog
    AlertDialog dialogDelete;
    Button popDelete_btnConfirmDelete;
    Button popDelete_btnCancelDelete;
    //
    //ActivityResultLauncher
    private final ActivityResultLauncher<Intent> fileFragmentLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            CheckContents();
                        }
                    });
    ActivityResultLauncher<Intent> uploadActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {

                        Intent data = result.getData();
                        Uri fileUri = data.getData();
                        CreateFileDialog(fileUri);
                    }
                }
            });
    //

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folder_fragment);
        getSupportActionBar().hide();

        txtFolderName = this.findViewById(R.id.txtFolderName);
        btnOpenFolder = this.findViewById(R.id.btnOptions);
        txtEmpty = this.findViewById(R.id.txtEmpty);

        recyclerViewLayout = this.findViewById(R.id.layoutRecyclerView);
        recyclerViewLayout.setLayoutManager(new LinearLayoutManager(this));

        //RecyclerFile
        fileList = new ArrayList<>();
        fileAdapter = new FileAdapter(fileList,this,getRecyclerFileMethods());
        //RecyclerGroup
        groupList = new ArrayList<>();
        folderAdapter = new FolderAdapter(this,groupList,getRecyclerViewGroup());

        mAuth = FirebaseAuth.getInstance();
        daoGroups = DAOGroups.getInstance();
        daoFile = DAOFile.getInstance();

        currentGroup = (Group)getIntent().getSerializableExtra("group");
        if (currentGroup!= null) {
            folderName = currentGroup.getGroupName();
            txtFolderName.setText(folderName);
        }

        CheckContents();

        ConcatAdapter concatAdapter = new ConcatAdapter(folderAdapter,fileAdapter);
        recyclerViewLayout.setAdapter(concatAdapter);

        btnOpenFolder.setOnClickListener(v->{
            showMenu(v);
        });

    }


    public void CheckContents(){
        LoadAllFile();
        LoadAllFolder();
        CheckFolderEmpty();
    }
    //Recyclerview File Methods
    void LoadAllFile(){
        currentGroup.getGroupDbPath().child("files").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                fileList.clear();
                for(DataSnapshot childSnapshot:snapshot.getChildren()){
                    File file = childSnapshot.getValue(File.class);
                    fileList.add(file);
                }
                fileAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
    FileAdapter.RecyclerViewMethods getRecyclerFileMethods(){
        return new FileAdapter.RecyclerViewMethods() {
            @Override
            public void OnClick(View v, int position) {
                Intent intent = new Intent(getApplicationContext(),FileFragment.class);
                intent.putExtra("file",(Serializable) fileList.get(position));
                fileFragmentLauncher.launch(intent);
            }
            @Override
            public void OnHold(View v, int position){
                showFileHold(v,position);
            }
        };
    }
    //
    //Recyclerview Group Methods
    void LoadAllFolder(){
        currentGroup.getGroupDbPath().child("children").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groupList.clear();
                for(DataSnapshot childSnapShot : snapshot.getChildren()){
                    Group group = Group.fromMap((HashMap<String, Object>)childSnapShot.getValue());
                    groupList.add(group);
                }
                folderAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
    FolderAdapter.RecyclerViewMethods getRecyclerViewGroup(){
        return new FolderAdapter.RecyclerViewMethods() {
            @Override
            public void OnClick(View v, int position) {
                Intent intent = new Intent(getApplicationContext(),FolderFragment.class);
                intent.putExtra("group", (Serializable) groupList.get(position));
                startActivity(intent);
            }

            @Override
            public void OnHold(View v, int position) {
                showFolderHold(v, position);
            }
        };
    }
    void showFileHold(View view, int position){
        PopupMenu popup = new PopupMenu(this,view);
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.popupFileMove:

                        return true;
                    case R.id.popupFileDelete:
                        CreateDeleteDialog(fileDelete(),position);
                        return true;
                    default:
                        return false;
                }
            }
        });
        popup.inflate(R.menu.popup_file);
        popup.show();
    }
    DeleteInterface fileDelete(){
        return new DeleteInterface() {
            @Override
            public void DeleteValue(int position) {
                DeleteFile(position);
            }
        };
    }
    void DeleteFile(int position){
        File file = fileList.get(position);
        daoFile.deleteFileStorage(file).addOnCompleteListener(
                task -> {
                        daoFile.deleteFileDB(file).addOnCompleteListener(task1 -> {
                            CreateToast("File Deleted");
                            CheckContents();
                        });
                }
        ).addOnFailureListener(e -> {
            if(e instanceof StorageException && ((StorageException) e).getErrorCode() != StorageException.ERROR_OBJECT_NOT_FOUND)
            CreateToast("Something went wrong");
        });
    }
    //
    //Delete Properties
    void CreateDeleteDialog(DeleteInterface deleteInterface, int position){
        dialogBuilder = new AlertDialog.Builder(this);
        final View filePopView = getLayoutInflater().inflate(R.layout.dialog_delete_confirmation,null);

        popDelete_btnConfirmDelete = filePopView.findViewById(R.id.btnConfirm);
        popDelete_btnCancelDelete = filePopView.findViewById(R.id.btnCancel);

        dialogBuilder.setView(filePopView);
        dialogDelete = dialogBuilder.create();
        dialogDelete.show();
        popDelete_btnCancelDelete.setOnClickListener(v -> {
            dialogDelete.hide();
        });
        popDelete_btnConfirmDelete.setOnClickListener(v -> {
            deleteInterface.DeleteValue(position);
            dialogDelete.hide();
        });
    }
    interface DeleteInterface{
        void DeleteValue(int position);
    }
    //
    //Pop Up Menu
    void showMenu(View view){
        PopupMenu popup = new PopupMenu(this,view);
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.popupCreate:
                        CreateGroupDialog();
                        return true;
                    case R.id.popupUpload:
                        ChooseFile();
                        return true;
                    default:
                        return false;
                }
            }
        });
        popup.inflate(R.menu.popup_menu);
        popup.show();
    }

    //
    //File Upload Methods
    void CreateFileDialog(Uri fileUri){
        dialogBuilder = new AlertDialog.Builder(this);
        final View filePopView = getLayoutInflater().inflate(R.layout.dialog_file,null);

        popFile_inputFileName = filePopView.findViewById(R.id.inputFileName);
        popFile_btnCancel = filePopView.findViewById(R.id.btnCancel);
        popFile_btnUpload = filePopView.findViewById(R.id.btnUpload);

        popFile_inputFileName.setText(getFileNameFromUri(this,fileUri));
        popFile_btnCancel.setOnClickListener(v -> {
            fileDialog.hide();
        });
        popFile_btnUpload.setOnClickListener(v -> {
            UploadFile(fileUri,popFile_inputFileName.getText().toString());
            fileDialog.hide();
        });
        dialogBuilder.setView(filePopView);
        fileDialog = dialogBuilder.create();
        fileDialog.show();
    }
    void ChooseFile(){
        Intent uploadIntent = new Intent();
        uploadIntent.setAction(Intent.ACTION_GET_CONTENT);

        // We will be redirected to choose file
        uploadIntent.setType("*/*");
        uploadActivityLauncher.launch(uploadIntent);
    }


    void UploadFile(Uri fileUri, String fileName){
        String fileExtension = getFileExtension(fileUri);
        daoFile.uploadFileStorage(fileUri,fileExtension,fileName,currentGroup)
                .addOnCompleteListener(task -> {

                    File file = new File(fileName,fileExtension,mAuth.getCurrentUser().getEmail(),
                            currentGroup.getGroupDbPathString(),currentGroup.getGroupStoragePathString());
                    daoFile.uploadFileDB(file,currentGroup).addOnCompleteListener(task1 -> {
                        LoadAllFile();
                        CreateToast("Upload Success");
                    });
                }).addOnFailureListener(exception -> {
                    CreateToast(exception.getMessage());
                });
    }
    private String getFileExtension(Uri uriFile){

        ContentResolver contentResolver = getContentResolver();
        MimeTypeMap mime = MimeTypeMap.getSingleton();
        return mime.getExtensionFromMimeType(contentResolver.getType(uriFile));
    }
    String getFileNameFromUri(Context context, Uri uri){
        DocumentFile file = DocumentFile.fromSingleUri(context, uri);
        String nameWithoutExtension = file.getName().replaceFirst("[.][^.]+$", "");
        return nameWithoutExtension;
    }
    //
    //Folder Creation Methods
    void CreateGroupDialog(){
        dialogBuilder = new AlertDialog.Builder(this);
        final View groupPopView = getLayoutInflater().inflate(R.layout.dialog_group,null);

        popGroup_inputGroupName = groupPopView.findViewById(R.id.inputGroupName);
        popGroup_btnCancel = groupPopView.findViewById(R.id.btnCancel);
        popGroup_btnCreateGroup = groupPopView.findViewById(R.id.btnCreate);

        popGroup_btnCancel.setOnClickListener(v -> {
            groupDialog.hide();
        });
        popGroup_btnCreateGroup.setOnClickListener(v -> {
            CreateGroup(popGroup_inputGroupName.getText().toString());
            groupDialog.hide();
        });
        dialogBuilder.setView(groupPopView);
        groupDialog = dialogBuilder.create();
        groupDialog.show();
    }
    void CreateGroup(String groupName){

        Group group = new Group(groupName,currentGroup);
        daoGroups.createDB(group,currentGroup).addOnCompleteListener(task -> {
            CreateToast("Group created!");
            LoadAllFolder();
        }).addOnFailureListener(e -> {
            CreateToast(e.getMessage());
        });
    }
    void showFolderHold(View view, int position){
        PopupMenu popup = new PopupMenu(this,view);
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.popupFileMove:

                        return true;
                    case R.id.popupFileDelete:
                        CreateDeleteDialog(groupDelete(),position);
                        return true;
                    default:
                        return false;
                }
            }
        });
        popup.inflate(R.menu.popup_file);
        popup.show();
    }
    DeleteInterface groupDelete(){
        return new DeleteInterface() {
            @Override
            public void DeleteValue(int position) {
                DeleteGroup(position);
            }
        };
    }
    void DeleteGroup(int position){
        Group group = groupList.get(position);
        daoGroups.deleteGroupStorage(group).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                daoGroups.deleteGroupDb(group).addOnCompleteListener(task1 -> {
                    CreateToast("Group Deleted");
                    CheckContents();
                });
            }
        }).addOnFailureListener(e -> CreateToast("Something went wrong"));
    }
    //
    void CreateToast(String text){
        Toast.makeText(FolderFragment.this,text,Toast.LENGTH_SHORT).show();

    }
    void CheckFolderEmpty(){
        if(!groupList.isEmpty()|!fileList.isEmpty()){
            txtEmpty.setVisibility(View.INVISIBLE);
        }
        else txtEmpty.setVisibility(View.VISIBLE);
    }

}