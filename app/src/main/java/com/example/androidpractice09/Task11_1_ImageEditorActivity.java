package com.example.androidpractice09;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

public class Task11_1_ImageEditorActivity extends AppCompatActivity {
    private Task11_1_EditView editView;
    private Button btnPick, btnRotate, btnCrop, btnGray, btnSepia, btnSharpen, btnBlur;
    private Button btnUndo, btnRedo, btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_editor);

        // 初始化视图
        editView = findViewById(R.id.editView);
        btnPick = findViewById(R.id.btnPick);
        btnRotate = findViewById(R.id.btnRotate);
        btnCrop = findViewById(R.id.btnCrop);
        btnGray = findViewById(R.id.btnGray);
        btnSepia = findViewById(R.id.btnSepia);
        btnSharpen = findViewById(R.id.btnSharpen);
        btnBlur = findViewById(R.id.btnBlur);
        btnUndo = findViewById(R.id.btnUndo);
        btnRedo = findViewById(R.id.btnRedo);
        btnSave = findViewById(R.id.btnSave);

        // 请求权限
        requestPermissions();

        // 选图
        btnPick.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // 旋转
        btnRotate.setOnClickListener(v -> editView.rotate(90));

        // 裁剪
        btnCrop.setOnClickListener(v -> editView.crop(800, 800));

        // 滤镜
        btnGray.setOnClickListener(v -> editView.toGray());
        btnSepia.setOnClickListener(v -> editView.toSepia());
        btnSharpen.setOnClickListener(v -> editView.sharpen());
        btnBlur.setOnClickListener(v -> editView.blur());

        // 撤销/重做
        btnUndo.setOnClickListener(v -> editView.undo());
        btnRedo.setOnClickListener(v -> editView.redo());

        // 保存
        btnSave.setOnClickListener(v -> {
            Bitmap bmp = editView.getCurrentBitmap();
            if (bmp == null) {
                Toast.makeText(this, "请先选图", Toast.LENGTH_SHORT).show();
                return;
            }
            saveToGallery(bmp);
        });
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 100);
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
            }
        }
    }

    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            new ActivityResultCallback<Uri>() {
                @Override
                public void onActivityResult(Uri uri) {
                    if (uri != null) {
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                            editView.setImageBitmap(bitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                            Toast.makeText(Task11_1_ImageEditorActivity.this, "加载图片失败", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

    private void saveToGallery(Bitmap bitmap) {
        String fileName = "edit_" + System.currentTimeMillis() + ".jpg";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ImageEditor");
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri != null) {
                try {
                    OutputStream os = getContentResolver().openOutputStream(uri);
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, os);
                    if (os != null) os.close();
                    Toast.makeText(this, "保存成功！", Toast.LENGTH_LONG).show();
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
                }
            }
        } else {
            String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES) + "/ImageEditor/";
            File dir = new File(path);
            if (!dir.exists()) dir.mkdirs();
            File file = new File(path + fileName);
            try {
                FileOutputStream fos = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.close();
                MediaStore.Images.Media.insertImage(getContentResolver(), file.getAbsolutePath(), fileName, null);
                Toast.makeText(this, "保存成功！", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "保存失败", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
