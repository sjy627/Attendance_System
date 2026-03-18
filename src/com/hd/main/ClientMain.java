package com.hd.main;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

import com.hd.bean.Admin;
import com.hd.bean.Employee;
import com.hd.network.NetWork;
import com.hd.service.AdminService;
import com.hd.service.GeneralService;
import com.hd.service.UserService;

import message.Base;

public class ClientMain extends Base {
	private NetWork netWork;
	private Boolean status = false;
	private String serverIp = "127.0.0.1";
	private int serverPort = 6666;
	private String socketKey = serverIp + ":" + serverPort;

	public static void main(String[] args) {
		ClientMain clientMain = new ClientMain();
		clientMain.start();
	}

	public void start() {
		netWork = new NetWork(this);
		netWork.connectServer(serverIp, serverPort);
	}

	public void print(String str) {
		System.out.println("[YTG]" + str);
	}

	@Override
	public void onConnecteServer(boolean ret, String myScoketId) {
		String info = ret ? "连接成功" : "连接失败";
		if (info.equals("连接成功")) {
			print("服务器" + info);
			this.socketKey = myScoketId;
			this.status = true;
			program(status);
		} else {
			print("连接服务器失败，无法进入系统！");
		}
	}

	public void program(boolean status) {
		String _number;
		int number;
		Employee employee = null;
		Admin admin = null;
		GeneralService generalDao = new GeneralService(netWork);
		UserService userDao = new UserService(netWork, this);
		AdminService adminDao = new AdminService(netWork, this);
		boolean isRun = false;
		if (status == true) {
			isRun = true;
			while (isRun) {
				Scanner sc = new Scanner(System.in);
				String account;
				String pwd;
				System.out.println("[欢迎使用YTG考勤打卡系统]");
				System.out.println("---------------------------------------------------- ");
				print("请选择您的身份进行登录:1.普通员工 2.管理员(请输入数字进行选择)3.退出");
				_number = sc.nextLine();
				number = Integer.valueOf(_number);
				if(number==3) {
					break;
				}
				print("请输入您的账号:");
				account = sc.nextLine();
				print("请输入您的密码:");
				pwd = sc.nextLine();

				if (number == 1) {
					employee = (Employee) generalDao.login(Employee.class, account, pwd, 1, socketKey);
					if (employee != null) {
						print("登录成功！");
						boolean isEmpLogin = true;
						System.out.println("----------------------------------------------------");
						while (isEmpLogin) {
							Date date = new Date();
							SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
							String nowDate = dateFormat.format(date);
							print("今天是" + nowDate);
							print("请选择功能选项:");
							print("1.上班卡");
							print("2.下班卡");
							print("3.查看我的打卡记录");
							print("4.退出");
							_number = sc.nextLine();
							number = Integer.valueOf(_number);
							switch (number) {
							case 1:
								userDao.workUp(employee, socketKey);
								print("请按回车键返回主菜单！");
								sc.nextLine();
								break;
							case 2:
								userDao.workDown(employee, socketKey);
								print("请按回车键返回主菜单！");
								sc.nextLine();
								break;
							case 3:
								print("请输入要查询的月份(日期格式2019-01)：");
								String selectDate = sc.nextLine();
								userDao.viewMyInfo(selectDate,employee, socketKey);
								print("请按回车键返回主菜单！");
								sc.nextLine();
								break;
							case 4:
								isRun = false;
								isEmpLogin = false;
								break;
							default:
								print("输入非法，请重新输入！");
								break;
							}
						}
					} else {
						print("账号或密码错误，登录失败！");
					}
				} else {
					admin = (Admin) generalDao.login(Admin.class, account, pwd, 2, socketKey);
					if (admin != null) {
						print("登录成功！");
						boolean isAmLogin = true;
						System.out.println("---------------------------------------");
						while (isAmLogin) {
							Date _nowdate = new Date();
							SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
							String nowDate = dateFormat.format(_nowdate);
							print("今天是" + nowDate);
							print("请选择功能选项:");
							print("1.添加员工信息");
							print("2.查看所有员工考勤统计");
							print("3.修改员工信息");
							print("4.删除员工信息");
							print("5.批量导入员工");
							print("6.导出考勤报表");
							print("7.退出");
							_number = sc.nextLine();
							number = Integer.valueOf(_number);
							switch (number) {
							case 1:
								print("请输入员工姓名:");
								String name = sc.nextLine();
								print("请输入员工编号:");
								String employeeId = sc.nextLine();
								print("请输入员工登录账号:");
								String employeeAccount = sc.nextLine();
								print("请输入员工登录密码:");
								String employeePwd = sc.nextLine();
								print("请输入员工当前职位:");
								String position = sc.nextLine();
								print("请输入员工薪资:");
								String salary = sc.nextLine();
								print("请输入员工入职时间[格式2019-01-01]:");
								String workDate = sc.nextLine();
								print("请输入员工身份[普通员工\\管理员]:");
								String capacity = sc.nextLine();

								Employee newEmployee = new Employee(employeeId, name, employeeAccount, employeePwd,
										salary, workDate, capacity, position);
								adminDao.addEmployee(newEmployee, socketKey);
								break;
							case 2:
								print("请输入查询员工姓名:");
								String e_name = sc.nextLine();
								print("请输入查询月份(格式2019-01):");
								String month = sc.nextLine();
								adminDao.viewAllInfo(e_name,month,socketKey);
								break;
							case 3:
								print("请输入要修改的员工编号:");
								String updateId = sc.nextLine();
								print("请输入新的员工姓名(直接回车保持不变):");
								String newName = sc.nextLine();
								print("请输入新的登录账号(直接回车保持不变):");
								String newAccount = sc.nextLine();
								print("请输入新的登录密码(直接回车保持不变):");
								String newPwd = sc.nextLine();
								print("请输入新的职位(直接回车保持不变):");
								String newPosition = sc.nextLine();
								print("请输入新的薪资(直接回车保持不变):");
								String newSalary = sc.nextLine();
								print("请输入新的身份[普通员工\\管理员](直接回车保持不变):");
								String newCapacity = sc.nextLine();
								
								Employee updateEmployee = new Employee(updateId, newName, newAccount, newPwd,
										newSalary, null, newCapacity, newPosition);
								adminDao.updateEmployee(updateEmployee, socketKey);
								print("请按回车键返回主菜单！");
								sc.nextLine();
								break;
							case 4:
								print("请输入要删除的员工编号:");
								String deleteId = sc.nextLine();
								adminDao.deleteEmployee(deleteId, socketKey);
								print("请按回车键返回主菜单！");
								sc.nextLine();
								break;
							case 5:
								print("请输入批量导入的员工信息(格式：员工编号,姓名,账号,密码,薪资,入职时间,身份,职位;每行一个员工，用分号分隔):");
								String employeesInfo = sc.nextLine();
								adminDao.batchImportEmployees(employeesInfo, socketKey);
								print("请按回车键返回主菜单！");
								sc.nextLine();
								break;
							case 6:
								print("请输入要导出的员工姓名(直接回车导出所有):");
								String exportName = sc.nextLine();
								print("请输入要导出的月份(格式2019-01):");
								String exportMonth = sc.nextLine();
								adminDao.exportAttendanceReport(exportName, exportMonth, socketKey);
								print("请按回车键返回主菜单！");
								sc.nextLine();
								break;
							case 7:
								isRun = false;
								isAmLogin = false;
								break;
							default:
								System.out.println("输入非法，请重新输入！");
								break;
							}
						}
					} else {
						print("账号或密码错误，登录失败！");
					}
				}
			}
		}
	}

