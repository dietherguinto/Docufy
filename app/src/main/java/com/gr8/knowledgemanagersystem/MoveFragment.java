package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.gr8.knowledgemanagersystem.adapter.FolderAdapter;
import com.gr8.knowledgemanagersystem.adapter.GroupAdapter;
import com.gr8.knowledgemanagersystem.dao.DAOFile;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;
import com.gr8.knowledgemanagersystem.tools.OnCallBacks;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class MoveFragment extends AppCompatActivity {

    Group currentGroup;
    File desiredFile;
    TextView groupName,txtEmpty;
    FloatingActionButton btnBack,btnCancel,btnMove;
    ProgressBar progressBar;

    DAOFile daoFile;

    boolean isLoading = false;
    boolean willMove;
    RecyclerView recyclerView;
    ArrayList<Group> groupList = new ArrayList<>();
    FolderAdapter folderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_move_fragment);
        getSupportActionBar().hide();

        daoFile = DAOFile.getInstance();
        groupName = findViewById(R.id.txtGroupName);
        txtEmpty = findViewById(R.id.txtEmpty);
        btnBack = findViewById(R.id.btnBack);
        btnMove = findViewById(R.id.btnMove);
        btnCancel = findViewById(R.id.btnCancel);
        progressBar = findViewById(R.id.progressBar);
        GonnaLoad(false);

        currentGroup = (Group)getIntent().getSerializableExtra("group");
        desiredFile = (File)getIntent().getSerializableExtra("file");
        willMove = (boolean)getIntent().getBooleanExtra("willMove",true);

        recyclerView = findViewById(R.id.layoutRecyclerView);
        folderAdapter = new FolderAdapter(this, groupList, new FolderAdapter.RecyclerViewMethods() {
            @Override
            public void OnClick(View v, int position) {
                ChangeContent(groupList.get(position));
            }
            @Override
            public void OnHold(View v, int position) {}
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(folderAdapter);
        ChangeContent(currentGroup);
        btnBack.setOnClickListener(v -> GoBack());
        btnMove.setOnClickListener(v -> {
            if(willMove){
                MoveFunction();
                return;
            }
            CopyFunction();
        });
        btnCancel.setOnClickListener(v -> finish());
    }

    @Override
    public void onBackPressed() {
        GoBack();
    }

    void ChangeContent(Group group){
        currentGroup = group;
        groupName.setText(group.getGroupName());
        if(currentGroup.getParentGroup()==null){
            btnBack.setVisibility(View.INVISIBLE);
        }else{
            btnBack.setVisibility(View.VISIBLE);
        }
        DatabaseReference ref = currentGroup.getGroupDbPath().child("children");
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groupList.clear();
                for(DataSnapshot childSnapShot : snapshot.getChildren()){
                    Group group = Group.fromMap((HashMap<String, Object>)childSnapShot.getValue());
                    groupList.add(group);
                }
                CheckEmpty(groupList.isEmpty());
                folderAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
    void MoveFunction(){
        if(isLoading)return;
        GonnaLoad(true);
        daoFile.MoveFile(desiredFile, currentGroup, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                Intent intent = new Intent();
                intent.putExtra("group", (Serializable) currentGroup);
                intent.putExtra("message","File Moved");
                setResult(RESULT_OK,intent);
                GonnaLoad(false);
                finish();
            }
            @Override
            public void OnFailure() {
                GonnaLoad(false);
            }
        });

    }
    void CopyFunction(){
        if(isLoading)return;
        GonnaLoad(true);
        daoFile.CopyFile(desiredFile, currentGroup, new OnCallBacks() {
            @Override
            public void OnSuccess() {
                Intent intent = new Intent();
                intent.putExtra("group", (Serializable) currentGroup);
                intent.putExtra("message","File Copied");
                setResult(RESULT_OK,intent);
                GonnaLoad(false);
                finish();
            }
            @Override
            public void OnFailure() {
                GonnaLoad(false);
            }
        });

    }
    void GoBack(){

        if(currentGroup.getParentGroup()==null){
            this.finish();
            return;
        }
        ChangeContent(currentGroup.getParentGroup());
    }
    void GonnaLoad(boolean gonnaLoad){
        isLoading = gonnaLoad;
        if(gonnaLoad){
            progressBar.setVisibility(View.VISIBLE);
            return;
        }
        progressBar.setVisibility(View.INVISIBLE);
    }
    void CheckEmpty(boolean isEmpty){
        if(isEmpty){
            txtEmpty.setVisibility(View.VISIBLE);
            return;
        }
        txtEmpty.setVisibility(View.INVISIBLE);
    }
}