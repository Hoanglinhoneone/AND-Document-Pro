package com.example.documenpro.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.airbnb.lottie.LottieAnimationView;
import com.google.ads.mediation.admob.AdMobAdapter;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.example.documenpro.GlobalConstant;
import com.example.documenpro.R;
import com.example.documenpro.adapter.ChooseFileAdapter;
import com.example.documenpro.helper.PdfPrintHelper;
import com.example.documenpro.listener.ChoosePdfListener;
import com.example.documenpro.listener.PasswordListener;
import com.example.documenpro.model.PDFModel;
import com.example.documenpro.ui.customviews.EmptyRecyclerView;
import com.example.documenpro.utils.AdsUtils;
import com.example.documenpro.utils.DialogUtils;
import com.example.documenpro.utils.Utils;

import java.io.File;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ChooseFileActivity extends AppCompatActivity implements ChoosePdfListener {
    private EmptyRecyclerView recyclerView;
    private ChooseFileAdapter adapter;
    private LottieAnimationView loadingView;
    private ArrayList<PDFModel> arrayList;
    private int TypeTool;
    private int mPosition;
    private PDFModel oldPdfModel;
    private Context primaryBaseActivity;
    private final Executor executor = Executors.newSingleThreadExecutor();
    private FrameLayout adContainer;
    private AdView adView;

    @Override
    protected void attachBaseContext(Context newBase) {
        primaryBaseActivity = newBase;
        super.attachBaseContext(newBase);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_choose_file);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        adContainer = findViewById(R.id.my_template_banner);
        loadAdBanner();
        initToolBar();
        initViews();
        getData();
        loadData();
    }

    private void getData() {
        Intent intent = getIntent();
        if (intent != null) {
            TypeTool = intent.getIntExtra(GlobalConstant.TOOL_TYPE, 1);
        }
    }

    private void initToolBar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowCustomEnabled(true);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    private void initViews() {
        loadingView = findViewById(R.id.loadingView);
        recyclerView = findViewById(R.id.chooser_recycler_view);
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setEmptyView(findViewById(R.id.tv_empty_title));
        arrayList = new ArrayList<>();
    }

    private void loadData() {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                if (TypeTool == GlobalConstant.TOOL_UNLOCK_PDF) {
                    arrayList = Utils.getLockPDF(ChooseFileActivity.this);

                } else {
                    arrayList = Utils.getUnLockPDF(ChooseFileActivity.this);

                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        adapter = new ChooseFileAdapter(ChooseFileActivity.this, arrayList, ChooseFileActivity.this);
                        recyclerView.setAdapter(adapter);
                        loadingView.setVisibility(View.GONE);
                    }
                });
            }
        });
    }

    @Override
    public void onPdfChoose(PDFModel pdfModel, int position) {
        this.mPosition = position;
        this.oldPdfModel = pdfModel;


        if (TypeTool == GlobalConstant.TOOL_PRINT) {
            if (pdfModel.isProtected()) {
                DialogUtils.showFileProtectedDialog(ChooseFileActivity.this, R.string.unable_print_toast);
            } else {
                PdfPrintHelper.printPdf(this, Uri.fromFile(new File(pdfModel.getAbsolutePath())));
            }
        } else if (TypeTool == GlobalConstant.TOOL_COMPRESS) {
            if (pdfModel.isProtected()) {
                DialogUtils.showFileProtectedDialog(ChooseFileActivity.this, R.string.unable_compress_toast);
            } else {
                Intent intent = new Intent(this, ExecutingActivity.class);
                intent.putExtra(GlobalConstant.TOOL_TYPE, GlobalConstant.TOOL_COMPRESS);
                intent.putExtra(GlobalConstant.PDF_MODEL_SEND, pdfModel);
                startActivity(intent);
                finish();
            }
        } else if (TypeTool == GlobalConstant.TOOL_SPLIT) {
            if (pdfModel.isProtected()) {
                DialogUtils.showFileProtectedDialog(ChooseFileActivity.this, R.string.unable_split_toast);
            } else {
                Intent intentSplit = new Intent(this, SplitChooseFileActivity.class);
                intentSplit.putExtra(GlobalConstant.PDF_MODEL_SEND, pdfModel);
                startActivity(intentSplit);
                finish();
            }
        } else if (TypeTool == GlobalConstant.TOOL_PDF_TO_PHOTO) {
            if (pdfModel.isProtected()) {
                DialogUtils.showFileProtectedDialog(ChooseFileActivity.this, R.string.unable_convert_toast);
            } else {
                Intent intentPDFToPhoto = new Intent(this, ShareImageActivity.class);
                intentPDFToPhoto.putExtra(GlobalConstant.TOOL_TYPE, GlobalConstant.TOOL_PDF_TO_PHOTO);
                intentPDFToPhoto.putExtra(GlobalConstant.PDF_MODEL_SEND, pdfModel);
                startActivity(intentPDFToPhoto);
                finish();
            }
        } else if (TypeTool == GlobalConstant.TOOL_LOCK_PDF) {
            if (pdfModel.isProtected()) {
                DialogUtils.showFileProtectedDialog(ChooseFileActivity.this, R.string.unable_convert_toast);
            } else {
                DialogUtils.showSetPasswordDialog(this, new PasswordListener() {
                    @Override
                    public void onOkClick(String password) {
                        Intent intent = new Intent(ChooseFileActivity.this, ExecutingActivity.class);
                        intent.putExtra(GlobalConstant.TOOL_TYPE, GlobalConstant.TOOL_LOCK_PDF);
                        intent.putExtra(GlobalConstant.PDF_MODEL_SEND, pdfModel);
                        intent.putExtra(GlobalConstant.PDF_SET_PASSWORD, password);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onCancel() {

                    }
                });

            }
        } else if (TypeTool == GlobalConstant.TOOL_UNLOCK_PDF) {
            DialogUtils.showRemovePasswordDialog(this, pdfModel, new PasswordListener() {
                @Override
                public void onOkClick(String password) {
                    Intent intent = new Intent(ChooseFileActivity.this, ExecutingActivity.class);
                    intent.putExtra(GlobalConstant.TOOL_TYPE, GlobalConstant.TOOL_UNLOCK_PDF);
                    intent.putExtra(GlobalConstant.PDF_MODEL_SEND, pdfModel);
                    intent.putExtra(GlobalConstant.PDF_SET_PASSWORD, password);
                    startActivity(intent);
                    finish();
                }

                @Override
                public void onCancel() {

                }
            });
        }
    }

    private void loadAdBanner() {
        adView = new AdView(this);
        adView.setAdUnitId(AdsUtils.ADMOB_ID_BANNER_TEST);

        AdSize adSize = AdsUtils.getAdSize(ChooseFileActivity.this, adContainer);
        adView.setAdSize(adSize);

        Bundle extras = new Bundle();
        extras.putString("collapsible", "bottom");
        AdRequest adRequest = new AdRequest.Builder()
                .addNetworkExtrasBundle(AdMobAdapter.class, extras)
                .build();
        adView.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                super.onAdLoaded();
                adContainer.removeAllViews();
                adContainer.addView(adView);
            }
        });

        adView.loadAd(adRequest);

    }
}