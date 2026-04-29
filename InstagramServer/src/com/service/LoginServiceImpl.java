package com.service;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import javax.security.auth.callback.Callback;

import org.json.simple.JSONObject;
import org.mindrot.jbcrypt.BCrypt;

import com.repository.*;
import com.data.security.AccountSecurity;
import com.data.security.RSAKeyManager;
import com.interfaces.AuthService;
import com.model.User;

public class LoginServiceImpl extends UnicastRemoteObject implements AuthService {
	private AccountSecurity accountSecurity = new AccountSecurity();
	private final PrivateKey privateKey;

	public LoginServiceImpl() throws RemoteException {
		super();
		try {
			this.privateKey = RSAKeyManager.getInstance().getPrivateKey();
		} catch (Exception e) {
			throw new RemoteException("❌ Không thể khởi tạo LoginServiceImpl do lỗi key RSA", e);
		}
	}

	@Override
	public void login(String username, String password, com.interfaces.Callback callback) throws RemoteException {
		try {
			JSONObject notifyJSON = new JSONObject();


			String notify = "NOT FIND ACCOUNT";
			List<User> users = new Lists().getUsers();
			System.out.println("email login: " + username);

			for (User user : users) {
//				String encryptedInput = accountSecurity.encryptEmail(username, accountSecurity.getFixedKey());
//				System.out.println("Email trong DB "	 + encryptedInput);

				String decryptedEmail = accountSecurity.decryptEmail(user.getEmail(), privateKey);
				if (username.equals(decryptedEmail)) { // nếu user cos email == email điền trong form
					if (BCrypt.checkpw(password, user.getPassword()) == true) {
						notify = "APPROPRIATE ACCOUNT";
						int user_id = user.getUserID();
						notifyJSON.put("notify", notify);
						notifyJSON.put("user_id", user_id);
						notifyJSON.put("online_user", user.getUsername());
						callback.notifyLoginState(notifyJSON.toJSONString());
					} else {
						notify = "INCORRECT PASSWORD";
						notifyJSON.put("notify", notify);
						callback.notifyLoginState(notifyJSON.toJSONString());
					}
					break;
				}
			}

			if (notify.equals("NOT FIND ACCOUNT")) {
				notify = "INCORRECT USERNAME";
				notifyJSON.put("notify", notify);
				callback.notifyLoginState(notifyJSON.toJSONString());

			}

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
