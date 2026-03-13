package com.example.recipe.api;
import okhttp3.*;
import java.io.File;
import java.io.IOException;

public class RoboflowClient {
    static final OkHttpClient client = new OkHttpClient();

    public static String detect(File imageFile, String apiUrl, String apiKey) throws IOException {
        RequestBody reqFile = RequestBody.create(imageFile, MediaType.parse("image/jpeg"));
        MultipartBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("file", imageFile.getName(), reqFile)
                .build();

        okhttp3.HttpUrl url = okhttp3.HttpUrl.parse(apiUrl).newBuilder().addQueryParameter("api_key", apiKey).build();

        Request req = new Request.Builder().url(url).post(body).build();
        Response resp = client.newCall(req).execute();
        if (!resp.isSuccessful()) throw new IOException("Unexpected " + resp);
        return resp.body().string();
    }
}