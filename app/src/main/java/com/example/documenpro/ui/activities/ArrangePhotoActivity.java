package com.example.documenpro.ui.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.h6ah4i.android.widget.advrecyclerview.animator.DraggableItemAnimator;
import com.h6ah4i.android.widget.advrecyclerview.animator.GeneralItemAnimator;
import com.h6ah4i.android.widget.advrecyclerview.draggable.RecyclerViewDragDropManager;
import com.example.documenpro.GlobalConstant;
import com.example.documenpro.MyApplication;
import com.example.documenpro.R;
import com.example.documenpro.SharedPreferenceUtils;
import com.example.documenpro.adapter.PhotoAdapter;
import com.example.documenpro.listener.OnConfirmListener;
import com.example.documenpro.listener.OnRemovePhoto;
import com.example.documenpro.listener.RenameDialogListener;
import com.example.documenpro.model.Photo;
import com.example.documenpro.photopick.Matisse;
import com.example.documenpro.utils.DialogUtils;
import com.example.documenpro.utils.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ArrangePhotoActivity extends AppCompatActivity {
    private PhotoAdapter adapter;

    private ArrayList<Photo> arrayListPhoto;

    private LinearLayout llTip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_arrange_photo);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
//        NativeAdsAdmob.showNativeBig7(this, null);
        arrayListPhoto = new ArrayList<>();
        initToolBar();
        initViews();
        Intent intent = getIntent();
        if (intent != null) {
            List<String> arrayList = Matisse.obtainPathResult(intent);
            for (int i = 0; i < arrayList.size(); i++) {
                arrayListPhoto.add(new Photo(arrayList.get(i), i));
            }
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
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        Utils.showConfirmDialog(this, GlobalConstant.DIALOG_CONFIRM_EXIT_PHOTO_2_PDF, new OnConfirmListener() {
            @Override
            public void onConfirm() {
                finish();
            }

        });
    }

    private void initViews() {

        llTip = findViewById(R.id.tipsLl);

        if (SharedPreferenceUtils.getInstance(this).getBoolean(GlobalConstant.PHOTO_ORDER_TIP, false)) {
            llTip.setVisibility(View.GONE);
        }


        findViewById(R.id.tipsCloseIv).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                llTip.animate().translationY((float) (-llTip.getHeight())).alpha(0.0f).setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        llTip.setVisibility(View.GONE);
                        SharedPreferenceUtils.getInstance(ArrangePhotoActivity.this).setBoolean(GlobalConstant.PHOTO_ORDER_TIP, true);
                    }
                });
            }
        });
        RecyclerView recyclerView = findViewById(R.id.galleryRv);
        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(this, 2, RecyclerView.VERTICAL, false);
        RecyclerViewDragDropManager mRecyclerViewDragDropManager = new RecyclerViewDragDropManager();
//        mRecyclerViewDragDropManager.setDraggingItemShadowDrawable(
//                (NinePatchDrawable) ContextCompat.getDrawable(this, R.drawable.material_shadow_z3));

        mRecyclerViewDragDropManager.setInitiateOnLongPress(true);
        mRecyclerViewDragDropManager.setInitiateOnMove(false);
        mRecyclerViewDragDropManager.setLongPressTimeout(750);

        // setup dragging item effects (NOTE: DraggableItemAnimator is required)
        mRecyclerViewDragDropManager.setDragStartItemAnimationDuration(250);
        mRecyclerViewDragDropManager.setDraggingItemAlpha(0.8f);
        mRecyclerViewDragDropManager.setDraggingItemScale(1.3f);
        mRecyclerViewDragDropManager.setDraggingItemRotation(15.0f);

        final PhotoAdapter myItemAdapter = new PhotoAdapter(this, arrayListPhoto, new OnRemovePhoto() {
            @Override
            public void onRemove(int position) {
                arrayListPhoto.remove(position);
                adapter.notifyItemRemoved(position);
                adapter.notifyDataSetChanged();


                if (arrayListPhoto.isEmpty()) {
                    finish();
                }


            }
        });
        adapter = myItemAdapter;
        RecyclerView.Adapter mWrappedAdapter = mRecyclerViewDragDropManager.createWrappedAdapter(myItemAdapter);      // wrap for dragging
        GeneralItemAnimator animator = new DraggableItemAnimator(); // DraggableItemAnimator is required to make item animations properly.

        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setAdapter(mWrappedAdapter);
        recyclerView.setItemAnimator(animator);

        mRecyclerViewDragDropManager.attachRecyclerView(recyclerView);


        AppCompatTextView btnConvert = findViewById(R.id.continueTv);
        btnConvert.setEnabled(true);

        btnConvert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArrayList<String> arrayUri = new ArrayList<>();
                for (int i = 0; i < arrayListPhoto.size(); i++) {
                    arrayUri.add(arrayListPhoto.get(i).getFilePath());
                }

                String nameFile = "Photo2PDF" + System.currentTimeMillis();
                DialogUtils.showRenameDialog(ArrangePhotoActivity.this, nameFile, new RenameDialogListener() {
                    @Override
                    public void onRenameDialog(String newName) {
                        String filename = newName + System.currentTimeMillis();
                        MyApplication.getInstance().setSelectedImages(arrayUri);
                        Intent intent = new Intent(ArrangePhotoActivity.this, ExecutingActivity.class);
                        intent.putExtra(GlobalConstant.TOOL_TYPE, GlobalConstant.TOOL_PHOTO_TO_PDF);
                        intent.putExtra(GlobalConstant.PHOTO_2_PDF_FILE_NAME, filename);
                        startActivity(intent);
                        finish();
                    }

                });


            }
        });

    }
}