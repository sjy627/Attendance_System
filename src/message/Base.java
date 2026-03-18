package message;

public class Base implements MsgCallBack {

	@Override
	public void onCreateServer(boolean ret) {
	}

	@Override
	public void onAccept(String ip, int port) {
	}

	@Override
	public void onConnecteServer(boolean ret, String myScoketId) {
	}

	@Override
	public void workUpSuccess(boolean ret, String info) {
	}

	@Override
	public void workUpOnFailed(String str) {
	}

	@Override
	public void workDownSuccess(boolean ret, String infoo) {
	}

	@Override
	public void workDownOnFailed(String str) {
	}

	@Override
	public void addEmployeeSuccess(String str) {
	}

	@Override
	public void addEmployeeFalied(String str) {
	}

	@Override
	public void updateEmployeeSuccess(String str) {
	}

	@Override
	public void updateEmployeeFailed(String str) {
	}

	@Override
	public void deleteEmployeeSuccess(String str) {
	}

	@Override
	public void deleteEmployeeFailed(String str) {
	}

	@Override
	public void batchImportResult(String str) {
	}

	@Override
	public void exportReportResult(String str) {
	}

}
