package bizlogic;

import DBPackage.DBUtil;
import common.CustomExceptions;
import common.VO;

public class Bizlogic {

    public interface ReservationOperations {
        VO.User login(String username, String password) throws CustomExceptions.CustomException;
    }

    public static class DefaultBizLogic implements ReservationOperations {
        private final DBUtil dbManager;

        public DefaultBizLogic(DBUtil dbManager) {
            this.dbManager = dbManager;
        }

        @Override
        public VO.User login(String username, String password) throws CustomExceptions.CustomException {
            try {
                VO credentials = new VO();
                credentials.setUsername(username);
                credentials.setPassword(password);
                VO.User user = dbManager.login(credentials);
                if (user == null) {
                    throw new CustomExceptions.CustomException("Invalid username or password.");
                }
                return user;
            } catch (java.sql.SQLException e) {
                throw new CustomExceptions.CustomException("Unable to authenticate: " + e.getMessage(), e);
            }
        }
    }
}
