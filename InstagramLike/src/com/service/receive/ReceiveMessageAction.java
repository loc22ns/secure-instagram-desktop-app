//package com.service.receive;
//
//import com.common.Session;
//import com.controller.MessageController;
//import com.service.request.SendMessageAction;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.net.URI;
//import java.util.Base64;
//
//import org.java_websocket.client.WebSocketClient;
//import org.java_websocket.handshake.ServerHandshake;
//import org.json.simple.JSONObject;
//import org.json.simple.parser.JSONParser;
//import org.json.simple.parser.ParseException;
//
//import javafx.application.Platform;
//import javafx.scene.control.Alert;
//import javafx.scene.control.ProgressBar;
//import javafx.scene.control.Alert.AlertType;
//import javafx.scene.layout.VBox;
//import javafx.stage.FileChooser;
//
//public class ReceiveMessageAction extends WebSocketClient {
//	private MessageController messageController;
//
//	public ReceiveMessageAction(URI serverUri, MessageController messageController) {
//		super(serverUri);
//		this.messageController = messageController;
//	}
//
//	@Override
//	public void onOpen(ServerHandshake handshakedata) {
//		System.out.println("Connected to Server !");
//		JSONObject jsonObject = new JSONObject();
//		jsonObject.put("action", "CONNECT TO WEBSOCKET SERVER");
//		jsonObject.put("webSocketClient_id", Session.getUserID());
//		this.send(jsonObject.toJSONString());
//	}
//
//	@Override
//	public void onMessage(String message) {
//		try {
//			JSONObject object = (JSONObject) (new JSONParser().parse(message));
//			String action = (String) object.get("action");
//
//			// Xử lý nhận tin nhắn
//			if (action.equals("CHAT")) {
//				handleChatMessage(object);
//			}
//			// Xử lý nhận thông báo file đã được gửi
//			else if (action.equals("FILE_IS_RECEIVED")) {
//				handleFileReceived(object);
//			}
//			// Xử lý nhận nội dung file
//			else if (action.equals("FILE_CONTENT")) {
//				handleFileContent(object);
//			}
//
//		} catch (ParseException e) {
//			e.printStackTrace();
//		}
//	}
//
//	// Xử lý nhận tin nhắn
//	private void handleChatMessage(JSONObject object) {
//		String messageContent = (String) object.get("message_content");
//		Long senderID = (Long) object.get("senderID");
//		Long receiverID = (Long) object.get("receiverID");
//		String time = (String) object.get("send_time");
//
//		if (Session.getUserID() == receiverID) {
//			Platform.runLater(() -> {
//				try {
//					messageController.showReceiverMessage(senderID.intValue(), receiverID.intValue(), messageContent,
//							time, "message_text");
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//			});
//		}
//	}
//
//	// Xử lý nhận thông báo file đã được gửi
//	private void handleFileReceived(JSONObject object) {
//		Long senderID = (Long) object.get("senderID");
//		Long receiverID = (Long) object.get("receiverID");
//		String filename = (String) object.get("file_name");
//		String time = (String) object.get("send_time");
//
//		if (Session.getUserID() == receiverID) {
//			Platform.runLater(() -> {
//				try {
//					messageController.showReceiverMessage(senderID.intValue(), receiverID.intValue(), filename, time,
//							"file");
//				} catch (IOException e) {
//					e.printStackTrace();
//				}
//			});
//		}
//	}
//
//	// Xử lý nhận nội dung file
//	private void handleFileContent(JSONObject object) {
//		Long file_id = (Long) object.get("file_id");
//		String base64FileData = (String) object.get("file_data");
//		byte[] file_data = Base64.getDecoder().decode(base64FileData);
//
//		saveFile(SendMessageAction.extension, file_data);
//	}
//
//	// Lưu file
//	public void saveFile(String extension, byte[] fileData) {
//		try {
//			Platform.runLater(() -> {
//				FileChooser fileChooser = new FileChooser();
//				fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("All Files", extension));
//				File fileToSave = fileChooser.showSaveDialog(null);
//				if (fileToSave != null) {
//					if (fileToSave.exists()) {
//						fileToSave.delete(); // Nếu tệp đã tồn tại, xóa đi trước khi lưu
//					}
//
//					// Tạo ProgressBar để hiển thị tiến trình
//					ProgressBar progressBar = new ProgressBar(0); // Khởi tạo giá trị tiến độ ban đầu là 0
//					progressBar.setPrefWidth(300);
//
//					// Tạo một Dialog và thêm ProgressBar vào nó
//					Alert alert = new Alert(AlertType.INFORMATION);
//					alert.setTitle("Saving File");
//					alert.setHeaderText("Please wait while the file is being saved...");
//
//					VBox content = new VBox(10, progressBar);
//					alert.getDialogPane().setContent(content);
//
//					// Hiển thị Alert
//					alert.show();
//
//					// Tạo một thread để thực hiện lưu file và cập nhật tiến độ
//					new Thread(() -> {
//						try (FileOutputStream fos = new FileOutputStream(fileToSave)) {
//							int totalSize = fileData.length;
//							int bufferSize = 1024; // Kích thước buffer để đọc và ghi từng phần
//							int bytesWritten = 0;
//
//							// Ghi file từng phần và cập nhật tiến độ
//							for (int i = 0; i < totalSize; i += bufferSize) {
//								int remainingBytes = Math.min(bufferSize, totalSize - i);
//								byte[] buffer = new byte[remainingBytes];
//								System.arraycopy(fileData, i, buffer, 0, remainingBytes);
//
//								fos.write(buffer);
//								bytesWritten += remainingBytes;
//
//								// Tính toán tiến độ
//								double progress = (double) bytesWritten / totalSize;
//
//								// Cập nhật tiến độ lên ProgressBar
//								Platform.runLater(() -> progressBar.setProgress(progress));
//
//								// Nếu đã hoàn thành, thoát khỏi vòng lặp
//								if (bytesWritten >= totalSize) {
//									break;
//								}
//
//								// Giả lập độ trễ để người dùng có thể thấy tiến độ (có thể bỏ qua trong thực
//								// tế)
//								Thread.sleep(10);
//							}
//
//							// Sau khi lưu xong, đóng Alert
//							Platform.runLater(alert::close);
//
//						} catch (IOException | InterruptedException e) {
//							e.printStackTrace();
//						}
//					}).start();
//
//				} else {
//					System.out.println("No file selected.");
//				}
//			});
//
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//	}
//
//	@Override
//	public void onClose(int code, String reason, boolean remote) {
//		System.out.println("WebSocket is not open.");
//		Platform.runLater(() -> {
//			this.reConnectWebSocket();
//		});
//	}
//
//	@Override
//	public void onError(Exception ex) {
//		ex.printStackTrace();
//	}
//
//	public void reConnectWebSocket() {
//		new Thread(() -> {
//			try {
//				Thread.sleep(5000); // Đợi 5 giây trước khi thử kết nối lại
//				URI serverUri = new URI("ws://localhost:8080");
//				MessageController.webSocketClient = new SendMessageAction(serverUri, messageController);
//				MessageController.webSocketClient.connect();
//			} catch (Exception e) {
//				e.printStackTrace();
//			}
//		}).start();
//	}
//}
