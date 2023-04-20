package com.gr8.knowledgemanagersystem.tools;

import java.io.Serializable;

public class ActivityInterfaceImplement implements Serializable {

    ActivityInterface activityInterface;

    public ActivityInterfaceImplement(ActivityInterface activityInterface){
        this.activityInterface = activityInterface;
    }
    public ActivityInterface getActivityInterface(){return activityInterface;}
}
