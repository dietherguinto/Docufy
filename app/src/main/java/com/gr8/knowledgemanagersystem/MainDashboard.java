package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import com.gr8.knowledgemanagersystem.object.Group;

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
    ImageButton btnAddGroup;
    ProgressBar progressBar;

    AlertDialog.Builder dialogBuilder;
    //GroupDialog
    AlertDialog groupDialog;
    EditText pop_inputGroupName, pop_inputEmailAdd;
    TextInputLayout pop_inputLayout, pop_layoutEmailAdd;
    Button pop_btnCreateGroup, pop_btnCancel;
    ImageButton pop_btnEmailAdd;

    RecyclerView pop_emailListRecycler;
    RelativeLayout pop_layoutParentEmailAdd;
    String[] pop_dropDownChoice = {"Can be Access by All","Restricted"};
    AutoCompleteTextView pop_autoCompleteDropDown;
    ArrayAdapter<String> pop_dropDownAdapter;
    List<String> emailList = new ArrayList<>();
    EmailAdapter emailAdapter;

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

    }
    boolean CheckStringValidation(String input){
        String regex = "[.$#\\[\\]/]";
        return !input.matches(".*" + regex + ".*");
    }
    void CreateGroup(String groupName){
        GonnaLoad(true);
        String owner = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        Group group = new Group(groupName,null,owner,null);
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

        pop_autoCompleteDropDown.setAdapter(pop_dropDownAdapter);
        pop_autoCompleteDropDown.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String item = parent.getItemAtPosition(position).toString();
                switch (item){
                    case "Can be Access by All":
                        HidePopUpRestricted(true);
                        break;
                    case "Restricted":
                        HidePopUpRestricted(false);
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
        return (v, position) -> {
          Intent intent = new Intent(getApplicationContext(),FolderFragment.class);
          intent.putExtra("group", (Serializable) groupList.get(position));
          startActivity(intent);
        };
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