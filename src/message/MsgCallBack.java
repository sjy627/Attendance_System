package message;



public interface MsgCallBack {
	//------�ͻ����������----
	
	//����������״̬
	public void onCreateServer(boolean ret);
	
	//����socket״̬
	public void onAccept(String ip,int port);
	
	//���ӷ�����״̬
	public void onConnecteServer(boolean ret,String myScoketId);
	
	
	
	//��ͨԱ��
	
	//��ͨԱ���ϰ�򿨳ɹ�
	public void workUpSuccess(boolean ret,String info);
	
	//��ͨԱ���ϰ��ʧ��
	public void workUpOnFailed(String str);
	
	//��ͨԱ���°�򿨳ɹ�
	public void workDownSuccess(boolean ret,String info);
	
	//��ͨԱ���°��ʧ��
	public void workDownOnFailed(String str);
	
	//����Ա
	
	//����Ա���ɹ�
	public void addEmployeeSuccess(String str);
	
	//添加员工失败
	public void addEmployeeFalied(String str);
	
	//修改员工成功
	public void updateEmployeeSuccess(String str);
	
	//修改员工失败
	public void updateEmployeeFailed(String str);
	
	//删除员工成功
	public void deleteEmployeeSuccess(String str);
	
	//删除员工失败
	public void deleteEmployeeFailed(String str);
	
	//批量导入员工结果
	public void batchImportResult(String str);
	
	//导出报表结果
	public void exportReportResult(String str);

}
