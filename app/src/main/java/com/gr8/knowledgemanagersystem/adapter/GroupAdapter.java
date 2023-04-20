package com.gr8.knowledgemanagersystem.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gr8.knowledgemanagersystem.R;
import com.gr8.knowledgemanagersystem.object.Group;

import java.util.ArrayList;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.MyViewHolder>{

    Context context;
    ArrayList<Group> groupList;
    RecyclerViewMethods viewMethods;

    public GroupAdapter(Context context,ArrayList<Group> groupList,RecyclerViewMethods recyclerViewMethods){
        this.context = context;
        this.groupList = groupList;
        this.viewMethods = recyclerViewMethods;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_group,parent,false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Group group = groupList.get(position);
        String name = group.getGroupName();
        holder.btnTeam.setText(name);
        holder.folderName = name;
        holder.btnTeam.setOnClickListener((view)-> viewMethods.OnClick(view,position));
/*        holder.btnTeam.setOnLongClickListener(v -> {
            viewMethods.OnHold(v,position);
            return true;
        });*/
    }

    public interface RecyclerViewMethods {
        public void OnClick(View v, int position);
        //void OnHold(View v, int position);
    }
    @Override
    public int getItemCount() {
        return groupList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder{

        String folderName;
        Button btnTeam;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            btnTeam = itemView.findViewById(R.id.btnTeam);

        }
        public String getFolderName(){
            return folderName;
        }
    }
}
