package com.example.farmtohome;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AddProductActivity
        extends AppCompatActivity {

    EditText productName,
            productPrice,
            productQuantity;

    Spinner unitSpinner,
            categorySpinner;

    Button addBtn,
            selectImageBtn;

    ImageView productImage;

    DatabaseReference databaseReference;

    Uri imageUri;

    private static final int CAMERA_REQUEST = 100;

    private static final int GALLERY_REQUEST = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_addproduct);

        // INITIALIZE VIEWS

        productName =
                findViewById(R.id.productName);

        productPrice =
                findViewById(R.id.productPrice);

        productQuantity =
                findViewById(R.id.productQuantity);

        unitSpinner =
                findViewById(R.id.unitSpinner);

        categorySpinner =
                findViewById(R.id.categorySpinner);

        addBtn =
                findViewById(R.id.addBtn);

        selectImageBtn =
                findViewById(R.id.selectImageBtn);

        productImage =
                findViewById(R.id.productImage);

        // UNIT SPINNER

        String[] units = {

                "Select Unit",

                "kg",

                "dozen",

                "liter",

                "piece",

                "box",

                "gram",

                "ml"
        };

        ArrayAdapter<String> unitAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        units
                );

        unitSpinner.setAdapter(unitAdapter);

        // CATEGORY SPINNER

        String[] categories = {

                "Select Category",

                "Fruits",

                "Vegetables",

                "Dairy",

                "Grains",

                "Flowers",

                "Dry Fruits",

                "Spices"
        };

        ArrayAdapter<String> categoryAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_dropdown_item,
                        categories
                );

        categorySpinner.setAdapter(
                categoryAdapter);

        // FIREBASE

        databaseReference =
                FirebaseDatabase.getInstance()
                        .getReference("Products");

        // PERMISSIONS

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_EXTERNAL_STORAGE
                    },
                    1
            );
        }

        // SELECT IMAGE

        selectImageBtn.setOnClickListener(v -> {

            String[] options = {

                    "Take Photo",

                    "Choose from Gallery"
            };

            AlertDialog.Builder builder =
                    new AlertDialog.Builder(
                            AddProductActivity.this);

            builder.setTitle("Select Image");

            builder.setItems(options,
                    (dialog, which) -> {

                        // CAMERA

                        if (which == 0) {

                            Intent cameraIntent =
                                    new Intent(
                                            MediaStore.ACTION_IMAGE_CAPTURE);

                            startActivityForResult(
                                    cameraIntent,
                                    CAMERA_REQUEST
                            );
                        }

                        // GALLERY

                        else {

                            Intent galleryIntent =
                                    new Intent();

                            galleryIntent.setType("image/*");

                            galleryIntent.setAction(
                                    Intent.ACTION_GET_CONTENT);

                            startActivityForResult(
                                    galleryIntent,
                                    GALLERY_REQUEST
                            );
                        }

                    });

            builder.show();

        });

        // ADD PRODUCT

        addBtn.setOnClickListener(v -> {

            String name =
                    productName.getText()
                            .toString()
                            .trim();

            String price =
                    productPrice.getText()
                            .toString()
                            .trim();

            String quantity =
                    productQuantity.getText()
                            .toString()
                            .trim();

            String unit =
                    unitSpinner.getSelectedItem()
                            .toString();

            String category =
                    categorySpinner.getSelectedItem()
                            .toString();

            // VALIDATION

            if (TextUtils.isEmpty(name)) {

                productName.setError(
                        "Enter product name");

                return;
            }

            if (TextUtils.isEmpty(price)) {

                productPrice.setError(
                        "Enter product price");

                return;
            }

            if (TextUtils.isEmpty(quantity)) {

                productQuantity.setError(
                        "Enter quantity");

                return;
            }

            if (unit.equals("Select Unit")) {

                Toast.makeText(
                        this,
                        "Please Select Product Unit",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if(category.equals("Select Category")) {

                Toast.makeText(
                        this,
                        "Please Select Product Category",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (imageUri == null) {

                Toast.makeText(
                        this,
                        "Please Select Product Image",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // FIREBASE USER

            FirebaseUser user =
                    FirebaseAuth.getInstance()
                            .getCurrentUser();

            if (user == null) {

                Toast.makeText(
                        this,
                        "Please Login Again",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String farmerId =
                    user.getUid();

            // PRODUCT ID

            String productId =
                    databaseReference.push().getKey();

            // PRODUCT DATA

            HashMap<String, Object> productMap =
                    new HashMap<>();

            productMap.put(
                    "productId",
                    productId);

            productMap.put(
                    "name",
                    name);

            productMap.put(
                    "price",
                    "₹" + price + "/" + unit);

            productMap.put(
                    "quantity",
                    quantity);

            productMap.put(
                    "unit",
                    unit);

            productMap.put(
                    "category",
                    category);

            productMap.put(
                    "farmerId",
                    farmerId);

            productMap.put(
                    "outOfStock",
                    false);

            // CLOUDINARY IMAGE UPLOAD

            MediaManager.get().upload(imageUri)

                    .callback(new UploadCallback() {

                        @Override
                        public void onStart(
                                String requestId) {

                            Toast.makeText(
                                    AddProductActivity.this,
                                    "Uploading Image...",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                        @Override
                        public void onProgress(
                                String requestId,
                                long bytes,
                                long totalBytes) {

                        }

                        @Override
                        public void onSuccess(
                                String requestId,
                                Map resultData) {

                            String imageUrl =
                                    resultData.get(
                                                    "secure_url")
                                            .toString();

                            productMap.put(
                                    "imageUrl",
                                    imageUrl);

                            // SAVE PRODUCT

                            databaseReference
                                    .child(productId)
                                    .setValue(productMap)

                                    .addOnSuccessListener(
                                            unused -> {

                                                Toast.makeText(
                                                        AddProductActivity.this,
                                                        "Product Added Successfully",
                                                        Toast.LENGTH_SHORT
                                                ).show();

                                                // CLEAR FIELDS

                                                productName.setText("");

                                                productPrice.setText("");

                                                productQuantity.setText("");

                                                unitSpinner.setSelection(0);

                                                categorySpinner.setSelection(0);

                                                productImage
                                                        .setImageResource(0);

                                                imageUri = null;

                                            })

                                    .addOnFailureListener(
                                            e -> {

                                                Toast.makeText(
                                                        AddProductActivity.this,
                                                        e.getMessage(),
                                                        Toast.LENGTH_SHORT
                                                ).show();
                                            });
                        }

                        @Override
                        public void onError(
                                String requestId,
                                ErrorInfo error) {

                            Toast.makeText(
                                    AddProductActivity.this,
                                    error.getDescription(),
                                    Toast.LENGTH_SHORT
                            ).show();
                        }

                        @Override
                        public void onReschedule(
                                String requestId,
                                ErrorInfo error) {

                        }
                    })

                    .dispatch();

        });
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            @Nullable Intent data) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data);

        // CAMERA IMAGE

        if (requestCode == CAMERA_REQUEST
                && resultCode == Activity.RESULT_OK
                && data != null) {

            Bitmap photo =
                    (Bitmap) data.getExtras()
                            .get("data");

            productImage.setImageBitmap(photo);

            imageUri = data.getData();
        }

        // GALLERY IMAGE

        if (requestCode == GALLERY_REQUEST
                && resultCode == Activity.RESULT_OK
                && data != null
                && data.getData() != null) {

            imageUri = data.getData();

            try {

                Bitmap bitmap =
                        MediaStore.Images.Media.getBitmap(
                                getContentResolver(),
                                imageUri
                        );

                productImage
                        .setImageBitmap(bitmap);

            } catch (IOException e) {

                e.printStackTrace();
            }
        }
    }
}