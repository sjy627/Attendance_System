package com.hd.dao;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.hd.database.JdbcUtils;

public class AdminDao {
	//客户端执行添加员工
	public void addEmployee(OutputStream os, String e_info) {
		Runnable task = new Runnable() {
			@Override
			public void run() {
				// 获取数据库建立连接
				Connection conn = JdbcUtils.getConnection();
				// 创建预编译执行
				PreparedStatement pstmt = null;
				// 创建结果集
				ResultSet rs = null;
				// 将字段值存入Map集合中
				HashMap<String, String> map = spiltEmplyeeInfo(e_info);
				System.out.println(map.get(" employeeAccount"));

				// 先查询id是不是重复，登录账号是否重复
				String idSelectSql = "select * from employee where employeeId=?";
				try {
					pstmt = conn.prepareStatement(idSelectSql);
					pstmt.setString(1, map.get("employeeId"));
					rs = pstmt.executeQuery();
					// 有查询结果
					if (rs.next()) {
						String info = "该员工id已经被使用，请更换员工id!";
						os.write(info.getBytes());
					} else { // 没有查询结果，代表该id没有使用
						// 再次判断员工账号是否使用
						String accounSelecttSql = "select * from employee where employeeAccount=?";
						pstmt = conn.prepareStatement(accounSelecttSql);
						pstmt.setString(1, map.get(" employeeAccount"));
						rs = pstmt.executeQuery();
						if (rs.next()) {
							String info = "该员工账号已经被使用，请更换员工账号!";
							os.write(info.getBytes());
						} else {
							// 如果是普通员工
							if (map.get(" capacity").equals("普通员工")) {
								String insertSql = "insert into employee values(?,?,?,?,?,?,?,?)";
								pstmt = conn.prepareStatement(insertSql);
								pstmt.setString(1, map.get("employeeId"));
								pstmt.setString(2, map.get(" employeeName"));
								pstmt.setString(3, map.get(" employeeAccount"));
								pstmt.setString(4, map.get(" employeePwd"));
								pstmt.setString(5, map.get(" position"));
								pstmt.setString(6, map.get(" salary"));
								pstmt.setString(7, map.get(" workDate"));
								pstmt.setString(8, map.get(" capacity"));
								int ret = pstmt.executeUpdate();
								if (ret > 0) {
									String addInfo = "添加员工成功！";
									os.write(addInfo.getBytes());
								} else {
									os.write("添加失败".getBytes());
								}
							} else {// 添加管理员，需要在员工表和管理员表都添加相关信息
								String employeeSql = "insert into employee values(?,?,?,?,?,?,?,?)";
								pstmt = conn.prepareStatement(employeeSql);
								pstmt.setString(1, map.get("employeeId"));
								pstmt.setString(2, map.get(" employeeName"));
								pstmt.setString(3, map.get(" employeeAccount"));
								pstmt.setString(4, map.get(" employeePwd"));
								pstmt.setString(5, map.get(" position"));
								pstmt.setString(6, map.get(" salary"));
								pstmt.setString(7, map.get(" workDate"));
								pstmt.setString(8, map.get(" capacity"));
								int ret1 = pstmt.executeUpdate();
								if (ret1 > 0) {
									System.out.println("添加员工表成功");
									String adminSql = "insert into admin values(?,?,?)";
									pstmt = conn.prepareStatement(adminSql);
									pstmt.setString(1, map.get("employeeId"));
									pstmt.setString(2, map.get(" employeeName"));
									pstmt.setString(3, map.get(" employeePwd"));
									int ret2 = pstmt.executeUpdate();
									if (ret2 > 0) {
										String addInfo = "添加管理员成功！";
										os.write(addInfo.getBytes());
									} else {
										os.write("添加管理员失败！".getBytes());
									}
								} else {
									os.write("添加员工失败".getBytes());
								}
							}

						}
					}

				} catch (SQLException e) {
					String errorInfo = "数据格式写入错误，错误信息：" + e.getMessage();
					try {
						os.write(errorInfo.getBytes());
					} catch (IOException e1) {
						e1.printStackTrace();
					}
				} catch (IOException e) {
					e.printStackTrace();
				} finally {
					JdbcUtils.closeResultSet(rs);
					JdbcUtils.closeConnection(conn);
				}

			}
		};
		new Thread(task).start();

	}
	
