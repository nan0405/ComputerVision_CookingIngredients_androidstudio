package com.example.recipe;

import org.json.JSONArray;
import org.json.JSONObject;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.recipe.adapter.RecipeAdapter;
import com.example.recipe.api.ApiClient;
import com.example.recipe.api.ApiService;
import com.example.recipe.model.Recipe;

import okhttp3.*;
import retrofit2.Call;
import retrofit2.Callback;


import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import java.util.Set;
import java.util.LinkedHashSet;
import android.text.TextUtils;

public class CameraActivity extends AppCompatActivity implements RecipeAdapter.OnItemClick {

    static final int REQUEST_IMAGE_CAPTURE = 1;
    static final int REQUEST_PICK_IMAGE = 2;
    static final int REQUEST_PERMISSION = 100;

    File photoFile;
    String currentPhotoPath;

    Button btnTake, btnPick;
    ImageView ivPreview;
    TextView tvResult, tvRecipeLabel;


    RecyclerView rv;
    ProgressBar pb;
    RecipeAdapter adapter;
    ApiService api;
    List<Recipe> recipeItems = new ArrayList<>();

    final String ROBOFLOW_API = "https://detect.roboflow.com/ingredients-agbcq-dzwzz/1";
    final String ROBOFLOW_API_KEY = "lqwyxtsUvkJbGv4iI5Dl";


    // ---------------------------- BẢN ĐỒ DỊCH -------------------------------
    private final Map<String, String> englishToVietnamese = new HashMap<>();

