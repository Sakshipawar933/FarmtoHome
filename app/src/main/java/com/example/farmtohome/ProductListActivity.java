package com.example.farmtohome;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.ImageView;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class ProductListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        ImageView img = findViewById(R.id.productImageView);
        TextView txt = findViewById(R.id.productText);

        ArrayList<String> productList = getIntent().getStringArrayListExtra("products");
        String imageString = getIntent().getStringExtra("image");

         if(productList != null){
            txt.setText(productList.get(0));
        }

        if(imageString != null){
            Uri uri = Uri.parse(imageString);
            img.setImageURI(uri);
        }
    }
}