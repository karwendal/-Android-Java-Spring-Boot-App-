package com.newbee.mall.ui.about;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.newbee.mall.R;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        com.newbee.mall.widget.SimpleToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle("关于我们");
        toolbar.setOnBackClickListener(() -> finish());
    }
}