	//客户端执行查看某员工考勤统计
	public void viewAllInfo(OutputStream os,String acceptInfo) {
		Runnable task = new  Runnable() {
			public void run() {
				//获取数据库建立连接
				Connection conn = JdbcUtils.getConnection();
				//创建预编译执行
				PreparedStatement pstmt = null;
				//创建结果集
				ResultSet rs = null;
				//先将得到的查询信息进行处理格式为账号,查询月份，
				String e_id = null;
				//打卡天数
				String clockDay = null;
				//迟到次数
				String lateCount = null;
				//早退次数
				String earlyOutCount = null;
				//缺勤次数
				String notWorkCount = null;
				String[] arr = acceptInfo.split(",");
				String e_name = arr[0];
				String selecCond = arr[1];
				Date date = new Date();
				// 日期格式
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
				//获取当前日期
				String dateNow = dateFormat.format(date);
				String _dateNow = dateNow.substring(0, 7);
				//此处判断查询的月份是否为当前月，如果是查询数据库的记录，否则查询上一个月的
				/*
				 * 此处分三种情况：1、查询月为当前月 则查当前月开始到今天为止
				 * 		     2、查询月大于当前月，返回错误信息
				 * 		     3、查询月小于当前月，查询所有信息
				 */
				
				//为当前月
				if(selecCond.equals(_dateNow)) {
					//先查一下员工的ID
					String idSql = "select employeeId from employee where employeeName=?";
					try {
						pstmt = conn.prepareStatement(idSql);
						pstmt.setString(1, e_name);
						rs = pstmt.executeQuery();
						if(rs.next()) {
							e_id = rs.getString("employeeId");
							//根据id开始进行查询
							//{1}先查询迟到次数
							String lateSql = "select count(workUpStatus) late "
									+ "from (select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus "
									+ "from (select  * from worksheet   where dayDate like ? and  "
									+ "dayDate between '' and ?) wk  "
									+ "left join (select * from clock where employeeId=?) ck  on wk.dayDate = ck.dayDate) dk  "
									+ "where workUpStatus in ('迟到') and workDownStatus in('正常','早退')";
							pstmt = conn.prepareStatement(lateSql);
							pstmt.setString(1, _dateNow+"%");
							pstmt.setString(2, dateNow);
							pstmt.setString(3, e_id);
							rs = pstmt.executeQuery();
							if(rs.next()) {
								//获取迟到次数
								lateCount = rs.getString("late");
							}else {
								os.write("查询失败，获取用户信息时出错".getBytes());
							}
							//{2}查询早退次数
							String earlySql = "select count(workDownStatus) early from "
									+ "(select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus from "
									+ "(select  * from worksheet   where dayDate like ? and dayDate "
									+ "between '' and ?) wk  "
									+ "left join (select * from clock where employeeId=?) ck  on wk.dayDate = ck.dayDate) dk  "
									+ "where workDownStatus in ('早退') and workUpStatus in('正常','迟到')";
							pstmt = conn.prepareStatement(earlySql);
							pstmt.setString(1, _dateNow+"%");
							pstmt.setString(2, dateNow);
							pstmt.setString(3, e_id);
							rs = pstmt.executeQuery();
							if(rs.next()) {
								//获取早退次数
								earlyOutCount = rs.getString("early");
							}else {
								os.write("查询失败，获取用户信息时出错".getBytes());
							}
							//{3}查询缺勤次数
							String notWorlSql = "select count(ek.dayDate) ow "
									+ "from (select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus "
									+ "from (select  * from worksheet   where dayDate like ? "
									+ "and dayDate between '' and ?) wk  "
									+ "left join (select * from clock where employeeId=?) ck  "
									+ "on wk.dayDate = ck.dayDate order by wk.dayDate) ek where ek.employeeId is null "
									+ "or (ek.workUpStatus is null or ek.workUpStatus='缺勤') "
									+ "or (ek.workDownStatus is null or ek.workDownStatus='缺勤') "
									+ "or (ek.workUpStatus is null and ek.workDownStatus='早退') "
									+ "or (ek.workUpStatus ='缺勤' and ek.workDownStatus is null)";
													
							pstmt = conn.prepareStatement(notWorlSql);
							pstmt.setString(1, _dateNow+"%");
							pstmt.setString(2, dateNow);
							pstmt.setString(3, e_id);
							rs = pstmt.executeQuery();
							if(rs.next()) {
								//获取缺勤次数
								notWorkCount = rs.getString("ow");
							}else {
								os.write("查询失败，获取用户信息时出错".getBytes());
							}
							//{4}查询打卡天数
							String clockDaySql = "select count(ek.dayDate) ow from "
									+ "(select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus "
									+ "from (select  * from worksheet   "
									+ "where dayDate like ? and dayDate between '' and ?) wk  "
									+ "left join (select * from clock where employeeId=?) ck  "
									+ "on wk.dayDate = ck.dayDate order by wk.dayDate) ek "
									+ "where  ek.employeeId is not null;";
													
							pstmt = conn.prepareStatement(clockDaySql);
							pstmt.setString(1, _dateNow+"%");
							pstmt.setString(2, dateNow);
							pstmt.setString(3, e_id);
							rs = pstmt.executeQuery();
							if(rs.next()) {
								//获取打卡天数
								clockDay = rs.getString("ow");
							}else {
								os.write("查询失败，获取用户信息时出错".getBytes());
							}
							String allMyInfo = "查询成功！"
									+ "["+e_name+"]打卡:"+clockDay+"天 {迟到:"+lateCount+" "
													+ "早退:"+earlyOutCount+" "
													+ "缺勤:"+notWorkCount+"}";
							//查询所有的信息
							String allSql = "select id,wk.dayDate,employeeId,workUp,"
									+ "workUpStatus,workDown,workDownStatus from (select  * from worksheet   "
									+ "where dayDate like ? and dayDate between '' and ?) wk  "
									+ "left join (select * from clock where employeeId=?) ck  "
									+ "on wk.dayDate = ck.dayDate order by wk.dayDate";
							pstmt = conn.prepareStatement(allSql);
							pstmt.setString(1, _dateNow+"%");
							pstmt.setString(2, dateNow);
							pstmt.setString(3, e_id);
							rs = pstmt.executeQuery();
							StringBuffer allInfo = new StringBuffer();
							int id = 1;
							while(rs.next()) {
								String dayDate = rs.getString("wk.dayDate");
								String employeeId = rs.getString("employeeId");
								String workUp = rs.getString("workUp");
								String workUpStatus = rs.getString("workUpStatus");
								String workDown = rs.getString("workDown");
								String workDownStatus = rs.getString("workDownStatus");
								String line = ","+id+"\t"+dayDate+"\t"+employeeId+"\t"+workUp+"\t"+workUpStatus
										+"\t"+workDown+"\t"+workDownStatus;
								id++;
								allInfo.append(line);
							}
							System.out.println(allInfo.length());
							String msg = allMyInfo+allInfo;
							
							os.write(msg.getBytes());
							
						}else {
							os.write("查询失败，该员工不存在！".getBytes());
						}
					} catch (SQLException e) {
						e.printStackTrace();
					} catch (IOException e) {
						e.printStackTrace();
					}
					
					
				}
				//大于当前月
				else if((selecCond.compareTo(_dateNow))>0) {
					try {
						os.write("查询月份大于当前月，查询失败！".getBytes());
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
				//小于当前月
				else {
					//先检查查询的月份是不是工作月份，不是执行查询，是的话返回提示
					String isWorkMonth = "select * from worksheet where dayDate like ?";
					try {
						pstmt = conn.prepareStatement(isWorkMonth);
						pstmt.setString(1, selecCond+"%");
						rs = pstmt.executeQuery();
						if(rs.next()) {
							//先查一下员工的ID
							String idSql = "select employeeId from employee where employeeName=?";
								pstmt = conn.prepareStatement(idSql);
								pstmt.setString(1, e_name);
								rs = pstmt.executeQuery();
								if(rs.next()) {
									e_id = rs.getString("employeeId");
									//根据id开始进行查询
									//{1}先查询迟到次数
									String lateSql = "select count(workUpStatus) late "
											+ "from (select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus "
											+ "from (select  * from worksheet   where dayDate like ?"
											+ ") wk  "
											+ "left join (select * from clock where employeeId=?) ck  on wk.dayDate = ck.dayDate) dk  "
											+ "where workUpStatus in ('迟到') and workDownStatus in('正常','早退')";
									pstmt = conn.prepareStatement(lateSql);
									pstmt.setString(1, selecCond+"%");
									pstmt.setString(2, e_id);
									rs = pstmt.executeQuery();
									if(rs.next()) {
										//获取迟到次数
										lateCount = rs.getString("late");
									}else {
										os.write("查询失败，该员工不存在！".getBytes());
									}
									//{2}查询早退次数
									String earlySql = "select count(workDownStatus) early from "
											+ "(select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus from "
											+ "(select  * from worksheet   where dayDate like ?"
											+ ") wk  "
											+ "left join (select * from clock where employeeId=?) ck  on wk.dayDate = ck.dayDate) dk  "
											+ "where workDownStatus in ('早退') and workUpStatus in('正常','迟到')";
									pstmt = conn.prepareStatement(earlySql);
									pstmt.setString(1, selecCond+"%");
									pstmt.setString(2, e_id);
									rs = pstmt.executeQuery();
									if(rs.next()) {
										//获取早退次数
										earlyOutCount = rs.getString("early");
									}else {
										os.write("查询失败，获取用户信息时出错".getBytes());
									}
									//{3}查询缺勤次数
									String notWorlSql = "select count(ek.dayDate) ow "
											+ "from (select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus "
											+ "from (select  * from worksheet   where dayDate like ? "
											+ ") wk  "
											+ "left join (select * from clock where employeeId=?) ck  "
											+ "on wk.dayDate = ck.dayDate order by wk.dayDate) ek where ek.employeeId is null "
											+ "or (ek.workUpStatus is null or ek.workUpStatus='缺勤') "
											+ "or (ek.workDownStatus is null or ek.workDownStatus='缺勤') "
											+ "or (ek.workUpStatus is null and ek.workDownStatus='早退') "
											+ "or (ek.workUpStatus ='缺勤' and ek.workDownStatus is null)";
															
									pstmt = conn.prepareStatement(notWorlSql);
									pstmt.setString(1, selecCond+"%");
									pstmt.setString(2, e_id);
									rs = pstmt.executeQuery();
									if(rs.next()) {
										//获取缺勤次数
										notWorkCount = rs.getString("ow");
									}else {
										os.write("查询失败，获取用户信息时出错".getBytes());
									}
									//{4}查询打卡天数
									String clockDaySql = "select count(ek.dayDate) ow from "
											+ "(select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus "
											+ "from (select  * from worksheet   "
											+ "where dayDate like ?) wk  "
											+ "left join (select * from clock where employeeId=?) ck  "
											+ "on wk.dayDate = ck.dayDate order by wk.dayDate) ek "
											+ "where  ek.employeeId is not null;";
															
									pstmt = conn.prepareStatement(clockDaySql);
									pstmt.setString(1, selecCond+"%");
									pstmt.setString(2, e_id);
									rs = pstmt.executeQuery();
									if(rs.next()) {
										//获取打卡天数
										clockDay = rs.getString("ow");
									}else {
										os.write("查询失败，获取用户信息时出错".getBytes());
									}
									String allMyInfo = "查询成功！打卡:"+clockDay+"天 {迟到:"+lateCount+" "
															+ "早退:"+earlyOutCount+" "
															+ "缺勤:"+notWorkCount+"}";
									//查询所有的信息
									String allSql = "select id,wk.dayDate,employeeId,workUp,"
											+ "workUpStatus,workDown,workDownStatus from (select  * from worksheet   "
											+ "where dayDate like ? and dayDate) wk  "
											+ "left join (select * from clock where employeeId=?) ck  "
											+ "on wk.dayDate = ck.dayDate order by wk.dayDate";
									pstmt = conn.prepareStatement(allSql);
									pstmt.setString(1, selecCond+"%");
									pstmt.setString(2, e_id);
									rs = pstmt.executeQuery();
									StringBuffer allInfo = new StringBuffer();
									int id = 1;
									while(rs.next()) {
										String dayDate = rs.getString("wk.dayDate");
										String employeeId = rs.getString("employeeId");
										String workUp = rs.getString("workUp");
										String workUpStatus = rs.getString("workUpStatus");
										String workDown = rs.getString("workDown");
										String workDownStatus = rs.getString("workDownStatus");
										String line = ","+id+"\t"+dayDate+"\t"+employeeId+"\t"+workUp+"\t"+workUpStatus
														+"\t"+workDown+"\t"+workDownStatus;
										id++;
										allInfo.append(line);
									}
									System.out.println(allInfo.length());
									String msg = allMyInfo+allInfo;
									
									os.write(msg.getBytes());
									
								}else {
									os.write("查询失败，该员工不存在！".getBytes());
								}
						}else {
							os.write("查询月份不是工作月，查询失败！".getBytes());
						}
					} catch (SQLException e) {
						e.printStackTrace();
					} catch (IOException e) {
						e.printStackTrace();
					}
					
				}
			}
		};
		new Thread(task).start();
	}
	
	public HashMap<String, String> spiltEmplyeeInfo(String e_info) {
		HashMap<String, String> map = new HashMap<String, String>();
		String str = null;
		// System.out.println(e_info);
		// 第1步获取中括号里面包含的内容
		Pattern pattern = Pattern.compile("(\\[[^\\]]*\\])");
		Matcher matcher = pattern.matcher(e_info);
		while (matcher.find()) {
			str = matcher.group().substring(1, matcher.group().length() - 1);
		}
		// System.out.println(str);
		// 第2步然后把中括号里面的内容按逗号分隔
		String[] str2 = str.split(",");
		// 以键值对形式存储
		for (String string : str2) {
			// 第3步然后按"="分隔
			String[] str3 = string.split("=");
			map.put(str3[0], str3[1]);
		}
		// System.out.println(map);
		return map;
	}
	
	//修改员工信息
	public void updateEmployee(OutputStream os, String e_info) {
		Runnable task = new Runnable() {
			@Override
			public void run() {
				Connection conn = JdbcUtils.getConnection();
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				HashMap<String, String> map = spiltEmplyeeInfo(e_info);
				
				try {
					String checkSql = "select * from employee where employeeId=?";
					pstmt = conn.prepareStatement(checkSql);
					pstmt.setString(1, map.get("employeeId"));
					rs = pstmt.executeQuery();
					
					if (!rs.next()) {
						os.write("修改失败：员工ID不存在！".getBytes());
						return;
					}
					
					String oldAccount = rs.getString("employeeAccount");
					String newAccount = map.get(" employeeAccount");
					if (!oldAccount.equals(newAccount)) {
						String checkAccountSql = "select * from employee where employeeAccount=? and employeeId!=?";
						pstmt = conn.prepareStatement(checkAccountSql);
						pstmt.setString(1, newAccount);
						pstmt.setString(2, map.get("employeeId"));
						rs = pstmt.executeQuery();
						if (rs.next()) {
							os.write("修改失败：员工账号已被其他员工使用！".getBytes());
							return;
						}
					}
					
					String updateSql = "update employee set employeeName=?, employeeAccount=?, employeePwd=?, position=?, salary=?, workDate=?, capacity=? where employeeId=?";
					pstmt = conn.prepareStatement(updateSql);
					pstmt.setString(1, map.get(" employeeName"));
					pstmt.setString(2, map.get(" employeeAccount"));
					pstmt.setString(3, map.get(" employeePwd"));
					pstmt.setString(4, map.get(" position"));
					pstmt.setString(5, map.get(" salary"));
					pstmt.setString(6, map.get(" workDate"));
					pstmt.setString(7, map.get(" capacity"));
					pstmt.setString(8, map.get("employeeId"));
					
					int ret = pstmt.executeUpdate();
					if (ret > 0) {
						if (map.get(" capacity").equals("管理员")) {
							String updateAdminSql = "update admin set adminId=?, adminName=?, adminPwd=? where adminId=?";
							pstmt = conn.prepareStatement(updateAdminSql);
							pstmt.setString(1, map.get("employeeId"));
							pstmt.setString(2, map.get(" employeeName"));
							pstmt.setString(3, map.get(" employeePwd"));
							pstmt.setString(4, map.get("employeeId"));
							pstmt.executeUpdate();
						}
						os.write("修改员工信息成功！".getBytes());
					} else {
						os.write("修改员工信息失败！".getBytes());
					}
				} catch (SQLException e) {
					try {
						os.write(("修改失败，数据库错误：" + e.getMessage()).getBytes());
					} catch (IOException e1) {
						e1.printStackTrace();
					}
				} catch (IOException e) {
					e.printStackTrace();
				} finally {
					JdbcUtils.closeResultSet(rs);
					JdbcUtils.closeConnection(conn);
				}
			}
		};
		new Thread(task).start();
	}
	
	//删除员工信息
	public void deleteEmployee(OutputStream os, String employeeId) {
		Runnable task = new Runnable() {
			@Override
			public void run() {
				Connection conn = JdbcUtils.getConnection();
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				
				try {
					String checkSql = "select * from employee where employeeId=?";
					pstmt = conn.prepareStatement(checkSql);
					pstmt.setString(1, employeeId);
					rs = pstmt.executeQuery();
					
					if (!rs.next()) {
						os.write("删除失败：员工ID不存在！".getBytes());
						return;
					}
					
					String capacity = rs.getString("capacity");
					
					String deleteClockSql = "delete from clock where employeeId=?";
					pstmt = conn.prepareStatement(deleteClockSql);
					pstmt.setString(1, employeeId);
					pstmt.executeUpdate();
					
					String deleteEmployeeSql = "delete from employee where employeeId=?";
					pstmt = conn.prepareStatement(deleteEmployeeSql);
					pstmt.setString(1, employeeId);
					int ret = pstmt.executeUpdate();
					
					if (ret > 0) {
						if (capacity != null && capacity.equals("管理员")) {
							String deleteAdminSql = "delete from admin where adminId=?";
							pstmt = conn.prepareStatement(deleteAdminSql);
							pstmt.setString(1, employeeId);
							pstmt.executeUpdate();
						}
						os.write("删除员工成功！".getBytes());
					} else {
						os.write("删除员工失败！".getBytes());
					}
				} catch (SQLException e) {
					try {
						os.write(("删除失败，数据库错误：" + e.getMessage()).getBytes());
					} catch (IOException e1) {
						e1.printStackTrace();
					}
				} catch (IOException e) {
					e.printStackTrace();
				} finally {
					JdbcUtils.closeResultSet(rs);
					JdbcUtils.closeConnection(conn);
				}
			}
		};
		new Thread(task).start();
	}
	
	//批量导入员工
	public void batchImportEmployees(OutputStream os, String employeesInfo) {
		Runnable task = new Runnable() {
			@Override
			public void run() {
				Connection conn = JdbcUtils.getConnection();
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				
				String[] employeeList = employeesInfo.split("\\|");
				int successCount = 0;
				int failCount = 0;
				StringBuilder failReasons = new StringBuilder();
				
				try {
					conn.setAutoCommit(false);
					
					for (String e_info : employeeList) {
						if (e_info == null || e_info.trim().isEmpty()) {
							continue;
						}
						
						HashMap<String, String> map = spiltEmplyeeInfo(e_info);
						
						String idCheckSql = "select * from employee where employeeId=?";
						pstmt = conn.prepareStatement(idCheckSql);
						pstmt.setString(1, map.get("employeeId"));
						rs = pstmt.executeQuery();
						
						if (rs.next()) {
							failCount++;
							failReasons.append("员工ID[").append(map.get("employeeId")).append("]已存在; ");
							continue;
						}
						
						String accountCheckSql = "select * from employee where employeeAccount=?";
						pstmt = conn.prepareStatement(accountCheckSql);
						pstmt.setString(1, map.get(" employeeAccount"));
						rs = pstmt.executeQuery();
						
						if (rs.next()) {
							failCount++;
							failReasons.append("账号[").append(map.get(" employeeAccount")).append("]已存在; ");
							continue;
						}
						
						String insertSql = "insert into employee values(?,?,?,?,?,?,?,?)";
						pstmt = conn.prepareStatement(insertSql);
						pstmt.setString(1, map.get("employeeId"));
						pstmt.setString(2, map.get(" employeeName"));
						pstmt.setString(3, map.get(" employeeAccount"));
						pstmt.setString(4, map.get(" employeePwd"));
						pstmt.setString(5, map.get(" position"));
						pstmt.setString(6, map.get(" salary"));
						pstmt.setString(7, map.get(" workDate"));
						pstmt.setString(8, map.get(" capacity"));
						
						int ret = pstmt.executeUpdate();
						if (ret > 0) {
							if (map.get(" capacity").equals("管理员")) {
								String adminSql = "insert into admin values(?,?,?)";
								pstmt = conn.prepareStatement(adminSql);
								pstmt.setString(1, map.get("employeeId"));
								pstmt.setString(2, map.get(" employeeName"));
								pstmt.setString(3, map.get(" employeePwd"));
								pstmt.executeUpdate();
							}
							successCount++;
						} else {
							failCount++;
						}
					}
					
					conn.commit();
					String result = "批量导入完成！成功：" + successCount + "条，失败：" + failCount + "条。";
					if (failReasons.length() > 0) {
						result += " 失败原因：" + failReasons.toString();
					}
					os.write(result.getBytes());
					
				} catch (SQLException e) {
					try {
						conn.rollback();
						os.write(("批量导入失败，数据库错误：" + e.getMessage()).getBytes());
					} catch (SQLException | IOException e1) {
						e1.printStackTrace();
					}
				} catch (IOException e) {
					e.printStackTrace();
				} finally {
					try {
						conn.setAutoCommit(true);
					} catch (SQLException e) {
						e.printStackTrace();
					}
					JdbcUtils.closeResultSet(rs);
					JdbcUtils.closeConnection(conn);
				}
			}
		};
		new Thread(task).start();
	}
	
	//导出考勤报表
	public void exportAttendanceReport(OutputStream os, String exportInfo) {
		Runnable task = new Runnable() {
			@Override
			public void run() {
				Connection conn = JdbcUtils.getConnection();
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				
				String[] arr = exportInfo.split(",");
				String e_name = arr[0];
				String month = arr[1];
				
				try {
					String e_id = null;
					String idSql = "select employeeId from employee where employeeName=?";
					pstmt = conn.prepareStatement(idSql);
					pstmt.setString(1, e_name);
					rs = pstmt.executeQuery();
					
					if (!rs.next()) {
						os.write("导出失败：员工不存在！".getBytes());
						return;
					}
					e_id = rs.getString("employeeId");
					
					String lateCount = "0";
					String earlyOutCount = "0";
					String notWorkCount = "0";
					String clockDay = "0";
					
					String lateSql = "select count(workUpStatus) late from "
							+ "(select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus from "
							+ "(select * from worksheet where dayDate like ?) wk "
							+ "left join (select * from clock where employeeId=?) ck on wk.dayDate = ck.dayDate) dk "
							+ "where workUpStatus in ('迟到') and workDownStatus in('正常','早退')";
					pstmt = conn.prepareStatement(lateSql);
					pstmt.setString(1, month + "%");
					pstmt.setString(2, e_id);
					rs = pstmt.executeQuery();
					if (rs.next()) {
						lateCount = rs.getString("late");
					}
					
					String earlySql = "select count(workDownStatus) early from "
							+ "(select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus from "
							+ "(select * from worksheet where dayDate like ?) wk "
							+ "left join (select * from clock where employeeId=?) ck on wk.dayDate = ck.dayDate) dk "
							+ "where workDownStatus in ('早退') and workUpStatus in('正常','迟到')";
					pstmt = conn.prepareStatement(earlySql);
					pstmt.setString(1, month + "%");
					pstmt.setString(2, e_id);
					rs = pstmt.executeQuery();
					if (rs.next()) {
						earlyOutCount = rs.getString("early");
					}
					
					String notWorkSql = "select count(ek.dayDate) ow from "
							+ "(select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus from "
							+ "(select * from worksheet where dayDate like ?) wk "
							+ "left join (select * from clock where employeeId=?) ck on wk.dayDate = ck.dayDate order by wk.dayDate) ek "
							+ "where ek.employeeId is null or (ek.workUpStatus is null or ek.workUpStatus='缺勤') "
							+ "or (ek.workDownStatus is null or ek.workDownStatus='缺勤')";
					pstmt = conn.prepareStatement(notWorkSql);
					pstmt.setString(1, month + "%");
					pstmt.setString(2, e_id);
					rs = pstmt.executeQuery();
					if (rs.next()) {
						notWorkCount = rs.getString("ow");
					}
					
					String clockDaySql = "select count(ek.dayDate) ow from "
							+ "(select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus from "
							+ "(select * from worksheet where dayDate like ?) wk "
							+ "left join (select * from clock where employeeId=?) ck on wk.dayDate = ck.dayDate order by wk.dayDate) ek "
							+ "where ek.employeeId is not null";
					pstmt = conn.prepareStatement(clockDaySql);
					pstmt.setString(1, month + "%");
					pstmt.setString(2, e_id);
					rs = pstmt.executeQuery();
					if (rs.next()) {
						clockDay = rs.getString("ow");
					}
					
					String detailSql = "select id,wk.dayDate,employeeId,workUp,workUpStatus,workDown,workDownStatus from "
							+ "(select * from worksheet where dayDate like ?) wk "
							+ "left join (select * from clock where employeeId=?) ck on wk.dayDate = ck.dayDate order by wk.dayDate";
					pstmt = conn.prepareStatement(detailSql);
					pstmt.setString(1, month + "%");
					pstmt.setString(2, e_id);
					rs = pstmt.executeQuery();
					
					StringBuilder report = new StringBuilder();
					report.append("=====================================\r\n");
					report.append("       YTG考勤系统 - 考勤报表\r\n");
					report.append("=====================================\r\n");
					report.append("员工姓名：").append(e_name).append("\r\n");
					report.append("员工ID：").append(e_id).append("\r\n");
					report.append("统计月份：").append(month).append("\r\n");
					report.append("=====================================\r\n");
					report.append("【统计汇总】\r\n");
					report.append("出勤天数：").append(clockDay).append("天\r\n");
					report.append("迟到次数：").append(lateCount).append("次\r\n");
					report.append("早退次数：").append(earlyOutCount).append("次\r\n");
					report.append("缺勤天数：").append(notWorkCount).append("天\r\n");
					report.append("=====================================\r\n");
					report.append("【详细记录】\r\n");
					report.append("序号\t日期\t\t上班时间\t状态\t下班时间\t状态\r\n");
					report.append("-------------------------------------\r\n");
					
					int id = 1;
					while (rs.next()) {
						String dayDate = rs.getString("wk.dayDate");
						String workUp = rs.getString("workUp");
						String workUpStatus = rs.getString("workUpStatus");
						String workDown = rs.getString("workDown");
						String workDownStatus = rs.getString("workDownStatus");
						
						report.append(id).append("\t")
							  .append(dayDate != null ? dayDate : "-").append("\t")
							  .append(workUp != null ? workUp : "-").append("\t")
							  .append(workUpStatus != null ? workUpStatus : "-").append("\t")
							  .append(workDown != null ? workDown : "-").append("\t")
							  .append(workDownStatus != null ? workDownStatus : "-").append("\r\n");
						id++;
					}
					report.append("=====================================\r\n");
					report.append("导出时间：").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("\r\n");
					report.append("=====================================\r\n");
					
					String fileName = "attendance_report_" + e_name + "_" + month.replace("-", "") + ".txt";
					java.io.FileWriter fw = new java.io.FileWriter(fileName);
					fw.write(report.toString());
					fw.close();
					
					os.write(("导出成功！文件已保存为：" + fileName).getBytes());
					
				} catch (SQLException e) {
					try {
						os.write(("导出失败，数据库错误：" + e.getMessage()).getBytes());
					} catch (IOException e1) {
						e1.printStackTrace();
					}
				} catch (IOException e) {
					try {
						os.write(("导出失败，文件写入错误：" + e.getMessage()).getBytes());
					} catch (IOException e1) {
						e1.printStackTrace();
					}
				} finally {
					JdbcUtils.closeResultSet(rs);
					JdbcUtils.closeConnection(conn);
				}
			}
		};
		new Thread(task).start();
	}
}
