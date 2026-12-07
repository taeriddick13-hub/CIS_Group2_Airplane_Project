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
            // TODO: Authenticate against dbManager and return a VO.User,
            // or throw CustomExceptions.CustomException if login fails.
            throw new UnsupportedOperationException("login not implemented yet");
        }
    }
}
