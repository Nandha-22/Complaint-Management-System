package cms;
import cms.ui.LoginFrame;
import cms.db.DatabaseConnection;
public class Main {
	public static void main(String[] args) {
		 DatabaseConnection db = DatabaseConnection.getInstance();
	     LoginFrame lf = new LoginFrame();
	}
}
