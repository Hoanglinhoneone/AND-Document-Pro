package com.example.documenpro.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hjq.language.MultiLanguages;
import com.example.documenpro.BaseActivity;
import com.example.documenpro.GlobalConstant;
import com.example.documenpro.R;
import com.example.documenpro.SharedPreferenceUtils;
import com.example.documenpro.adapter.LanguageAdapter;
import com.example.documenpro.ads.AdClosedListener;
import com.example.documenpro.ads.FullAds;
import com.example.documenpro.ads.NativeAdAdmob;
import com.example.documenpro.listener.LanguageListener;

import java.util.Locale;

public class LanguageActivity extends BaseActivity {

    RecyclerView recyclerView;
    LanguageAdapter adapter;
    int langChoice = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_language);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.colorAccent));
        NativeAdAdmob.showNativeBanner1(this, null);
        recyclerView = findViewById(R.id.rcv_language_list);
        adapter = new LanguageAdapter(this, new LanguageListener() {
            @Override
            public void onLangChoice(int lang) {
                langChoice = lang;
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        recyclerView.setAdapter(adapter);

        findViewById(R.id.iv_select_over).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//
                FullAds.showAds(LanguageActivity.this, new AdClosedListener() {
                    @Override
                    public void AdClosed() {
                SharedPreferenceUtils.getInstance(LanguageActivity.this).setBoolean(GlobalConstant.LANGUAGE_SET, true);
                SharedPreferenceUtils.getInstance(LanguageActivity.this).setString(GlobalConstant.LANGUAGE_NAME, GlobalConstant.createArrayLanguage().get(langChoice).getNameLanguage());
                SharedPreferenceUtils.getInstance(LanguageActivity.this).setString(GlobalConstant.LANGUAGE_KEY, GlobalConstant.createArrayLanguage().get(langChoice).getKeyLanguage());
                SharedPreferenceUtils.getInstance(LanguageActivity.this).setInt(GlobalConstant.LANGUAGE_KEY_NUMBER, langChoice);
                Intent refresh = new Intent(LanguageActivity.this, OnBoardActivity.class);
                refresh.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                MultiLanguages.setAppLanguage(context, new Locale(GlobalConstant.createArrayLanguage().get(langChoice).getKeyLanguage()));

                startActivity(refresh);
                finish();
                    }

                });
            }
        });
    }
}