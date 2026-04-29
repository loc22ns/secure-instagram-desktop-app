package com.server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.security.KeyPair;

import com.sun.net.httpserver.HttpServer;

import com.sun.net.httpserver.HttpHandler;
import com.data.security.AccountSecurity;
import com.interfaces.AuthService;
import com.interfaces.ProfileService;
import com.interfaces.RegistrationService;
import com.interfaces.UserQueryService;
import com.service.SignalDispatcher;
import com.service.FollowHandler;
import com.service.LoginServiceImpl;
import com.service.PostHandler;
import com.service.ProfileServiceImpl;
import com.service.SuggestFollowHandler;
import com.service.UserSearchServiceImpl;
import com.service.UserServiceImpl;
import com.service.WebSocketServerHandler;
import com.sun.net.httpserver.HttpExchange;

public class InsServer {
	static DatagramSocket serverSocket;

	public static void main(String[] args) {

		// Chạy WebSocket server trong một thread riêng
		WebSocketServerHandler webSocketServer = new WebSocketServerHandler(new InetSocketAddress(8082));
		new Thread(() -> {
			webSocketServer.start();
			System.out.println("WebSocket server started on ws://localhost:8082");
		}).start();

		// Khởi động RMI Server
		try {
			System.out.println("Attempting to start RMI registry on port 1099...");
			// Khởi tạo Registry trên cổng 1099
			LocateRegistry.createRegistry(1099);
			System.out.println("RMI registry started on port 1099");
			
//			KeyPair rsaKeyPair = AccountSecurity.generateKeyPair(); // hoặc load từ file
			AuthService loginService = (AuthService) new LoginServiceImpl();
			Naming.rebind("rmi://localhost/LoginService", loginService);

			// Đăng ký UserServiceImpl
			RegistrationService userService = (RegistrationService) new UserServiceImpl(); // Triển khai dịch vụ
			Naming.rebind("rmi://localhost/RegistrationService", userService); // Đăng ký với tên "UserService"
			
			UserQueryService service = (UserQueryService) new UserSearchServiceImpl();
            Naming.rebind("rmi://localhost/UserSearchService", service);
            
            ProfileService profileService = (ProfileService) new ProfileServiceImpl();
            Naming.rebind("rmi://localhost/ProfileService", profileService);
            
            
			System.out.println("RMI service 'UserService' is ready.");
		} catch (Exception e) {
			e.printStackTrace();
			System.out.println("Failed to start RMI service.");
		}

		// HTTP Server
		try {
			HttpServer httpServer = HttpServer.create(new InetSocketAddress(8081), 0);

			httpServer.createContext("/api/posts", new PostHandler());
			httpServer.createContext("/api/suggest-follows", new SuggestFollowHandler());
			httpServer.createContext("/api/follow", new FollowHandler());


			httpServer.setExecutor(null); // Sử dụng executor mặc định
			httpServer.start();
			System.out.println("HTTP server started on http://localhost:8081");
		} catch (IOException e) {
			e.printStackTrace();
		}

		// Khởi động UDP Server
		try {
			serverSocket = new DatagramSocket(7704);
			System.out.println("đã mở port 7704");
			new SignalDispatcher().listenFromClient(serverSocket);

		} catch (SocketException e) {
			e.printStackTrace();
		}

	}

}
