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
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.gr8.knowledgemanagersystem.adapter.GroupAdapter;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;
import com.gr8.knowledgemanagersystem.object.Group;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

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
    EditText pop_inputGroupName;
    Button pop_btnCreateGroup, pop_btnCancel;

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

    void CreateGroup(String groupName){
        GonnaLoad(true);
        Group group = new Group(groupName);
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
                    groupList.add(group);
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
        pop_btnCancel = groupPopView.findViewById(R.id.btnCancel);
        pop_btnCreateGroup = groupPopView.findViewById(R.id.btnCreate);

        pop_btnCancel.setOnClickListener(v -> {
            groupDialog.hide();
        });
        pop_btnCreateGroup.setOnClickListener(v -> {
            CreateGroup(pop_inputGroupName.getText().toString());
            groupDialog.hide();
        });
        dialogBuilder.setView(groupPopView);
        groupDialog = dialogBuilder.create();
        groupDialog.show();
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