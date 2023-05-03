package com.gr8.knowledgemanagersystem.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.gr8.knowledgemanagersystem.R;

import java.util.ArrayList;
import java.util.List;

public class EmailAdapter extends RecyclerView.Adapter<EmailAdapter.MyViewHolder>{

    List<String> emailList = new ArrayList<>();

    Context context;
    RecyclerViewMethods recyclerViewMethods;

    public EmailAdapter(List<String> emailList, Context context, RecyclerViewMethods recyclerViewMethods) {
        this.emailList = emailList;
        this.context = context;
        this.recyclerViewMethods = recyclerViewMethods;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_email_access,parent,false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        String email = emailList.get(position);
        holder.txtEmail.setText(email);
        if(recyclerViewMethods!=null){
            holder.btnRemove.setOnClickListener(v -> recyclerViewMethods.OnClick(v,position));
            return;
        }
        holder.btnRemove.setVisibility(View.GONE);

    }

    @Override
    public int getItemCount() {
        return emailList.size();
    }
    public interface RecyclerViewMethods {
        public void OnClick(View v, int position);
    }
    public static class MyViewHolder extends RecyclerView.ViewHolder{
        TextView txtEmail;
        ImageButton btnRemove;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);

            btnRemove = itemView.findViewById(R.id.btnEmailRemove);
            txtEmail = itemView.findViewById(R.id.txtEmailAccess);
        }
    }
}
