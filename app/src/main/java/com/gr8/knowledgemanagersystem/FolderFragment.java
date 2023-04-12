package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.gr8.knowledgemanagersystem.adapter.GroupAdapter;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;
import com.gr8.knowledgemanagersystem.object.Group;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class FolderFragment extends AppCompatActivity {

    //Singletons
    DAOGroups daoGroups;
    //
    //Class properties
    Group currentGroup;
    String folderName;
    TextView txtFolderName;
    Button btnOpenFolder;
    //
    // Recyclerview Variables
    RecyclerView recyclerView;
    GroupAdapter groupAdapter;
    ArrayList<Group> groupList;
    //
    //GroupDialog Variables
    AlertDialog.Builder dialogBuilder;
    AlertDialog groupDialog;
    EditText pop_inputGroupName;
    Button pop_btnCreateGroup, pop_btnCancel;
    //

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_folder_fragment);
        getSupportActionBar().hide();

        txtFolderName = this.findViewById(R.id.txtFolderName);
        btnOpenFolder = this.findViewById(R.id.btnOptions);

        recyclerView = this.findViewById(R.id.layoutRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        groupList = new ArrayList<>();
        groupAdapter = new GroupAdapter(this,groupList, getRecyclerViewMethod());
        recyclerView.setAdapter(groupAdapter);

        daoGroups = DAOGroups.getInstance();

        currentGroup = (Group)getIntent().getSerializableExtra("group");
        if (currentGroup!= null) {
            folderName = currentGroup.getGroupName();
            txtFolderName.setText(folderName);
        }

        LoadAllGroup();

        btnOpenFolder.setOnClickListener(v->{
            CreateGroupDialog();
        });

    }
    //Recyclerview Methods
    void LoadAllGroup(){
        currentGroup.getGroupPath().child("children").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groupList.clear();
                for(DataSnapshot childSnapShot : snapshot.getChildren()){
                    //if(childSnapShot.getValue() instanceof HashMap){
                        Group group = Group.fromMap((HashMap<String, Object>)childSnapShot.getValue());
                        groupList.add(group);
                    //}
                }
                groupAdapter.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }
    GroupAdapter.RecyclerViewMethods getRecyclerViewMethod(){
        return (v, position) -> {
            Intent intent = new Intent(getApplicationContext(),FolderFragment.class);
            intent.putExtra("group", (Serializable) groupList.get(position));
            startActivity(intent);
        };
    }
    //
    //Folder Creation Methods
    void CreateGroupDialog(){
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
    void CreateGroup(String groupName){

        Group group = new Group(groupName,currentGroup);
        daoGroups.createDB(group,currentGroup).addOnCompleteListener(task -> {
            CreateToast("Group created!");
            LoadAllGroup();
        }).addOnFailureListener(e -> {
            CreateToast(e.getMessage());
        });
    }
    //
    void CreateToast(String text){
        Toast.makeText(FolderFragment.this,text,Toast.LENGTH_SHORT).show();

    }
}