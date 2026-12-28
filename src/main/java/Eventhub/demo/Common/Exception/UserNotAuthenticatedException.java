package Eventhub.demo.Common.Exception;

public class UserNotAuthenticatedException extends RuntimeException{
    public UserNotAuthenticatedException(String message){
        super(message);
    }
}
