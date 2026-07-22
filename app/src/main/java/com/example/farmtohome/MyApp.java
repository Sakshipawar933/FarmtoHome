package com.example.farmtohome;

import android.app.Application;

import com.cloudinary.android.MediaManager;

import java.util.HashMap;
import java.util.Map;

public class MyApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        Map config = new HashMap();

        config.put(
                "cloud_name",
                "dtbtf0ukj");

        config.put(
                "api_key",
                "171151316137973");

        config.put(
                "api_secret",
                "OJMktxotwdBH3JChqlvovqkKbxI");

        MediaManager.init(this, config);
    }
}