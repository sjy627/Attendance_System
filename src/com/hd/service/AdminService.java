package com.hd.service;

import com.hd.bean.Employee;
import com.hd.network.NetWork;

import message.MsgCallBack;

public class AdminService {
	private NetWork netWork;
	private MsgCallBack msgCallBack;
	
	public AdminService(NetWork netWork,MsgCallBack msgCallBack) {
		this.netWork = netWork;
		this.msgCallBack = msgCallBack;
	}
	
	//����Ա��
	public void addEmployee(Employee employee,String socketKey) {
		netWork.send("����Ա����Ϣ",socketKey);
		String response1 = netWork.clientRead(socketKey);
		print("�������ɹ����յ�"+response1+"����");
		String e_info = employee.toString();
		netWork.send(e_info, socketKey);
		String response2 = netWork.clientRead(socketKey);
		if(response2.contains("Ա��id�Ѿ���ʹ��")) {
			msgCallBack.addEmployeeFalied(response2);
		}else if(response2.contains("Ա���˺��Ѿ���ʹ��")) {
			msgCallBack.addEmployeeFalied(response2);
		}else if(response2.contains("�ɹ�")) {
			msgCallBack.addEmployeeSuccess(response2);
		}else if(response2.contains("ʧ��")) {
			msgCallBack.addEmployeeFalied(response2);
		}else if(response2.contains("���ݸ�ʽ")) {
			msgCallBack.addEmployeeFalied(response2);
		}
	}
	
	//�鿴ĳԱ���Ŀ���ͳ��
	public void viewAllInfo(String e_name,String month,String socketKey) {
		//�������������������ָ��
		netWork.send("�鿴Ա������ͳ��", socketKey);
		//���շ���������
		String response1 = netWork.clientRead(socketKey);
		print("�������ɹ����յ�" + response1 + "����");;
		//���˺����ѯ���ںϲ�
		String sendInfo = e_name+","+month;
		//����Ϣ���͸�������
		netWork.send(sendInfo, socketKey);
		//���շ������Ĳ�ѯ����
		String response2 = netWork.clientRead(socketKey);
		if(response2.contains("��ѯʧ��")) {
			print(response2);
		}else if(response2.contains("��ѯ�ɹ�")) {
			String[] arr = response2.split(",");
			print(arr[0]);
			System.out.println("id         ����                               Ա��id  �ϰ��ʱ��   ״̬          �°��ʱ��       ״̬");
			for (int i = 1; i < arr.length; i++) {
				System.out.println(arr[i]);
			}
		}
	}
	
	public void exit(boolean isRun) {
	
	}
	
	//修改员工信息
	public void updateEmployee(Employee employee, String socketKey) {
		netWork.send("修改员工信息", socketKey);
		String response1 = netWork.clientRead(socketKey);
		print("发送成功，收到" + response1 + "确认");
		String e_info = employee.toString();
		netWork.send(e_info, socketKey);
		String response2 = netWork.clientRead(socketKey);
		if (response2.contains("成功")) {
			msgCallBack.updateEmployeeSuccess(response2);
		} else {
			msgCallBack.updateEmployeeFailed(response2);
		}
	}
	
	//删除员工
	public void deleteEmployee(String employeeId, String socketKey) {
		netWork.send("删除员工信息", socketKey);
		String response1 = netWork.clientRead(socketKey);
		print("发送成功，收到" + response1 + "确认");
		netWork.send(employeeId, socketKey);
		String response2 = netWork.clientRead(socketKey);
		if (response2.contains("成功")) {
			msgCallBack.deleteEmployeeSuccess(response2);
		} else {
			msgCallBack.deleteEmployeeFailed(response2);
		}
	}
	
	//批量导入员工
	public void batchImportEmployees(String employeesInfo, String socketKey) {
		netWork.send("批量导入员工", socketKey);
		String response1 = netWork.clientRead(socketKey);
		print("发送成功，收到" + response1 + "确认");
		netWork.send(employeesInfo, socketKey);
		String response2 = netWork.clientRead(socketKey);
		msgCallBack.batchImportResult(response2);
	}
	
	//导出考勤报表
	public void exportAttendanceReport(String e_name, String month, String socketKey) {
		netWork.send("导出考勤报表", socketKey);
		String response1 = netWork.clientRead(socketKey);
		print("发送成功，收到" + response1 + "确认");
		String sendInfo = e_name + "," + month;
		netWork.send(sendInfo, socketKey);
		String response2 = netWork.clientRead(socketKey);
		msgCallBack.exportReportResult(response2);
	}

	public void print(String str) {
		System.out.println("[YTG]"+str);
	}
}