    private void setupVietnameseMap() {
        englishToVietnamese.put("all", "Tất cả");
        englishToVietnamese.put("Apricot", "Mơ");
        englishToVietnamese.put("Banana", "Chuối");
        englishToVietnamese.put("Cabbage", "Bắp cải");
        englishToVietnamese.put("Cheese", "Phô mai");
        englishToVietnamese.put("Coffee", "Cà phê");
        englishToVietnamese.put("Cooking-oil", "Dầu ăn");
        englishToVietnamese.put("Cucumber", "Dưa chuột");
        englishToVietnamese.put("Egg", "Trứng");
        englishToVietnamese.put("Garlic", "Tỏi");
        englishToVietnamese.put("Onion", "Hành tây");
        englishToVietnamese.put("Ham", "Thịt dăm bông");
        englishToVietnamese.put("Milk", "Sữa");
        englishToVietnamese.put("Mushroom", "Nấm");
        englishToVietnamese.put("Noodles", "Mì");
        englishToVietnamese.put("Orange", "Cam");
        englishToVietnamese.put("Salt", "Muối");
        englishToVietnamese.put("Spring onion", "Hành lá");
        englishToVietnamese.put("Sugar", "Đường");
        englishToVietnamese.put("Tomato", "Cà chua");
        englishToVietnamese.put("apple", "Táo");
        englishToVietnamese.put("asparagus", "Măng tây");
        englishToVietnamese.put("avocado", "Bơ");
        englishToVietnamese.put("bacon", "Thịt xông khói");
        englishToVietnamese.put("banana", "Chuối");
        englishToVietnamese.put("beef", "Thịt bò");
        englishToVietnamese.put("bell_pepper", "Ớt chuông");
        englishToVietnamese.put("blueberries", "Việt quất");
        englishToVietnamese.put("bok choy", "Cải thìa");
        englishToVietnamese.put("bread", "Bánh mì");
        englishToVietnamese.put("broccoli", "Bông cải xanh");
        englishToVietnamese.put("butter", "Bơ");
        englishToVietnamese.put("canned_tuna", "Cá ngừ đóng hộp");
        englishToVietnamese.put("carrots", "Cà rốt");
        englishToVietnamese.put("carrot", "Cà rốt");
        englishToVietnamese.put("cashew", "Hạt điều");
        englishToVietnamese.put("cauliflower", "Bông cải trắng");
        englishToVietnamese.put("cheese", "Phô mai");
        englishToVietnamese.put("chicken", "Thịt gà");
        englishToVietnamese.put("chicken breast", "Ức gà");
        englishToVietnamese.put("chicken thigh", "Đùi gà");
        englishToVietnamese.put("chicken wing", "Cánh gà");
        englishToVietnamese.put("chicken_breast", "Ức gà");
        englishToVietnamese.put("chilli", "Ớt");
        englishToVietnamese.put("chocolate", "Sô cô la");
        englishToVietnamese.put("coconut", "Dừa");
        englishToVietnamese.put("corn", "Bắp");
        englishToVietnamese.put("cream", "Kem");
        englishToVietnamese.put("cream-occluded", "Kem (bị che)");
        englishToVietnamese.put("cucumber", "Dưa chuột");
        englishToVietnamese.put("egg", "Trứng");
        englishToVietnamese.put("eggplant", "Cà tím");
        englishToVietnamese.put("eggs", "Trứng");
        englishToVietnamese.put("fennel", "Thì là");
        englishToVietnamese.put("flour", "Bột mì");
        englishToVietnamese.put("garlic", "Tỏi");
        englishToVietnamese.put("ginger", "Gừng");
        englishToVietnamese.put("goat_cheese", "Phô mai dê");
        englishToVietnamese.put("grated_cheese", "Phô mai bào");
        englishToVietnamese.put("green_beans", "Đậu que");
        englishToVietnamese.put("greenapple", "Táo xanh");
        englishToVietnamese.put("ground_beef", "Thịt bò xay");
        englishToVietnamese.put("guacamole", "Sốt Guacamole");
        englishToVietnamese.put("half onion", "Nửa củ hành");
        englishToVietnamese.put("ham", "Thịt dăm bông");
        englishToVietnamese.put("hash_brown", "Khoai tây chiên Hash Brown");
        englishToVietnamese.put("heavy_cream", "Kem tươi béo");
        englishToVietnamese.put("humus", "Sốt Hummus");
        englishToVietnamese.put("kiwi", "Kiwi");
        englishToVietnamese.put("leek", "Tỏi tây");
        englishToVietnamese.put("lemon", "Chanh vàng");
        englishToVietnamese.put("lettuce", "Rau xà lách");
        englishToVietnamese.put("lime", "Chanh xanh");
        englishToVietnamese.put("lobster tails", "Đuôi tôm hùm");
        englishToVietnamese.put("mango", "Xoài");
        englishToVietnamese.put("marmalade", "Mứt cam");
        englishToVietnamese.put("mayonaise", "Sốt Mayonnaise");
        englishToVietnamese.put("meatball", "Thịt viên");
        englishToVietnamese.put("melon", "Dưa lưới");
        englishToVietnamese.put("milk", "Sữa");
        englishToVietnamese.put("milk-occluded", "Sữa ");
        englishToVietnamese.put("mozzarella cheese", "Phô mai Mozzarella");
        englishToVietnamese.put("mushroom", "Nấm");
        englishToVietnamese.put("mushrooms", "Nấm");
        englishToVietnamese.put("onion", "Hành tây");
        englishToVietnamese.put("orange", "Cam");
        englishToVietnamese.put("oysters", "Hàu");
        englishToVietnamese.put("pak_choi", "Cải thìa");
        englishToVietnamese.put("parmasan_cheese", "Phô mai Parmesan");
        englishToVietnamese.put("pasta", "Mì ống Pasta");
        englishToVietnamese.put("pawpaw", "Đu đủ");
        englishToVietnamese.put("peach plant", "Cây đào");
        englishToVietnamese.put("pear", "Lê");
        englishToVietnamese.put("peas", "Đậu Hà Lan");
        englishToVietnamese.put("pineapple", "Dứa");
        englishToVietnamese.put("pork", "Thịt heo");
        englishToVietnamese.put("potato", "Khoai tây");
        englishToVietnamese.put("pumpkin", "Bí đỏ");
        englishToVietnamese.put("ramen-noodle", "Mì Ramen");
        englishToVietnamese.put("red-bell-pepper", "Ớt chuông đỏ");
        englishToVietnamese.put("rice", "Cơm");
        englishToVietnamese.put("salad", "Rau trộn Salad");
        englishToVietnamese.put("sausage", "Xúc xích");
        englishToVietnamese.put("shrimp", "Tôm");
        englishToVietnamese.put("sour cream-occluded", "Kem chua");
        englishToVietnamese.put("spinach", "Cải bó xôi");
        englishToVietnamese.put("strawberries", "Dâu tây");
        englishToVietnamese.put("strawberry", "Dâu tây");
        englishToVietnamese.put("sugar", "Đường");
        englishToVietnamese.put("sweet potato", "Khoai lang");
        englishToVietnamese.put("sweet_potato", "Khoai lang");
        englishToVietnamese.put("tofu", "Đậu phụ");
        englishToVietnamese.put("tomato", "Cà chua");
        englishToVietnamese.put("tomato_sauce", "Sốt cà chua");
        englishToVietnamese.put("tuna", "Cá ngừ");
        englishToVietnamese.put("yellow-bell-pepper", "Ớt chuông vàng");
        englishToVietnamese.put("yogurt", "Sữa chua");
        englishToVietnamese.put("zucchini", "Bí ngòi");
    }

