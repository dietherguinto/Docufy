package com.gr8.knowledgemanagersystem.dao;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.gr8.knowledgemanagersystem.object.Profile;

import java.net.Authenticator;
import java.util.HashMap;

public class DAOProfile {
    FirebaseDatabase db;
    DatabaseReference dbProfile;

    public DAOProfile(){
        db = FirebaseDatabase.getInstance();
        dbProfile = db.getReference("Profile");
    }
    public Task<Void> add(Profile profile){
        return dbProfile.child(FirebaseAuth.getInstance().getUid()).setValue(profile);
    }
    public Task<Void> update(Profile profile){
        HashMap<String,Object> hashMap = new HashMap<>();
        hashMap.put("userId",profile.getUserId());
        hashMap.put("email",profile.getEmail());
        hashMap.put("firstName",profile.getFirstName());
        hashMap.put("lastName",profile.getLastName());

        return dbProfile.child(profile.getEmail()).updateChildren(hashMap);
    }
    public Task<Void> remove(String userEmail){
        return dbProfile.child(userEmail).removeValue();
    }
/*    public Task<Profile> getProfile(String userEmail){

        dbProfile.child(userEmail).get().addOnCompleteListener(task->{
            if(task.isSuccessful() && task.getResult().exists()){
                DataSnapshot snapshot = task.getResult();
                String userId = getValue(snapshot,"userId");
                String email = getValue(snapshot,"email");
                String firstName = getValue(snapshot,"firstName");
                String lastName = getValue(snapshot,"lastName");
                return new Profile(userId,email,firstName,lastName);
            }

        });
    }*/
    String getValue(DataSnapshot dataSnapshot,String valueName){
        return String.valueOf(dataSnapshot.child(valueName).getValue());
    }
}
