package bizlogic;

import DBPackage.DBUtil;
import common.Customer;
import common.User;
import common.VO;

public class Bizlogic {

    private static User currentUser;

    public static User getCurrentUser() {
        return currentUser;
    }

    private DBUtil dbUtil = new DBUtil();

    public void process(VO vo) {

    }
}
