package com.gr8.knowledgemanagersystem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ConcatAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.SearchView;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.gr8.knowledgemanagersystem.adapter.FileAdapter;
import com.gr8.knowledgemanagersystem.adapter.FolderAdapter;
import com.gr8.knowledgemanagersystem.dao.DAOGroups;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class SearchFragment extends AppCompatActivity {

    Group currentGroup;
    String folderName;
    SearchView searchView;
    DatabaseReference childReference;

    RecyclerView recyclerViewLayout;
    //
    //Recyclerview File Variables
    FileAdapter fileAdapter;
    ArrayList<File> datasetFileList= new ArrayList<>();
    ArrayList<File> currentFileList= new ArrayList<>();
    ArrayList<File> searchFileList= new ArrayList<>();
    //
    // Recyclerview Group Variables
    FolderAdapter folderAdapter;
    ArrayList<Group> datasetGroupList = new ArrayList<>();
    ArrayList<Group> currentGroupList= new ArrayList<>();
    ArrayList<Group> searchGroupList= new ArrayList<>();
    //


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_fragment);
        getSupportActionBar().hide();

        searchView = findViewById(R.id.search_view);
        recyclerViewLayout = this.findViewById(R.id.layoutRecyclerView);
        recyclerViewLayout.setLayoutManager(new LinearLayoutManager(this));
        //RecyclerFile
        fileAdapter = new FileAdapter(searchFileList,this,getRecyclerFileMethods());
        //RecyclerGroup
        folderAdapter = new FolderAdapter(this,searchGroupList,getRecyclerViewGroup());

        currentGroup = (Group)getIntent().getSerializableExtra("group");
        if (currentGroup!= null) {
            folderName = currentGroup.getGroupName();
            childReference = currentGroup.getGroupDbPath().child("children");
        }else{
            folderName = "Dashboard";
            childReference = DAOGroups.getInstance().getDbGroup();
        }

        LoadCurrentAllFile();
        LoadAllCurrentFolder();

        ConcatAdapter concatAdapter = new ConcatAdapter(folderAdapter,fileAdapter);
        recyclerViewLayout.setAdapter(concatAdapter);


        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                FilterFileData(query);
                FilterGroupData(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if(newText.isEmpty()){
                    UpdateGroupSearchData(currentGroupList);
                    UpdateFileSearchData(currentFileList);
                }
                else{
                    FilterFileData(newText);
                    FilterGroupData(newText);
                }
                return true;
            }
        });

    }

    private void FilterGroupData(String query) {
        ArrayList<Group> results = new ArrayList<>();

        for (Group item : datasetGroupList) {
            if(GroupSearchLogic(item,query)){
                results.add(item);
            }
        }
        UpdateGroupSearchData(results);
    }
    boolean GroupSearchLogic(Group group, String query){
        return group.getGroupName().toLowerCase().contains(query.toLowerCase());
    }
    void UpdateGroupSearchData(ArrayList<Group> newGroupList){
        searchGroupList.clear();
        this.searchGroupList.addAll(newGroupList);
        folderAdapter.setGroupList(searchGroupList);
        folderAdapter.notifyDataSetChanged();
    }

    void UpdateFileSearchData(ArrayList<File> newFileList){
        searchFileList.clear();
        searchFileList.addAll(newFileList);
        fileAdapter.setFileList(searchFileList);
        fileAdapter.notifyDataSetChanged();
    }

    private void FilterFileData(String query) {
        ArrayList<File> results = new ArrayList<>();

        for (File item : datasetFileList) {
            if(FileSearchLogic(item,query)){
                results.add(item);
            }
        }
        UpdateFileSearchData(results);
    }
    boolean FileSearchLogic(File file, String query){
        return file.getFileFullName().toLowerCase().contains(query.toLowerCase());
    }
    void LoadDataSet(DatabaseReference dbRef){
        dbRef.child("children").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for(DataSnapshot childSnapShot : snapshot.getChildren()){
                    Group group = Group.fromMap((HashMap<String, Object>)childSnapShot.getValue());
                    datasetGroupList.add(group);
                    LoadDataSet(group.getGroupDbPath());
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
        dbRef.child("files").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for(DataSnapshot childSnapshot:snapshot.getChildren()){
                    File file = childSnapshot.getValue(File.class);
                    datasetFileList.add(file);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
    void LoadCurrentAllFile(){
        if(currentGroup==null)return;
        currentGroup.getGroupDbPath().child("files").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for(DataSnapshot childSnapshot:snapshot.getChildren()){
                    File file = childSnapshot.getValue(File.class);
                    currentFileList.add(file);
                }
                UpdateFileSearchData(currentFileList);
                datasetFileList.addAll(currentFileList);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }
    void LoadAllCurrentFolder(){
        childReference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for(DataSnapshot childSnapShot : snapshot.getChildren()){
                    Group group = Group.fromMap((HashMap<String, Object>)childSnapShot.getValue());
                    currentGroupList.add(group);
                }
                UpdateGroupSearchData(currentGroupList);
                datasetGroupList.addAll(currentGroupList);
                for(Group curGroup : currentGroupList){
                    LoadDataSet(curGroup.getGroupDbPath());
                }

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
                Intent intent = new Intent(getApplicationContext(), FileFragment.class);
                intent.putExtra("file",(Serializable) searchFileList.get(position));
                startActivity(intent);
                finish();
            }
            @Override
            public void OnHold(View v, int position){

            }
        };
    }
    FolderAdapter.RecyclerViewMethods getRecyclerViewGroup(){
        return new FolderAdapter.RecyclerViewMethods() {
            @Override
            public void OnClick(View v, int position) {
                Intent intent = new Intent(getApplicationContext(), FolderFragment.class);
                intent.putExtra("group", (Serializable) searchGroupList.get(position));
                startActivity(intent);
                finish();
            }

            @Override
            public void OnHold(View v, int position) {

            }
        };
    }
}