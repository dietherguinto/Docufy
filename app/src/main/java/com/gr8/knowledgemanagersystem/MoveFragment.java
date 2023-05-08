package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.gr8.knowledgemanagersystem.adapter.FolderAdapter;
import com.gr8.knowledgemanagersystem.adapter.GroupAdapter;
import com.gr8.knowledgemanagersystem.object.Group;

import java.util.ArrayList;
import java.util.HashMap;

public class MoveFragment extends AppCompatActivity {

    Group currentGroup;
    TextView groupName;
    FloatingActionButton btnBack,btnCancel,btnMove;

    RecyclerView recyclerView;
    ArrayList<Group> groupList = new ArrayList<>();
    FolderAdapter folderAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_move_fragment);
        getSupportActionBar().hide();

        groupName = findViewById(R.id.txtGroupName);
        btnBack = findViewById(R.id.btnBack);
        btnMove = findViewById(R.id.btnMove);
        btnCancel = findViewById(R.id.btnCancel);

        currentGroup = (Group)getIntent().getSerializableExtra("group");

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
                folderAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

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

}