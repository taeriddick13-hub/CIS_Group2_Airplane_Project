package common;

public class CustomExceptions {

    public static class CustomException extends Exception{
        public CustomException(String message){
            super(message);
        }
        public CustomException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    // Dylan's code; moved to CustomExceptions by Grace
    public static class FlightFullyBookedException extends CustomException {
        public FlightFullyBookedException(String message){
            super(message);
        }
    }

    public static class FlightNotFoundException extends CustomException {
        public FlightNotFoundException(String message){
            super(message);
        }
    }
}
