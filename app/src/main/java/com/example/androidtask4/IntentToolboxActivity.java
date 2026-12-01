package com.example.androidtask4;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class IntentToolboxActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_intent_toolbox);
        SystemBarInsets.apply(findViewById(R.id.toolboxRoot));
        setTitle("实验二：Intent 工具箱");

        // 打开网页
        findViewById(R.id.btnWeb).setOnClickListener(v ->
                safeStart(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.fjnu.edu.cn")))
        );

        // 打开拨号界面（不直接拨打）
        findViewById(R.id.btnDial).setOnClickListener(v ->
                safeStart(new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:10086")))
        );

        // 编辑短信（预填收件人与内容，不直接发送）
        findViewById(R.id.btnSms).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO,
                    Uri.parse("smsto:10086"));
            intent.putExtra("sms_body", "你好，这是一条预填短信");
            safeStart(intent);
        });

        // 打开地图，搜索地址
        findViewById(R.id.btnMap).setOnClickListener(v -> {
            Uri uri = Uri.parse("geo:0,0?q=" + Uri.encode("福建师范大学"));
            safeStart(new Intent(Intent.ACTION_VIEW, uri));
        });

        // 编辑邮件（预填收件人、主题、正文）
        findViewById(R.id.btnMail).setOnClickListener(v -> {
            // Put the fields in mailto as well: some mail apps ignore Intent extras.
            Uri mailUri = Uri.parse("mailto:test@example.com"
                    + "?subject=" + Uri.encode("实验4 Intent")
                    + "&body=" + Uri.encode("这是邮件正文"));
            Intent intent = new Intent(Intent.ACTION_SENDTO,
                    mailUri);
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"test@example.com"});
            intent.putExtra(Intent.EXTRA_SUBJECT, "实验4 Intent");
            intent.putExtra(Intent.EXTRA_TEXT, "这是邮件正文");
            safeStart(intent);
        });

        // 分享文本
        findViewById(R.id.btnShare).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, "分享自 Intent 工具箱");
            safeStart(Intent.createChooser(intent, "分享文本"));
        });

        // 打开系统设置
        findViewById(R.id.btnSettings).setOnClickListener(v ->
                safeStart(new Intent(Settings.ACTION_SETTINGS))
        );
    }

    private void safeStart(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this,
                    "未找到可处理该操作的应用",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
