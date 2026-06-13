package com.example.documenpro.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.constraintlayout.motion.widget.MotionLayout;

import com.airbnb.lottie.LottieAnimationView;
import com.example.documenpro.GlobalConstant;
import com.example.documenpro.MyApplication;
import com.example.documenpro.R;
import com.example.documenpro.executor.CompressActivityExecutor;
import com.example.documenpro.executor.MergedPdfExecutor;
import com.example.documenpro.executor.PhotoToPdfExecutor;
import com.example.documenpro.executor.RemovePasswordActivityExecutor;
import com.example.documenpro.executor.SetPasswordActivityExecutor;
import com.example.documenpro.executor.SplitFileExecutor;
import com.example.documenpro.model.PDFModel;
import com.example.documenpro.utils.Utils;

import java.io.File;
import java.util.ArrayList;

public class ExecutingActivity extends AppCompatActivity {

    public AppCompatTextView tvPercent;
    public ProgressBar progressBar;
    public AppCompatTextView tvTool;
    public TextView tvPdfName;
    public TextView tvPdfPath;
    public TextView tvResult;
    public AppCompatTextView tvShare;
    public AppCompatTextView tvOpenPdf;
    public MotionLayout motionLayout1;
    public MotionLayout motionLayout2;
    public LottieAnimationView ltAnimDone;
    public LottieAnimationView ltAnimBg;
    public AppCompatImageView btnClose;
    public AppCompatImageView imgThumbnail;

    public AppCompatTextView tvPageNumber;


    public PDFModel pdfModelFinal;
    public AppCompatImageView btnStopExecutor;
    public CompressActivityExecutor executorCompress;
    public PhotoToPdfExecutor photoToPdfExecutor;
    public MergedPdfExecutor mergedPdfExecutor;
    public SetPasswordActivityExecutor setPasswordActivityExecutor;

    public SplitFileExecutor splitFileExecutor;

    public RemovePasswordActivityExecutor removePasswordActivityExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_executing);
        initViews();
        getData();
    }

    private void getData() {
        Intent intent = getIntent();
        if (intent != null) {
            int typeTool = intent.getIntExtra(GlobalConstant.TOOL_TYPE, 1);
            if (typeTool == GlobalConstant.TOOL_COMPRESS) {
                PDFModel pdfModel = (PDFModel) intent.getSerializableExtra(GlobalConstant.PDF_MODEL_SEND);
                if (pdfModel != null) {
                    executorCompress = new CompressActivityExecutor(this, pdfModel.getAbsolutePath());
                    executorCompress.executeTask();
                }
            } else if (typeTool == GlobalConstant.TOOL_MERGE) {
                String fileName = intent.getStringExtra(GlobalConstant.MERGE_PDF_FILE_NAME);
                ArrayList<PDFModel> pdfModels = MyApplication.getInstance().getArrayListMerge();
                ArrayList<String> strings = new ArrayList<>();
                for (int i = 0; i < pdfModels.size(); i++) {
                    strings.add(pdfModels.get(i).getAbsolutePath());
                }
                mergedPdfExecutor = new MergedPdfExecutor(this, strings, fileName);
                mergedPdfExecutor.executeTask();
            } else if (typeTool == GlobalConstant.TOOL_SPLIT) {

                PDFModel pdfModel = (PDFModel) intent.getSerializableExtra(GlobalConstant.PDF_MODEL_SEND);
                if (pdfModel != null) {
                    String fileName = intent.getStringExtra(GlobalConstant.PDF_FILE_NAME);
                    splitFileExecutor = new SplitFileExecutor(this, fileName, MyApplication.getInstance().getArrayListSplit(), pdfModel.getAbsolutePath());
                    splitFileExecutor.executeTask();
                }

            }
            else if (typeTool == GlobalConstant.TOOL_LOCK_PDF) {
                PDFModel pdfModel = (PDFModel) intent.getSerializableExtra(GlobalConstant.PDF_MODEL_SEND);
                String password = intent.getStringExtra(GlobalConstant.PDF_SET_PASSWORD);
                if (pdfModel != null && password != null) {
                    setPasswordActivityExecutor = new SetPasswordActivityExecutor(ExecutingActivity.this, password, pdfModel);
                    setPasswordActivityExecutor.executeTask();
                }
            } else if (typeTool == GlobalConstant.TOOL_UNLOCK_PDF) {
                PDFModel pdfModel = (PDFModel) intent.getSerializableExtra(GlobalConstant.PDF_MODEL_SEND);
                String password = intent.getStringExtra(GlobalConstant.PDF_SET_PASSWORD);
                if (pdfModel != null && password != null) {
                    removePasswordActivityExecutor = new RemovePasswordActivityExecutor(ExecutingActivity.this, password, pdfModel);
                    removePasswordActivityExecutor.executeTask();
                }

            }
//            else if (typeTool == GlobalConstant.TOOL_PDF_TO_PHOTO) {
//                PDFModel pdfModel = (PDFModel) intent.getSerializableExtra(GlobalConstant.PDF_MODEL_SEND);
//
//            }
            else if (typeTool == GlobalConstant.TOOL_PHOTO_TO_PDF) {
                String fileName = intent.getStringExtra(GlobalConstant.PHOTO_2_PDF_FILE_NAME);

                photoToPdfExecutor = new PhotoToPdfExecutor(this, fileName, MyApplication.getInstance().getSelectedImages());
                photoToPdfExecutor.executeTask();
            }

        }
    }

    private void initViews() {
        //LayoutMotion 1
        btnStopExecutor = findViewById(R.id.btnStopExecutor);
        tvPercent = findViewById(R.id.operateProgressTv);
        progressBar = findViewById(R.id.progressbar);
        tvTool = findViewById(R.id.operateDescTv);
        //LayoutMotion 2
        tvPdfName = findViewById(R.id.fileNameTv);
        tvPdfPath = findViewById(R.id.filePathTv);
        tvResult = findViewById(R.id.titleTv);
        tvShare = findViewById(R.id.shareTv);
        tvOpenPdf = findViewById(R.id.openTv);
        ltAnimBg = findViewById(R.id.bgAnimView);
        ltAnimDone = findViewById(R.id.animationView);
        btnClose = findViewById(R.id.operateCloseImg);
        imgThumbnail = findViewById(R.id.previewImg);
        tvPageNumber = findViewById(R.id.indexTv);
        motionLayout1 = findViewById(R.id.motionLayout1);
        motionLayout2 = findViewById(R.id.motionLayout2);

//        tvOpenPdf.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                PdfUtils.openPDF(ExecutingActivity.this, pdfModelFinal);
//
//            }
//        });
        tvOpenPdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                File file = new File(pdfModelFinal.getAbsolutePath());
                Utils.openFile(ExecutingActivity.this, file);
            }
        });
        tvShare.setOnClickListener(v -> Utils.shareFile(ExecutingActivity.this, new File(pdfModelFinal.getFileUri())));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorCompress != null) {
            executorCompress.shutdownNow();
        }
        if (photoToPdfExecutor != null) {
            photoToPdfExecutor.shutdownNow();
        }
        if (mergedPdfExecutor != null) {
            mergedPdfExecutor.shutdownNow();
        }
        if (setPasswordActivityExecutor != null) {
            setPasswordActivityExecutor.shutdownNow();
        }
        if (removePasswordActivityExecutor != null) {
            removePasswordActivityExecutor.shutdownNow();
        }
        if (splitFileExecutor != null) {
            splitFileExecutor.shutdownNow();
        }
    }


}