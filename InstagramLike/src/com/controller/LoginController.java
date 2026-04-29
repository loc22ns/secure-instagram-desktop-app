package com.controller;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

import org.json.simple.JSONObject;

import com.common.Session;
import com.service.request.LoginRequest;

//import Network.LoginAction;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class LoginController {
	private Redirect redirect = new Redirect();

	public String username, password;

	@FXML
	private Text forget_password;

	@FXML
	private Button login_btn;

	@FXML
	private Pane login_fields;

	@FXML
	private Text login_with_facebook_btn;

	@FXML
	private PasswordField password_field;

	@FXML
	private Button signup_btn;

	@FXML
	private TextField username_field;

	@FXML
	public void initialize() {
		
		// Set the action event
		login_btn.setOnAction(arg0 -> {
			submitLogin(arg0);
		});
		
		activateTextfieldEvent(username_field);
		activateTextfieldEvent(password_field);


		signup_btn.setOnMouseClicked(e -> {
			try {

				// show giao dien cua signup-view.fxml:
				redirect.redirectPage("/com/view/Signup-view.fxml", signup_btn);
			} catch (IOException e1) {
				e1.printStackTrace();
			}

		});
	}

	public void submitLogin(ActionEvent event) {
		try {
			String username = username_field.getText();
			String password = password_field.getText();

			if (!username.equals("") & !password.equals("")) {
				// Lưu vào Session
				Session.setUsername(username);
				Session.setPassword(password);

				LoginRequest loginRequest = new LoginRequest();
				loginRequest.requestLogin(username, password);

				String loginState = Session.getLoginState();
				System.out.println("notify: " + loginState);
				if (loginState != null) {
					if (loginState.equals("APPROPRIATE ACCOUNT")) {
						redirect.redirectPage("/com/view/Newfeeds-view.fxml", login_btn);
					} else if (loginState.equals("INCORRECT PASSWORD")) {
						showOptionPane("Thông báo", "Đăng nhập không thành công", "Sai mật khẩu !");
					} else if (loginState.equals("INCORRECT USERNAME")) {
						showOptionPane("Thông báo", "Đăng nhập không thành công", "Tên đăng nhập sai !");
					}
				} else {
					System.err.println("notify is null !");
				}
			} else {
				showOptionPane("Thông báo", "Chú ý !", "Vui lòng nhập thông tin đầy đủ !");
			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public void showOptionPane(String title, String headerText, String contentText) {
		Alert alert = new Alert(AlertType.INFORMATION);
		alert.setTitle(title);
		alert.setHeaderText(headerText);
		alert.setContentText(contentText);

		// Hiển thị Alert
		alert.showAndWait();
	}
	
	public void activateTextfieldEvent(TextField TextField) {
		TextField.setOnKeyPressed(event -> {
			if (event.getCode() == KeyCode.ENTER) {
				login_btn.fire();
			}
		});
	}

}
