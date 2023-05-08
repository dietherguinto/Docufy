package com.gr8.knowledgemanagersystem.dialog;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.gr8.knowledgemanagersystem.R;

public class RenameDialog extends Dialog {

    String currentName;
    RenameActions currentActions;
    public EditText inputName;
    Button btnCancel, btnRename;

    public RenameDialog(@NonNull Context context) {
        super(context);
        setContentView(R.layout.dialog_rename);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
    public void SetUpDialog(String currentName,RenameActions renameActions){
        this.currentName = currentName;
        currentActions = renameActions;
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_rename);

        inputName = findViewById(R.id.inputName);
        btnCancel = findViewById(R.id.btnCancel);
        btnRename = findViewById(R.id.btnRename);

        inputName.setText(currentName);
        btnCancel.setOnClickListener(v -> currentActions.ButtonCancel());
        btnRename.setOnClickListener(v -> currentActions.ButtonRename());
    }
    public void SetInputError(String error){

    }

    public interface RenameActions {
        void ButtonCancel();
        void ButtonRename();
    }

}
