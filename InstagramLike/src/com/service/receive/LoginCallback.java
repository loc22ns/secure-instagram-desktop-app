package com.service.receive;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import com.common.Session;
import com.interfaces.Callback;

public class LoginCallback extends UnicastRemoteObject implements Callback {

	public LoginCallback() throws RemoteException {
		super();
	}

	@Override
	public void notifyLoginState(String notifyJSONString) throws RemoteException {
		System.out.println("notify login: " + notifyJSONString); // retrun là chuỗi json
		JSONParser parser = new JSONParser();
		try {
			JSONObject jsonObject = (JSONObject) parser.parse(notifyJSONString);
			String notify = (String) jsonObject.get("notify");
			if (notify.equals("APPROPRIATE ACCOUNT")) {
				Session.setLoginState(notify);
				Session.setUserID((Long) jsonObject.get("user_id"));
				Session.setUsername((String) jsonObject.get("online_user"));
			} else {
				Session.setLoginState(notify);
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
	}

}
