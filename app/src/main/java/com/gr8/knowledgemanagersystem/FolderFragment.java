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
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.gr8.knowledgemanagersystem.adapter.FileAdapter;
import com.gr8.knowledgemanagersystem.adapter.FolderAdapter;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;
import com.gr8.knowledgemanagersystem.dialog.RenameDialog;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;
import com.gr8.knowledgemanagersystem.tools.OnCallBacks;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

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
    Button btnOpenFolder,btnSearch;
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
    TextInputLayout popFile_inputLayout;
    Button popFile_btnUpload, popFile_btnCancel;

    //
    //GroupDialog Variables
    AlertDialog.Builder dialogBuilder;
    AlertDialog groupDialog;
    EditText popGroup_inputGroupName;
    TextInputLayout popGroup_inputLayout;
    Button popGroup_btnCreateGroup, popGroup_btnCancel;
    //
    //Delete Dialog
    AlertDialog dialogDelete;
    Button popDelete_btnConfirmDelete;
    Button popDelete_btnCancelDelete;
    //
    //
    ProgressBar progressBar;
    boolean isLoading = false;
    boolean isEmpty = true;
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
    ActivityResultLauncher<Intent> moveActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Intent data = result.getData();
                        if(data!=null){
                            Group newGroup =(Group) data.getSerializableExtra("group");
                            String message = (String) data.getStringExtra("message");
                            ChangeContent(newGroup);
                            CreateToast(message);
                        }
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
        btnSearch = this.findViewById(R.id.btnSearch);
        txtEmpty = this.findViewById(R.id.txtEmpty);
        progressBar = this.findViewById(R.id.progressBar);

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
        GonnaLoad(false);

        currentGroup = (Group)getIntent().getSerializableExtra("group");
        if (currentGroup!= null) {
            folderName = currentGroup.getGroupName();
            txtFolderName.setText(folderName);
        }

        ChangeContent(currentGroup);

        ConcatAdapter concatAdapter = new ConcatAdapter(folderAdapter,fileAdapter);
        recyclerViewLayout.setAdapter(concatAdapter);

        btnOpenFolder.setOnClickListener(v->{
            showMenu(v);
        });
        btnSearch.setOnClickListener(v->{
            Intent intent = new Intent(getApplicationContext(), SearchFragment.class);
            intent.putExtra("group", (Serializable) currentGroup);
            startActivity(intent);
        });
    }
    @Override
    public void onBackPressed() {
        GoBack();
    }
    void GonnaLoad(boolean gonnaLoad){
        isLoading = gonnaLoad;
        if(gonnaLoad){
            progressBar.setVisibility(View.VISIBLE);
            return;
        }
        progressBar.setVisibility(View.INVISIBLE);
    }
    void ChangeContent(Group group){
        currentGroup = group;
        txtFolderName.setText(group.getGroupName());
        groupList.clear();
        fileList.clear();
        folderAdapter.notifyDataSetChanged();
        fileAdapter.notifyDataSetChanged();
        isEmpty=true;
        CheckContents();
    }
    void GoBack(){
        if(currentGroup.getParentGroup()==null){
            this.finish();
            return;
        }
        ChangeContent(currentGroup.getParentGroup());
    }
    public void CheckContents(){
        GonnaLoad(true);
        LoadAllFile();
        LoadAllFolder();
    }
    void CheckFolderEmpty(boolean empty){
        if(!isEmpty)return;
        if(!empty){
            txtEmpty.setVisibility(View.INVISIBLE);
            isEmpty=false;
        }
        else txtEmpty.setVisibility(View.VISIBLE);
    }

    public boolean isImage(File file) {
        String extension = file.getFileExtension();
        return extension.equals("jpg") || extension.equals("png") || extension.equals("gif") || extension.equals("bmp") || extension.equals("webp");
    }
    public boolean isPdf(File file){
        String extension = file.getFileExtension();
        return extension.equals("pdf");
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
                CheckFolderEmpty(fileList.isEmpty());
                GonnaLoad(false);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                GonnaLoad(false);
            }
        });
    }
    FileAdapter.RecyclerViewMethods getRecyclerFileMethods(){
        return new FileAdapter.RecyclerViewMethods() {
            @Override
            public void OnClick(View v, int position) {
                Intent intent;
                if(isImage(fileList.get(position))){
                    intent = new Intent(getApplicationContext(),ImageFragment.class);
                } else if(isPdf(fileList.get(position))) {
                    intent = new Intent(getApplicationContext(),PDFViewer.class);
                } else{
                    intent = new Intent(getApplicationContext(),FileFragment.class);
                }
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
                CheckFolderEmpty(groupList.isEmpty());
                GonnaLoad(false);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                GonnaLoad(false);
            }
        });
    }
    FolderAdapter.RecyclerViewMethods getRecyclerViewGroup(){
        return new FolderAdapter.RecyclerViewMethods() {
            @Override
            public void OnClick(View v, int position) {
                ChangeContent(groupList.get(position));
                /*Intent intent = new Intent(getApplicationContext(),FolderFragment.class);
                intent.putExtra("group", (Serializable) groupList.get(position));
                startActivity(intent);*/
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
                    case R.id.popupRename:
                        CreateFileRenameDialog(fileList.get(position));
                        return true;
                    case R.id.popupFileDelete:
                        CreateDeleteDialog(fileDelete(),position);
                        return true;
                    case R.id.popupMove:
                        OpenMoveRequest(fileList.get(position),true);
                        return true;
                    case R.id.popupCopy:
                        OpenMoveRequest(fileList.get(position),false);
                        return true;
                    default:
                        return false;
                }
            }
        });
        popup.inflate(R.menu.popup_file);
        popup.show();
    }
    void OpenMoveRequest(File file, boolean willMove){
        Intent intent = new Intent(getApplicationContext(), MoveFragment.class);
        intent.putExtra("group", (Serializable) currentGroup);
        intent.putExtra("file",(Serializable) file);
        intent.putExtra("willMove",willMove);
        moveActivityLauncher.launch(intent);
    }
    void CreateFileRenameDialog(File file){
        RenameDialog renameDialog = new RenameDialog(this);
        renameDialog.SetUpDialog(file.getFileName(), new RenameDialog.RenameActions() {
            @Override
            public void ButtonCancel() {
                renameDialog.dismiss();
            }
            @Override
            public void ButtonRename() {
                EditText inputName = renameDialog.inputName;
                String name = inputName.getText().toString();
                if(name.isEmpty()) {
                    inputName.setError("Should not be empty");
                    return;
                }
                if(name.equals(file.getFileName())){
                    renameDialog.dismiss();
                    return;
                }
                daoFile.RenameFile(file,name).addOnSuccessListener(unused -> {
                    renameDialog.dismiss();
                    CreateToast("File Renamed");
                    LoadAllFile();
                });
            }
        });
        renameDialog.show();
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
        if(isLoading)return;
        GonnaLoad(true);
        File file = fileList.get(position);
        daoFile.DeleteFile(file, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                CreateToast("File Deleted");
                GonnaLoad(false);
                CheckContents();
            }
            @Override
            public void OnFailure() {
                GonnaLoad(false);
            }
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
        if(isLoading)return;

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
                        popup.dismiss();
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
        popFile_inputLayout = filePopView.findViewById(R.id.inputLayout);
        popFile_btnCancel = filePopView.findViewById(R.id.btnCancel);
        popFile_btnUpload = filePopView.findViewById(R.id.btnUpload);

        popFile_inputFileName.setText(getFileNameFromUri(this,fileUri));
        popFile_btnCancel.setOnClickListener(v -> {
            fileDialog.hide();
            fileDialog.dismiss();
        });
        popFile_btnUpload.setOnClickListener(v -> {
            String input = popFile_inputFileName.getText().toString();
            if(input.isEmpty()){
                popFile_inputLayout.setError("File name cannot be Empty");
                return;
            }
            popFile_inputLayout.setError(null);
            UploadFile(fileUri,input);
            fileDialog.hide();
            fileDialog.dismiss();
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
        GonnaLoad(true);
        String fileExtension = getFileExtension(fileUri);
        File file = new File(fileName,fileExtension,mAuth.getCurrentUser().getEmail(),
                currentGroup.getGroupDbPathString(),currentGroup.getGroupStoragePathString());
        daoFile.uploadFile(fileUri, file, currentGroup, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                LoadAllFile();
                CreateToast("Upload Success");
            }
            @Override
            public void OnFailure() {
                CreateToast("Something went Wrong");
                GonnaLoad(false);
            }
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
        final View groupPopView = getLayoutInflater().inflate(R.layout.dialog_group_folder,null);

        popGroup_inputGroupName = groupPopView.findViewById(R.id.inputGroupName);
        popGroup_inputLayout = groupPopView.findViewById(R.id.inputLayout);
        popGroup_btnCancel = groupPopView.findViewById(R.id.btnCancel);
        popGroup_btnCreateGroup = groupPopView.findViewById(R.id.btnCreate);

        popGroup_btnCancel.setOnClickListener(v -> {
            groupDialog.hide();
            groupDialog.dismiss();
        });
        popGroup_btnCreateGroup.setOnClickListener(v -> {
            String input = popGroup_inputGroupName.getText().toString();
            if(input.isEmpty()){
                popGroup_inputLayout.setError("Group name cannot be empty");
                return;
            }
            popGroup_inputLayout.setError(null);
            CreateGroup(input);
            groupDialog.hide();
            groupDialog.dismiss();
        });
        dialogBuilder.setView(groupPopView);
        groupDialog = dialogBuilder.create();
        groupDialog.show();
    }
    boolean CheckStringValidation(String input){
        String regex = "[.$#\\[\\]/]";
        return !input.matches(".*" + regex + ".*");
    }

    void CreateGroup(String groupName){
        GonnaLoad(true);
        String owner = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        Group group = new Group(groupName,currentGroup,owner,null);
        daoGroups.createDB(group,currentGroup).addOnCompleteListener(task -> {
            CreateToast("Group created!");
            LoadAllFolder();
            GonnaLoad(false);
        }).addOnFailureListener(e -> {
            CreateToast(e.getMessage());
            GonnaLoad(false);
        });
    }
    void showFolderHold(View view, int position){
        PopupMenu popup = new PopupMenu(this,view);
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.popupRename:
                        CreateGroupRenameDialog(groupList.get(position));
                        return true;
                    case R.id.popupDelete:
                        CreateDeleteDialog(groupDelete(),position);
                        return true;
                    default:
                        return false;
                }
            }
        });
        popup.inflate(R.menu.popup_folder_fragment);
        popup.show();
    }
    void CreateGroupRenameDialog(Group group){
        RenameDialog renameDialog = new RenameDialog(this);
        renameDialog.SetUpDialog(group.getGroupName(), new RenameDialog.RenameActions() {
            @Override
            public void ButtonCancel() {
                renameDialog.dismiss();
            }
            @Override
            public void ButtonRename() {
                EditText inputName = renameDialog.inputName;
                String name = inputName.getText().toString();
                if(name.isEmpty()) {
                    inputName.setError("Should not be empty");
                    return;
                }
                if(name.equals(group.getGroupName())){
                    renameDialog.dismiss();
                    return;
                }
                daoGroups.RenameGroupName(group, name, new OnCallBacks() {
                    @Override
                    public void OnSuccess() {
                        renameDialog.dismiss();
                        CreateToast("Group Renamed");
                        LoadAllFolder();
                    }
                    @Override
                    public void OnFailure() {

                    }
                });
            }
        });
        renameDialog.show();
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
        if(isLoading)return;
        GonnaLoad(true);
        Group group = groupList.get(position);
        daoGroups.DeleteGroup(group, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                CreateToast("Successfully Deleted");
                CheckContents();
                GonnaLoad(false);
            }

            @Override
            public void OnFailure() {
                CreateToast("Something went wrong");
                GonnaLoad(false);
            }
        });
    }
    //
    void CreateToast(String text){
        Toast.makeText(FolderFragment.this,text,Toast.LENGTH_SHORT).show();

    }

}