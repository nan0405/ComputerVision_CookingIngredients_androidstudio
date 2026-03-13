package com.example.recipe;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    EditText etIngredients;
    Button btnSearch, btnCamera;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_main);

        etIngredients = findViewById(R.id.etIngredients);
        btnSearch = findViewById(R.id.btnSearch);
        btnCamera = findViewById(R.id.btnCamera);

        btnSearch.setOnClickListener(v -> {
            String q = etIngredients.getText().toString().trim();
            Intent i = new Intent(MainActivity.this, RecipeListActivity.class);
            i.putExtra("query", q);
            startActivity(i);
        });

        btnCamera.setOnClickListener(v -> {
            Intent i = new Intent(MainActivity.this, CameraActivity.class);
            startActivity(i);
        });

    }
}