package Eventhub.demo.Config;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class AuthUtils {
    public static Authentication getAuthentication(){
        return SecurityContextHolder.getContext().getAuthentication();
    }
    public static boolean isAuthenticated(){
        Authentication authentication = getAuthentication();
        return authentication!=null && authentication.isAuthenticated();
    }


    public static UUID getCurrentUserId(){
        if(isAuthenticated()){
            return UUID.fromString(getAuthentication().getName());
        }
        return null;
    }

    public static String getCurrentUserRole(){
        if (isAuthenticated()){
            return getAuthentication().getAuthorities().toString();
        }
        return null;
    }


}
