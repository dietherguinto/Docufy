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
import com.google.firebase.database.ValueEventListener;
import com.gr8.knowledgemanagersystem.FileFragment;
import com.gr8.knowledgemanagersystem.FolderFragment;
import com.gr8.knowledgemanagersystem.R;
import com.gr8.knowledgemanagersystem.adapter.FileAdapter;
import com.gr8.knowledgemanagersystem.adapter.FolderAdapter;
import com.gr8.knowledgemanagersystem.object.File;
import com.gr8.knowledgemanagersystem.object.Group;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class SearchFragment extends AppCompatActivity {

    Group currentGroup;
    String folderName;
    TextView txtFolderName;
    SearchView searchView;
    RecyclerView recyclerViewLayout;
    //
    //Recyclerview File Variables
    FileAdapter fileAdapter;
    ArrayList<File> fileList;
    ArrayList<File> searchFileList;
    //
    // Recyclerview Group Variables
    FolderAdapter folderAdapter;
    ArrayList<Group> groupList;
    ArrayList<Group> searchGroupList;
    //


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_fragment);
        getSupportActionBar().hide();

        searchView = findViewById(R.id.search_view);
        recyclerViewLayout = this.findViewById(R.id.layoutRecyclerView);
        txtFolderName = this.findViewById(R.id.txtFolderName);
        recyclerViewLayout.setLayoutManager(new LinearLayoutManager(this));
        //RecyclerFile
        fileList = new ArrayList<>();
        searchFileList = new ArrayList<>();
        fileAdapter = new FileAdapter(searchFileList,this,getRecyclerFileMethods());
        //RecyclerGroup
        groupList = new ArrayList<>();
        searchGroupList = new ArrayList<>();
        folderAdapter = new FolderAdapter(this,groupList,getRecyclerViewGroup());

        currentGroup = (Group)getIntent().getSerializableExtra("group");
        if (currentGroup!= null) {
            folderName = currentGroup.getGroupName();
            txtFolderName.setText(folderName);
        }

        LoadAllFile();
        LoadAllFolder();

        ConcatAdapter concatAdapter = new ConcatAdapter(folderAdapter,fileAdapter);
        recyclerViewLayout.setAdapter(concatAdapter);


        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }
        });

    }
    private void performSearch(String query) {
        // Filter the data based on the query string
         searchGroupList = filterGroupData(query);
         searchFileList = filterFileData(query);

         folderAdapter.notifyDataSetChanged();
         fileAdapter.notifyDataSetChanged();
    }
    private ArrayList<Group> filterGroupData(String query) {
        ArrayList<Group> results = new ArrayList<>();

        for (Group item : groupList) {
            if(item.getGroupName().toLowerCase().contains(query.toLowerCase())){
                results.add(item);
            }
        }
        return results;
    }
    private ArrayList<File> filterFileData(String query) {
        ArrayList<File> results = new ArrayList<>();

        for (File item : fileList) {
            if(item.getFileFullName().toLowerCase().contains(query.toLowerCase())){
                results.add(item);
            }
        }
        return results;
    }
    void LoadAllFile(){
        currentGroup.getGroupDbPath().child("files").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                fileList.clear();
                searchFileList.clear();
                for(DataSnapshot childSnapshot:snapshot.getChildren()){
                    File file = childSnapshot.getValue(File.class);
                    fileList.add(file);
                    searchFileList.add(file);
                }
               // searchFileList = fileList;
                fileAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
    void LoadAllFolder(){
        currentGroup.getGroupDbPath().child("children").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                groupList.clear();
                for(DataSnapshot childSnapShot : snapshot.getChildren()){
                    Group group = Group.fromMap((HashMap<String, Object>)childSnapShot.getValue());
                    groupList.add(group);
                }
                searchGroupList = groupList;
                folderAdapter.notifyDataSetChanged();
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
                intent.putExtra("file",(Serializable) fileList.get(position));
                startActivity(intent);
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
                intent.putExtra("group", (Serializable) groupList.get(position));
                startActivity(intent);
            }

            @Override
            public void OnHold(View v, int position) {

            }
        };
    }
}