    @Override
    protected void onCreate(Bundle savedInstance) {
        super.onCreate(savedInstance);
        setContentView(R.layout.activity_camera);

        btnTake = findViewById(R.id.btnTakePhoto);
        btnPick = findViewById(R.id.btnPickGallery);
        ivPreview = findViewById(R.id.ivPreview);
        tvResult = findViewById(R.id.tvResult);

        tvRecipeLabel = findViewById(R.id.tvRecipeLabel);
        pb = findViewById(R.id.progressBarCamera);
        rv = findViewById(R.id.rvCameraRecipes);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(recipeItems, this);
        rv.setAdapter(adapter);
        api = ApiClient.getService();

        tvRecipeLabel.setVisibility(View.GONE);
        rv.setVisibility(View.GONE);
        pb.setVisibility(View.GONE);

        requestPermissionsIfNeeded();
        setupVietnameseMap();

        btnTake.setOnClickListener(v -> dispatchTakePictureIntent());
        btnPick.setOnClickListener(v -> openGallery());
    }
    @Override
    public void onItemClick(Recipe r){
        Intent i = new Intent(this, RecipeDetailActivity.class);
        i.putExtra("recipe_id", r.getId());
        startActivity(i);
    }

    private String extractLabelsFromRoboflow(String json) {
        try {
            JSONObject root = new JSONObject(json);
            if (!root.has("predictions")) return "";
            JSONArray arr = root.getJSONArray("predictions");
            List<String> labels = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (o.has("class")) labels.add(o.getString("class"));
            }
            return String.join(",", labels);
        } catch (Exception e) { return ""; }
    }


    void searchRecipes(String ingredientsQuery) {
        if (ingredientsQuery.isEmpty()) {
            tvRecipeLabel.setText("❌ Không nhận dạng được nguyên liệu nào để tìm kiếm.");
            tvRecipeLabel.setVisibility(View.VISIBLE);
            rv.setVisibility(View.GONE);
            return;
        }

        Log.d("CameraActivity", "Đang tìm kiếm với chuỗi: " + ingredientsQuery); // DEBUG

        tvRecipeLabel.setText("Món ăn gợi ý:");
        tvRecipeLabel.setVisibility(View.VISIBLE);
        pb.setVisibility(View.VISIBLE);
        rv.setVisibility(View.VISIBLE);

        api.searchRecipes(ingredientsQuery).enqueue(new Callback<List<Recipe>>() {
            @Override
            public void onResponse(Call<List<Recipe>> call, retrofit2.Response<List<Recipe>> res) {
                pb.setVisibility(View.GONE);
                if (res.isSuccessful() && res.body() != null) {

                    Log.d("CameraActivity", "Số món ăn API trả về: " + res.body().size());

                    recipeItems = res.body();
                    adapter.setData(recipeItems);
                    if (recipeItems.isEmpty()) {
                        tvRecipeLabel.setText("Món ăn gợi ý: (Không tìm thấy món ăn nào phù hợp)");
                    }
                } else {
                    try {
                        String errorBody = res.errorBody().string();
                        Log.e("API_ERROR_SEARCH", errorBody);
                        tvRecipeLabel.setText("Món ăn gợi ý: (Lỗi phản hồi API: " + res.code() + ")");
                    } catch (IOException e) {
                        tvRecipeLabel.setText("Món ăn gợi ý: (Lỗi phản hồi API)");
                    }
                }
            }
            @Override
            public void onFailure(Call<List<Recipe>> call, Throwable t) {
                pb.setVisibility(View.GONE);
                Log.e("CameraActivity", "Lỗi kết nối tìm kiếm Retrofit:", t);
                tvRecipeLabel.setText("Món ăn gợi ý: (Lỗi kết nối tìm kiếm: "+t.getMessage()+")");
            }
        });
    }

    void sendToRoboflow(File f) {
        tvResult.setText("Đang nhận diện...");
        tvRecipeLabel.setVisibility(View.GONE);
        rv.setVisibility(View.GONE);
        pb.setVisibility(View.GONE);

        OkHttpClient client = new OkHttpClient();

        RequestBody reqFile = RequestBody.create(f, MediaType.parse("image/jpeg"));

        HttpUrl url = HttpUrl.parse(ROBOFLOW_API).newBuilder()
                .addQueryParameter("api_key", ROBOFLOW_API_KEY)
                .build();

        MultipartBody.Builder mb = new MultipartBody.Builder().setType(MultipartBody.FORM);
        mb.addFormDataPart("file", f.getName(), reqFile);

        Request request = new Request.Builder().url(url).post(mb.build()).build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(okhttp3.Call call, IOException e) {
                runOnUiThread(() ->
                        tvResult.setText("❌ Lỗi gửi Roboflow: " + e.getMessage())
                );
            }

            @Override
            public void onResponse(okhttp3.Call call, okhttp3.Response response) throws IOException {
                if (!response.isSuccessful()) {
                    runOnUiThread(() -> tvResult.setText("❌ Lỗi Roboflow: " + response.code()));
                    return;
                }

                String body = response.body().string();

                try {
                    JSONObject obj = new JSONObject(body);

                    JSONArray preds = obj.getJSONArray("predictions");
                    if (preds.length() == 0) {
                        runOnUiThread(() -> tvResult.setText("❌ Không nhận dạng được nguyên liệu nào."));
                        return;
                    }

                    Set<String> uniqueVietnameseNames = new LinkedHashSet<>();
                    Set<String> uniqueVietnameseQueryLabels = new LinkedHashSet<>();

                    for (int i = 0; i < preds.length(); i++) {
                        JSONObject item = preds.getJSONObject(i);
                        String nameEn = item.getString("class");

                        String nameVi = englishToVietnamese.containsKey(nameEn) ? englishToVietnamese.get(nameEn) : cap(nameEn);

                        uniqueVietnameseNames.add(nameVi);
                        uniqueVietnameseQueryLabels.add(nameVi);
                    }

                    String ingredientsVi = TextUtils.join(",", uniqueVietnameseQueryLabels);

                    String resultText = "✅ KẾT QUẢ: " + TextUtils.join(", ", uniqueVietnameseNames);

                    runOnUiThread(() -> {
                        tvResult.setText(resultText);
                        searchRecipes(ingredientsVi);
                    });

                } catch (Exception e) {
                    runOnUiThread(() -> tvResult.setText("❌ Lỗi đọc/phân tích JSON: " + e.getMessage()));
                }
            }
        });
    }

    // ---------------------- UTILS ---------------------
    private String cap(String s) {
        if (s == null || s.length() == 0) return s;
        // Chuẩn hóa tên (ví dụ: "chicken_breast" thành "Chicken breast")
        return s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1).replace("_", " ");
    }

    // ---------------------------- PERMISSIONS -------------------------------
    private void requestPermissionsIfNeeded() {
        String[] permissions;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES
            };
        } else {
            permissions = new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE
            };
        }

        boolean need = false;
        for (String p : permissions) {
            if (ContextCompat.checkSelfPermission(this, p)
                    != PackageManager.PERMISSION_GRANTED) {
                need = true;
            }
        }

        if (need) {
            ActivityCompat.requestPermissions(this, permissions, REQUEST_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] results) {
        super.onRequestPermissionsResult(req, perms, results);

        if (req == REQUEST_PERMISSION) {
            for (int r : results) {
                if (r != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(this, "Bạn phải cấp quyền để dùng Camera/Gallery", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }
    }

    // ----------------------------- CAMERA ---------------------------------
    private void dispatchTakePictureIntent() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Chưa cấp quyền Camera!", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent takeIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (takeIntent.resolveActivity(getPackageManager()) != null) {
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                Toast.makeText(this, "Không tạo được file ảnh!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (photoFile == null) {
                Toast.makeText(this, "File ảnh bị null!", Toast.LENGTH_SHORT).show();
                return;
            }

            Uri photoURI = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    photoFile
            );

            takeIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
            startActivityForResult(takeIntent, REQUEST_IMAGE_CAPTURE);
        }
    }

    File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File storageDir = getExternalFilesDir(null);

        File image = new File(storageDir, "IMG_" + timeStamp + ".jpg");
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    // ----------------------------- GALLERY ---------------------------------
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);

        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    private File uriToFile(Uri uri) throws IOException {
        InputStream is = getContentResolver().openInputStream(uri);
        File temp = File.createTempFile("gallery", ".jpg", getCacheDir());
        FileOutputStream fos = new FileOutputStream(temp);

        byte[] buf = new byte[1024];
        int len;
        while ((len = is.read(buf)) != -1) {
            fos.write(buf, 0, len);
        }
        is.close();
        fos.close();
        return temp;
    }

    // ----------------------------- RESULT ---------------------------------
    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);

        if (res != RESULT_OK) return;

        // CAMERA RESULT
        if (req == REQUEST_IMAGE_CAPTURE) {

            if (photoFile == null || !photoFile.exists()) {
                Toast.makeText(this, "Không tìm thấy ảnh từ Camera!", Toast.LENGTH_SHORT).show();
                return;
            }

            Bitmap bitmap = safeDecodeBitmap(photoFile.getAbsolutePath());
            if (bitmap == null) {
                Toast.makeText(this, "Không đọc được ảnh Camera!", Toast.LENGTH_SHORT).show();
                return;
            }

            ivPreview.setImageBitmap(bitmap);
            sendToRoboflow(photoFile);
        }

        // GALLERY RESULT
        if (req == REQUEST_PICK_IMAGE && data != null) {
            Uri uri = data.getData();
            if (uri == null) return;

            try {
                File file = uriToFile(uri);
                Bitmap bm = safeDecodeBitmap(file.getAbsolutePath());

                if (bm != null)
                    ivPreview.setImageBitmap(bm);

                sendToRoboflow(file);

            } catch (Exception e) {
                Toast.makeText(this, "Không đọc được ảnh từ thư viện!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ---------------------- SAFE DECODE (tránh crash OOM) ---------------------
    private Bitmap safeDecodeBitmap(String path) {
        try {
            BitmapFactory.Options opt = new BitmapFactory.Options();
            opt.inSampleSize = 2; // giảm 1/2 size

            Bitmap bm = BitmapFactory.decodeFile(path, opt);

            if (bm != null)
                return Bitmap.createScaledBitmap(bm, 800, 800, true);

            return null;

        } catch (Exception e) {
            return null;
        }
    }
}