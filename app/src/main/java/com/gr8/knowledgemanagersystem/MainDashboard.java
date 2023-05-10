package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.gr8.knowledgemanagersystem.adapter.EmailAdapter;
import com.gr8.knowledgemanagersystem.adapter.GroupAdapter;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;
import com.gr8.knowledgemanagersystem.dialog.RenameDialog;
import com.gr8.knowledgemanagersystem.object.Group;
import com.gr8.knowledgemanagersystem.tools.OnCallBacks;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class MainDashboard extends AppCompatActivity {
    FirebaseAuth mAuth;
    FirebaseDatabase db;
    DatabaseReference dbGroup;
    FirebaseStorage storage;

    DAOGroups daoGroups;
    DAOFile daoFile;
    TextView txtName;
    ImageButton btnSignOut;
    FloatingActionButton btnAddGroup, btnSearch;
    ProgressBar progressBar;

    AlertDialog.Builder dialogBuilder;
    //GroupDialog
    AlertDialog groupDialog;
    EditText pop_inputGroupName, pop_inputEmailAdd;
    TextInputLayout pop_inputLayout, pop_layoutEmailAdd;
    Button pop_btnCreateGroup, pop_btnCancel;
    ImageButton pop_btnEmailAdd;

    AlertDialog shareDialog;
    TextView pop_shareGroupName;
    EditText pop_shareOwner;
    Button pop_shareApplyGroup, pop_shareCancel;

    RecyclerView pop_emailListRecycler;
    RelativeLayout pop_layoutParentEmailAdd;
    String[] pop_dropDownChoice = {"Can be Access by All","Restricted"};
    AutoCompleteTextView pop_autoCompleteDropDown;
    ArrayAdapter<String> pop_dropDownAdapter;
    List<String> emailList = new ArrayList<>();
    EmailAdapter emailAdapter;
    boolean groupAccessAll = true;


    //Delete Dialog
    AlertDialog dialogDelete;
    Button popDelete_btnConfirmDelete;
    Button popDelete_btnCancelDelete;

    //
    RecyclerView recyclerView;
    GroupAdapter groupAdapter;
    ArrayList<Group> groupList;

    String groupName;
    boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_dashboard);
        getSupportActionBar().hide();

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseDatabase.getInstance();
        storage = FirebaseStorage.getInstance();

        daoGroups = DAOGroups.getInstance();
        daoFile = DAOFile.getInstance();

        btnAddGroup = this.findViewById(R.id.btnAdd);
        btnSearch= this.findViewById(R.id.btnSearch);
        btnSignOut = this.findViewById(R.id.btnSignOut);
        progressBar = this.findViewById(R.id.progressBar);


        recyclerView = this.findViewById(R.id.layoutRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        groupList = new ArrayList<>();
        groupAdapter = new GroupAdapter(this,groupList, getRecyclerViewMethod());
        recyclerView.setAdapter(groupAdapter);
        GonnaLoad(false);
        LoadAllGroup();

        btnAddGroup.setOnClickListener(v -> {
            CreateGroupDialog();
        });
        btnSignOut.setOnClickListener(v -> {
            RestartApplication();
        });
        btnSearch.setOnClickListener(v -> {
            SearchFunction();
        });
    }
    void SearchFunction(){
        Intent intent = new Intent(getApplicationContext(), SearchFragment.class);
        startActivity(intent);
    }
    boolean CheckStringValidation(String input){
        String regex = "[.$#\\[\\]/]";
        return !input.matches(".*" + regex + ".*");
    }
    void RestartApplication(){
        mAuth.signOut();
        Intent intent = new Intent(getApplicationContext(), LogIn.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
    void CreateGroup(String groupName){
        GonnaLoad(true);
        String owner = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        Group group = new Group(groupName,null,owner,emailList);
        group.setAllAccess(groupAccessAll);
        daoGroups.createDB(group).addOnCompleteListener(task -> {
            CreateToast("Group created!");
            LoadAllGroup();
        }).addOnFailureListener(e -> {
            GonnaLoad(false);
           CreateToast(e.getMessage());
        });
    }

    void LoadAllGroup(){
        daoGroups.getDbGroup().addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groupList.clear();
                for(DataSnapshot data : snapshot.getChildren()){
                    Group group = Group.fromMap((HashMap<String, Object>)data.getValue());
                    if(group.canBeAccessed(mAuth.getCurrentUser().getEmail())) groupList.add(group);
                }
                groupAdapter.notifyDataSetChanged();
                GonnaLoad(false);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                GonnaLoad(false);
            }
        });

    }
    void CreateGroupDialog(){
        if(isLoading)return;

        dialogBuilder = new AlertDialog.Builder(this);
        final View groupPopView = getLayoutInflater().inflate(R.layout.dialog_group,null);

        emailList.clear();
        pop_inputGroupName = groupPopView.findViewById(R.id.inputGroupName);
        pop_inputLayout = groupPopView.findViewById(R.id.inputLayout);
        pop_btnCancel = groupPopView.findViewById(R.id.btnCancel);
        pop_btnCreateGroup = groupPopView.findViewById(R.id.btnCreate);

        pop_emailListRecycler = groupPopView.findViewById(R.id.layoutRecyclerEmail);
        pop_emailListRecycler.setLayoutManager(new LinearLayoutManager(this));
        emailAdapter = new EmailAdapter(emailList,this,getRecyclerViewMethodsEmail());
        pop_emailListRecycler.setAdapter(emailAdapter);


        pop_layoutParentEmailAdd = groupPopView.findViewById(R.id.layoutParentEmailAdd);
        pop_btnEmailAdd = groupPopView.findViewById(R.id.btnEmailRemove);
        pop_inputEmailAdd = groupPopView.findViewById(R.id.inputEmailAdd);
        pop_layoutEmailAdd = groupPopView.findViewById(R.id.layoutEmailAdd);

        pop_autoCompleteDropDown = groupPopView.findViewById(R.id.inputDropdown);
        pop_dropDownAdapter = new ArrayAdapter<String>(this,R.layout.item_dropdown,pop_dropDownChoice);

        pop_autoCompleteDropDown.setText(pop_dropDownChoice[0]);
        groupAccessAll = true;

        pop_autoCompleteDropDown.setAdapter(pop_dropDownAdapter);
        pop_autoCompleteDropDown.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String item = parent.getItemAtPosition(position).toString();
                switch (item){
                    case "Can be Access by All":
                        HidePopUpRestricted(true);
                        groupAccessAll = true;
                        break;
                    case "Restricted":
                        HidePopUpRestricted(false);
                        groupAccessAll = false;
                        break;
                    default:
                        break;
                }
            }
        });

        pop_btnEmailAdd.setOnClickListener(v -> {
            String input = pop_inputEmailAdd.getText().toString();
            if(isEmailValid(input)){
                pop_layoutEmailAdd.setError(null);
                emailList.add(input);
                emailAdapter.notifyDataSetChanged();
                pop_inputEmailAdd.setText(null);
                return;
            }
            pop_layoutEmailAdd.setError("Input must be email");
        });

        pop_btnCancel.setOnClickListener(v -> {
            groupDialog.hide();
        });
        pop_btnCreateGroup.setOnClickListener(v -> {
            String input = pop_inputGroupName.getText().toString();
            if(input.isEmpty()){
                pop_inputLayout.setError("Group name cannot be empty");
                return;
            }
            if(!CheckStringValidation(input)){
                pop_inputLayout.setError("Group name cannot contain \".$#\\[\\]/\" characters");
                return;
            }
            pop_inputLayout.setError(null);
            CreateGroup(input);
            groupDialog.hide();
            groupDialog.dismiss();
        });
        dialogBuilder.setView(groupPopView);
        groupDialog = dialogBuilder.create();
        groupDialog.show();
    }
    void CreateShareDialog(int position){
        if(isLoading)return;

        Group group = groupList.get(position);
        boolean isOwner = group.isOwner(mAuth.getCurrentUser().getEmail());

        dialogBuilder = new AlertDialog.Builder(this);
        final View groupPopView = getLayoutInflater().inflate(R.layout.dialog_group_share,null);

        emailList.clear();

        if(group.getEmailList()!=null){
        for(String email: group.getEmailList()){
            emailList.add(email);
        }}

        pop_shareGroupName = groupPopView.findViewById(R.id.txtGroupName);
        pop_shareCancel = groupPopView.findViewById(R.id.btnCancel);
        pop_shareApplyGroup = groupPopView.findViewById(R.id.btnApply);
        pop_shareOwner = groupPopView.findViewById(R.id.inputOwner);

        pop_emailListRecycler = groupPopView.findViewById(R.id.layoutRecyclerEmail);
        pop_emailListRecycler.setLayoutManager(new LinearLayoutManager(this));

        emailAdapter = new EmailAdapter(emailList,this,getRecyclerViewMethodsEmail(isOwner));
        pop_emailListRecycler.setAdapter(emailAdapter);

        pop_layoutParentEmailAdd = groupPopView.findViewById(R.id.layoutParentEmailAdd);
        pop_btnEmailAdd = groupPopView.findViewById(R.id.btnEmailRemove);
        pop_inputEmailAdd = groupPopView.findViewById(R.id.inputEmailAdd);
        pop_layoutEmailAdd = groupPopView.findViewById(R.id.layoutEmailAdd);

        pop_autoCompleteDropDown = groupPopView.findViewById(R.id.inputDropdown);
        pop_dropDownAdapter = new ArrayAdapter<String>(this,R.layout.item_dropdown,pop_dropDownChoice);

        pop_shareGroupName.setText(group.getGroupName());
        pop_shareOwner.setText(group.getOwnerEmail());
        pop_shareOwner.setTextColor(ContextCompat.getColor(this, R.color.black));

        //Setup Dropdown
        groupAccessAll = group.getAccess();
        if(groupAccessAll){
            pop_autoCompleteDropDown.setText(pop_dropDownChoice[0]);
            HidePopUpRestricted(true);
        }else{
            pop_autoCompleteDropDown.setText(pop_dropDownChoice[1]);
            HidePopUpRestricted(false);
        }

        pop_autoCompleteDropDown.setAdapter(pop_dropDownAdapter);
        pop_autoCompleteDropDown.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String item = parent.getItemAtPosition(position).toString();
                switch (item){
                    case "Can be Access by All":
                        HidePopUpRestricted(true);
                        groupAccessAll = true;
                        break;
                    case "Restricted":
                        HidePopUpRestricted(false);
                        groupAccessAll = false;
                        break;
                    default:
                        break;
                }
            }
        });
        if(!isOwner){
            pop_autoCompleteDropDown.setEnabled(false);
            pop_layoutParentEmailAdd.setVisibility(View.GONE);
            pop_shareApplyGroup.setVisibility(View.GONE);
        }

        pop_btnEmailAdd.setOnClickListener(v -> {
            String input = pop_inputEmailAdd.getText().toString();
            if(isEmailValid(input)){
                pop_layoutEmailAdd.setError(null);
                emailList.add(input);
                emailAdapter.notifyDataSetChanged();
                pop_inputEmailAdd.setText(null);
                return;
            }
            pop_layoutEmailAdd.setError("Input must be email");
        });

        pop_shareCancel.setOnClickListener(v -> {
            if(isLoading)return;
            shareDialog.hide();
        });
        pop_shareApplyGroup.setOnClickListener(v -> {
            if(isLoading)return;
            GonnaLoad(true);
            group.setAllAccess(groupAccessAll);
            group.setEmailList(emailList);
            daoGroups.updateShareAccess(group).addOnSuccessListener(new OnSuccessListener<Void>() {
                @Override
                public void onSuccess(Void unused) {
                    GonnaLoad(false);
                    CreateToast("Updated Successfully");
                    shareDialog.hide();
                    shareDialog.dismiss();
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    GonnaLoad(false);
                    CreateToast("Something went wrong");
                }
            });

        });
        dialogBuilder.setView(groupPopView);
        shareDialog = dialogBuilder.create();
        shareDialog.show();
    }
    public static boolean isEmailValid(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }
    EmailAdapter.RecyclerViewMethods getRecyclerViewMethodsEmail(){
        return new EmailAdapter.RecyclerViewMethods(){
            @Override
            public void OnClick(View v, int position) {
                emailList.remove(position);
                emailAdapter.notifyDataSetChanged();
            }
        };
    }
    EmailAdapter.RecyclerViewMethods getRecyclerViewMethodsEmail(boolean isOwner){
        if(!isOwner)return null;
        return new EmailAdapter.RecyclerViewMethods(){
            @Override
            public void OnClick(View v, int position) {
                emailList.remove(position);
                emailAdapter.notifyDataSetChanged();
            }
        };
    }
    void HidePopUpRestricted(boolean hide){
        if(hide){
            pop_layoutParentEmailAdd.setVisibility(View.GONE);
            pop_emailListRecycler.setVisibility(View.GONE);
            return;
        }
        pop_layoutParentEmailAdd.setVisibility(View.VISIBLE);
        pop_emailListRecycler.setVisibility(View.VISIBLE);
    }
    GroupAdapter.RecyclerViewMethods getRecyclerViewMethod(){
        return new GroupAdapter.RecyclerViewMethods() {
            @Override
            public void OnClick(View v, int position) {
                Intent intent = new Intent(getApplicationContext(),FolderFragment.class);
                intent.putExtra("group", (Serializable) groupList.get(position));
                startActivity(intent);
            }

            @Override
            public void OnHold(View v, int position) {
                showFolderHold(v,position);
            }
        };
    }
    void showFolderHold(View view, int position){
        PopupMenu popup = new PopupMenu(this,view);
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                switch (item.getItemId()){
                    case R.id.popupFolderShare:
                        CreateShareDialog(position);
                        return true;
                    case R.id.popupFolderDelete:
                        if(!groupList.get(position).isOwner(mAuth.getCurrentUser().getEmail())){
                            CreateToast("You don't have authority for deletion");
                            return false;
                        }
                        CreateDeleteDialog(groupDelete(),position);
                        return true;
                    case R.id.popupRename:
                        CreateGroupRenameDialog(groupList.get(position));
                        return true;
                    default:
                        return false;
                }
            }
        });
        popup.inflate(R.menu.popup_folder);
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
                        LoadAllGroup();
                    }
                    @Override
                    public void OnFailure() {

                    }
                });
            }
        });
        renameDialog.show();
    }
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
            dialogDelete.dismiss();
        });
        popDelete_btnConfirmDelete.setOnClickListener(v -> {
            deleteInterface.DeleteValue(position);
            dialogDelete.hide();
            dialogDelete.dismiss();
        });
    }
    interface DeleteInterface{
        void DeleteValue(int position);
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
                LoadAllGroup();
                GonnaLoad(false);
            }

            @Override
            public void OnFailure() {
                CreateToast("Something went wrong");
                GonnaLoad(false);
            }
        });
    }
    void GonnaLoad(boolean gonnaLoad){
        isLoading = gonnaLoad;
        if(gonnaLoad){
            progressBar.setVisibility(View.VISIBLE);
            return;
        }
        progressBar.setVisibility(View.INVISIBLE);
    }
    void CreateToast(String text){
        Toast.makeText(MainDashboard.this,text,Toast.LENGTH_SHORT).show();

    }

}