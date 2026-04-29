package com.service.request;

import java.rmi.Naming;

import com.common.Constants;
import com.interfaces.AuthService;
import com.interfaces.Callback;
import com.service.receive.LoginCallback;

public class LoginRequest {

	public void requestLogin(String username, String password) {
		try {
			AuthService loginService = (AuthService) Naming.lookup(Constants.BASE_RMI_URL);
			Callback loginCallback = new LoginCallback();
			loginService.login(username, password, loginCallback);
			

		} catch (Exception e) {
			e.printStackTrace();
		}

	}
}
