package Eventhub.demo.User.Utils;

import Eventhub.demo.Common.Exception.UserNotFoundException;
import Eventhub.demo.Registration.Entity.Registration;
import Eventhub.demo.User.Entity.User;
import Eventhub.demo.User.Repository.UserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class UserUtils {
    private final UserRepository userRepository;
    UserUtils(UserRepository userRepository){
        this.userRepository = userRepository;
    }
    public User findUserByUserId(UUID userId){
        return userRepository.findUserByUserId(userId);
    }
    public void addRegistrationToUser(UUID userid,Registration registration){
        User user = findUserByUserId(userid);
        if(user == null){
            throw new UserNotFoundException("No user found with given USER ID " + userid);
        }
        List<Registration>registrationList = user.getRegistrations();
        registrationList.add(registration);
    }
}
