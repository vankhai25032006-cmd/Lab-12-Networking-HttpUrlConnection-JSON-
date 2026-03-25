package com.example.lab12networkinghttpurlconnectionjson; // ✅ Đã sửa đúng chuẩn package của bạn

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {

    private TextView tvTitle;
    private Button btnGet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // Giữ nguyên code tràn viền mặc định của bạn
        setContentView(R.layout.activity_main);

        // Giữ nguyên code xử lý Padding cho tai thỏ/thanh trạng thái mặc định của bạn
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Ánh xạ các View từ file giao diện XML
        tvTitle = findViewById(R.id.tvTitle);
        btnGet = findViewById(R.id.btnGet);

        // 2. Bắt sự kiện Click nút bấm
        btnGet.setOnClickListener(v -> {
            tvTitle.setText("Đang tải dữ liệu, vui lòng chờ...");
            taiDuLieuTuApi();
        });
    }

    private void taiDuLieuTuApi() {
        // Tạo luồng phụ Thread để không làm đơ giao diện khi load mạng
        new Thread(() -> {
            String ketQuaJson = "";
            try {
                // Bước A: Tạo đường dẫn URL và mở kết nối
                URL url = new URL("https://jsonplaceholder.typicode.com/posts");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                // Bước B: Đọc InputStream (Dữ liệu mạng trả về) thành chuỗi String JSON
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder stringBuilder = new StringBuilder();
                String tungDong;

                while ((tungDong = reader.readLine()) != null) {
                    stringBuilder.append(tungDong);
                }
                reader.close();
                connection.disconnect();

                ketQuaJson = stringBuilder.toString();

                // Bước C: Phân tích JSON (API trả về mảng danh sách [{}, {}] nên dùng JSONArray)
                JSONArray danhSachBaiViet = new JSONArray(ketQuaJson);

                if (danhSachBaiViet.length() > 0) {
                    // Lấy bài viết đầu tiên ở vị trí index = 0
                    JSONObject baiVietDauTien = danhSachBaiViet.getJSONObject(0);
                    // Bóc tách lấy trường "title"
                    String tieuDe = baiVietDauTien.getString("title");

                    // Bước D: Đẩy tiêu đề lên TextView ở giao diện chính
                    runOnUiThread(() -> tvTitle.setText("Tiêu đề bài đầu tiên:\n\n" + tieuDe));
                }

            } catch (Exception e) {
                e.printStackTrace();
                // Nếu bị lỗi kết nối hoặc quên cấp quyền Internet, app sẽ báo lỗi
                runOnUiThread(() -> tvTitle.setText("Không thể lấy dữ liệu! Hãy kiểm tra Internet hoặc quyền ứng dụng."));
            }
        }).start(); // Chạy luồng
    }
}