package com.gr8.knowledgemanagersystem.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gr8.knowledgemanagersystem.R;
import com.gr8.knowledgemanagersystem.object.Group;

import java.util.ArrayList;

public class FolderAdapter extends RecyclerView.Adapter<FolderAdapter.MyViewHolder> {

    Context context;
    ArrayList<Group> groupList;
    FolderAdapter.RecyclerViewMethods viewMethods;

    public FolderAdapter(Context context, ArrayList<Group> groupList, FolderAdapter.RecyclerViewMethods recyclerViewMethods) {
        this.context = context;
        this.groupList = groupList;
        this.viewMethods = recyclerViewMethods;
    }

    @NonNull
    @Override
    public FolderAdapter.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_folder, parent, false);
        return new FolderAdapter.MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull FolderAdapter.MyViewHolder holder, int position) {
        Group group = groupList.get(position);
        String name = group.getGroupName();
        holder.txtFolderName.setText(name);
        holder.folderName = name;
        holder.layoutFolder.setOnClickListener((view) -> viewMethods.OnClick(view, position));
        holder.layoutFolder.setOnLongClickListener( v ->  {
                viewMethods.OnHold(v,position);
                return true;
        });
    }

    public interface RecyclerViewMethods {
        public void OnClick(View v, int position);
        void OnHold(View v, int position);
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }
    public void setGroupList(ArrayList<Group> groupList){
        this.groupList = groupList;
    }
    public static class MyViewHolder extends RecyclerView.ViewHolder {

        String folderName;

        LinearLayout layoutFolder;
        TextView txtFolderName;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            layoutFolder = itemView.findViewById(R.id.layoutFolder);
            txtFolderName = itemView.findViewById(R.id.txtFolderName);

        }

        public String getFolderName() {
            return folderName;
        }
    }
}
