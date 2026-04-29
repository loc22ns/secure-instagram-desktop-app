package com.common;

public class Session {
	private static String username;
	private static String password;
	private static String loginState;
	private static Long userID;

	public static Long getUserID() {
		return userID;
	}

	public static void setUserID(Long userID) {
		Session.userID = userID;
	}

	public static String getUsername() {
		return username;
	}

	public static void setUsername(String username) {
		Session.username = username;
	}

	public static String getPassword() {
		return password;
	}

	public static void setPassword(String password) {
		Session.password = password;
	}

	public static String getLoginState() {
		return loginState;
	}

	public static void setLoginState(String loginState) {
		Session.loginState = loginState;
	}

	public static void clear() {
		username = null;
		password = null;
	}
}
