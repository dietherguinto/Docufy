package com.gr8.knowledgemanagersystem.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gr8.knowledgemanagersystem.R;
import com.gr8.knowledgemanagersystem.object.File;

import java.util.ArrayList;

public class FileAdapter extends RecyclerView.Adapter<FileAdapter.MyViewHolder> {

    ArrayList<File> fileList;
    Context context;
    RecyclerViewMethods recyclerViewMethods;

    public FileAdapter(ArrayList<File> fileList, Context context, RecyclerViewMethods recyclerViewMethods) {
        this.fileList = fileList;
        this.context = context;
        this.recyclerViewMethods = recyclerViewMethods;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_card,parent,false);
        return new FileAdapter.MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        File file = fileList.get(position);
        holder.txtFile.setText(file.getFileName());
        holder.layoutFile.setOnClickListener((v)->recyclerViewMethods.OnClick(v,position));
        holder.layoutFile.setOnLongClickListener(v -> {
            recyclerViewMethods.OnHold(v,position);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return fileList.size();
    }
    public void setFileList(ArrayList<File> fileList){
        this.fileList = fileList;
    }

    public interface RecyclerViewMethods {
        public void OnClick(View v, int position);
        public void OnHold(View v, int position);
    }
    public static class MyViewHolder extends RecyclerView.ViewHolder{

        LinearLayout layoutFile;
        ImageView imageFile;
        TextView txtFile;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            layoutFile = itemView.findViewById(R.id.layoutFileCard);
            imageFile = itemView.findViewById(R.id.imgFileImage);
            txtFile = itemView.findViewById(R.id.txtFileName);

        }

    }
}
