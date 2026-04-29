package com.service.request;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;

import org.json.simple.JSONObject;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.Button;

public class FollowRequest {
    // send id followed cho server:
    public void transferFollowedID(int idFollower, int idFollowed, String state, Button followBtn) {
    	System.out.println("đang gửi request follow...");
        // Tạo một task để thực hiện request HTTP trong background thread
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                try {
                    String serverURL = "http://localhost:8081/api/follow";
                    URL url = new URL(serverURL);

                    // Cấu hình Proxy (Burp Suite Proxy mặc định: 127.0.0.1:8080)
                    Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress("127.0.0.1", 8081));

                    HttpURLConnection connection = (HttpURLConnection) url.openConnection(proxy);

                    connection.setRequestMethod("POST");
                    connection.setRequestProperty("Content-Type", "application/json");
                    connection.setDoOutput(true);

                    // Tạo JSON chứa userID và idFollowed
                    JSONObject json = new JSONObject();
                    json.put("action", "FOLLOW_USER");
                    json.put("followerID", idFollower);
                    json.put("followedID", idFollowed);
                    json.put("state", state); // follow hoặc unfollow

                    // Gửi dữ liệu
                    try (OutputStream os = connection.getOutputStream()) {
                        os.write(json.toJSONString().getBytes("utf-8"));
                    }

                    // Kiểm tra phản hồi từ server:
                    checkResponseFromServerHttp(connection, followBtn);

                } catch (Exception e) {
                    e.printStackTrace();
                }
                return null;
            }
        };

        // Thực thi task trong background thread
        Thread thread = new Thread(task);
        thread.setDaemon(true);  // Đảm bảo thread này sẽ không gây lỗi khi ứng dụng đóng
        thread.start();
    }

    // check phản hồi từ server sau khi transfer idFollowed:
    public void checkResponseFromServerHttp(HttpURLConnection connection, Button followBtn) throws IOException {
        int responseCode = connection.getResponseCode();
        if (responseCode == 200) {
            // Nếu mã phản hồi là 200 (thành công), thay đổi text của button followBtn
            Platform.runLater(() -> { // Đảm bảo cập nhật giao diện trên thread chính
                if ("Follow".equals(followBtn.getText())) {
                    followBtn.setText("Unfollow");
                } else {
                    followBtn.setText("Follow");
                }
            });
        } else {
            System.out.println("Server returned non-OK status: " + responseCode);
        }
    }

}
