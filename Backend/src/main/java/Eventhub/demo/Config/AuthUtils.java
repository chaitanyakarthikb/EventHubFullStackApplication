package Eventhub.demo.Config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class AuthUtils {
    static Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    public static boolean isAuthenticated(){
        return authentication!=null && authentication.isAuthenticated();
    }

    public static UUID getCurrentUserId(){
        if(isAuthenticated()){
            return UUID.fromString(authentication.getName());
        }
        return null;
    }

    public static String getCurrentUserRole(){
        if (isAuthenticated()){
            return authentication.getAuthorities().toString();
        }
        return null;
    }


}