	@Override
	public void workUpSuccess(boolean ret, String info) {
		if (ret == true) {
			print(info);
		}
	}

	@Override
	public void workUpOnFailed(String str) {
		if (str.equals("休息日")) {
			print("今天是" + str);
		} else if (str.contains("已经打过卡")) {
			print(str);
		} else if (str.equals("迟到")) {
			print("打卡状态：" + str + ",请下次早点到！");
		} else if (str.equals("打卡失败")) {
			print("操作执行错误，" + str);
		} else if (str.contains("下班卡")) {
			print(str);
		}
	}

	@Override
	public void workDownSuccess(boolean ret, String info) {
		if (ret == true) {
			print(info);
		}
	}

	@Override
	public void workDownOnFailed(String str) {
		print(str);
	}

	@Override
	public void addEmployeeSuccess(String str) {
		print(str);
	}

	@Override
	public void addEmployeeFalied(String str) {
		print(str);
	}

	@Override
	public void updateEmployeeSuccess(String str) {
		print(str);
	}

	@Override
	public void updateEmployeeFailed(String str) {
		print(str);
	}

	@Override
	public void deleteEmployeeSuccess(String str) {
		print(str);
	}

	@Override
	public void deleteEmployeeFailed(String str) {
		print(str);
	}

	@Override
	public void batchImportResult(String str) {
		print(str);
	}

	@Override
	public void exportReportResult(String str) {
		print(str);
	}

}
