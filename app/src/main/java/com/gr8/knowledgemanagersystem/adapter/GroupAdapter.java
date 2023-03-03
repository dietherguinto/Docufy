package com.gr8.knowledgemanagersystem.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gr8.knowledgemanagersystem.R;

import java.util.ArrayList;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.MyViewHolder>{

    Context context;
    ArrayList<String> groupList;

    public GroupAdapter(Context context,ArrayList<String> groupList){
        this.context = context;
        this.groupList = groupList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.groupitem,parent,false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        String name = groupList.get(position);
        holder.btnTeam.setText(name);
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder{

        Button btnTeam;
        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            btnTeam = itemView.findViewById(R.id.btnTeam);
        }
    }
}
