package com.hd.network;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import java.util.HashMap;
import java.util.Map;

import com.hd.dao.AdminDao;
import com.hd.dao.EmlpoyeeDao;
import com.hd.dao.GenerallyDao;

import message.MsgCallBack;

public class NetWork {

	private MsgCallBack msgCallBack;

	Map<String, Socket> socketMap = new HashMap<String, Socket>();
	GenerallyDao generallyDao = new GenerallyDao();
	EmlpoyeeDao emlpoyeeDao = new EmlpoyeeDao();
	AdminDao adminDao = new AdminDao();

	public NetWork(MsgCallBack msgCallBack) {
		this.msgCallBack = msgCallBack;
	}

	public void statrServer(int port) {
		Runnable task = new Runnable() {
			public void run() {
				ServerSocket server = null;
				Socket socket = null;
				String clientIp;
				int clientPort;
				try {
					server = new ServerSocket(port);
					msgCallBack.onCreateServer(true);
					while (true) {
						socket = server.accept();
						clientIp = socket.getInetAddress().getHostAddress();
						clientPort = socket.getPort();
						msgCallBack.onAccept(clientIp, clientPort);
						sproccessSocket(socket, clientIp, clientPort);
					}

				} catch (IOException e) {
					msgCallBack.onCreateServer(false);
				} finally {

				}
			}
		};
		new Thread(task).start();
	}

	public void connectServer(String serverIp, int serverPort) {
		Runnable task = new Runnable() {
			public void run() {
				Socket socket = null;
				try {
					socket = new Socket(serverIp, serverPort);
					String SocketKey = cproccessSocket(socket, serverIp, serverPort);
					msgCallBack.onConnecteServer(true, SocketKey);

				} catch (IOException e) {
					msgCallBack.onConnecteServer(false, null);
				}
			}
		};
		new Thread(task).start();
	}

	public String sproccessSocket(Socket socket, String ip, int port) {
		String socketKey = ip + ":" + port;
		socketMap.put(socketKey, socket);
		Runnable task = new Runnable() {

			@Override
			public void run() {
				read(socketKey);
			}

		};
		new Thread(task).start();
		return socketKey;
	}

	public String cproccessSocket(Socket socket, String ip, int port) {
		String socketKey = ip + ":" + port;
		socketMap.put(socketKey, socket);
		return socketKey;
	}

	public void read(String socketKey) {
		Socket socket = socketMap.get(socketKey);
		OutputStream os = null;
		InputStream is = null;
		int count = 0;
		byte[] buff = new byte[1024];
		String content = null;
		try {
			is = socket.getInputStream();
			os = socket.getOutputStream();
			while (true) {
				count = is.read(buff);
				if (count > 0) {
					content = new String(buff, 0, count, "UTF-8");
					switch (content) {
					case "登录":
						print(socketKey+"执行登录操作");
						os.write("登录".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String accountInfo = new String(buff, 0, count, "UTF-8");
							generallyDao.clientLogin(os, accountInfo);
						} else {
							os.write("登录失败...".getBytes());
						}
						break;
					case "上班卡":
						print(socketKey+"执行上班打卡操作");
						os.write("上班卡".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String e_account = new String(buff, 0, count, "UTF-8");
							emlpoyeeDao.clientWorkUp(os, e_account);
						} else {
							os.write("打卡失败".getBytes());
						}
						break;
					case "下班卡":
						print(socketKey+"执行下班打卡操作");
						os.write("下班卡".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String e_account = new String(buff, 0, count, "UTF-8");
							emlpoyeeDao.clientWorkDown(os, e_account);
						} else {
							os.write("打卡失败".getBytes());
						}
						break;
					case "查看我的打卡记录":
						print(socketKey+"执行查看个人信息操作");
						os.write("查看我的打卡记录".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String acceptInfo = new String(buff, 0, count, "UTF-8");
							emlpoyeeDao.viewMyInfo(os, acceptInfo);
						} else {
							os.write("查询失败".getBytes());
						}
						break;
					case "添加员工信息":
						print(socketKey+"执行添加员工操作");
						os.write("添加员工信息".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String e_info = new String(buff, 0, count, "UTF-8");
							adminDao.addEmployee(os, e_info);
						} else {
							os.write("添加失败".getBytes());
						}
						break;
					case "查看员工考勤统计":
						print(socketKey+"执行查看员工考勤统计操作");
						os.write("查看员工考勤统计".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String acceptInfo = new String(buff, 0, count, "UTF-8");
							adminDao.viewAllInfo(os, acceptInfo);
						} else {
							os.write("查询失败".getBytes());
						}
						break;
					case "修改员工信息":
						print(socketKey+"执行修改员工信息操作");
						os.write("修改员工信息".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String e_info = new String(buff, 0, count, "UTF-8");
							adminDao.updateEmployee(os, e_info);
						} else {
							os.write("修改失败".getBytes());
						}
						break;
					case "删除员工信息":
						print(socketKey+"执行删除员工信息操作");
						os.write("删除员工信息".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String employeeId = new String(buff, 0, count, "UTF-8");
							adminDao.deleteEmployee(os, employeeId);
						} else {
							os.write("删除失败".getBytes());
						}
						break;
					case "批量导入员工":
						print(socketKey+"执行批量导入员工操作");
						os.write("批量导入员工".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String employeesInfo = new String(buff, 0, count, "UTF-8");
							adminDao.batchImportEmployees(os, employeesInfo);
						} else {
							os.write("批量导入失败".getBytes());
						}
						break;
					case "导出考勤报表":
						print(socketKey+"执行导出考勤报表操作");
						os.write("导出考勤报表".getBytes());
						count = is.read(buff);
						if (count > 0) {
							String exportInfo = new String(buff, 0, count, "UTF-8");
							adminDao.exportAttendanceReport(os, exportInfo);
						} else {
							os.write("导出失败".getBytes());
						}
						break;
					}
				}
			}
		} catch (IOException e) {
			print(socketKey + "断开连接，错误信息：" + e.getMessage());
		}

	}

	public void print(String str) {
		System.out.println("[YTG服务器端]"+str);
		
	}

	public void send(String str, String socketKey) {
		Socket socket = socketMap.get(socketKey);
		OutputStream os = null;
		try {
			os = socket.getOutputStream();
			os.write(str.getBytes("UTF-8"));
		} catch (IOException e) {
			e.printStackTrace();
		}

	}

	public String clientRead(String socketKey) {
		Socket socket = socketMap.get(socketKey);
		InputStream is = null;
		int count;
		byte[] buff = new byte[1024];
		try {
			is = socket.getInputStream();
			count = is.read(buff);
			if (count > 0) {
				String response = new String(buff, 0, count);
				return response;
			} else {
				return "服务器没有响应";
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}
}
