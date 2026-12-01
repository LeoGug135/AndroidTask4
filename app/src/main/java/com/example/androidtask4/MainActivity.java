package com.example.androidtask4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // 保留你原有的边距处理逻辑
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. 准备实验列表数据
        String[] taskList = {
                "实验一：Photo Picker 图片选择与预览",
                "实验二：隐式 Intent 工具箱"
        };

        // 2. 绑定 ListView
        ListView listView = findViewById(R.id.listView);

        // 3. 设置适配器（使用 Android 自带的简单列表项样式）
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                taskList
        );
        listView.setAdapter(adapter);

        // 4. 设置点击事件，根据位置跳转
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 0) {
                // 点击第一项，去实验一
                startActivity(new Intent(MainActivity.this, PhotoPickerActivity.class));
            } else if (position == 1) {
                // 点击第二项，去实验二
                startActivity(new Intent(MainActivity.this, IntentToolboxActivity.class));
            }
        });
    }
}