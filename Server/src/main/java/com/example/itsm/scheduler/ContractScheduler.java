package com.example.itsm.scheduler;

import com.example.itsm.model.EmploymentDetails;
import com.example.itsm.model.User;
import com.example.itsm.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ContractScheduler {

    private final UserRepository userRepository;

    public ContractScheduler(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Runs every day at Midnight
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional // Good practice for batch updates
    public void deactivateExpiredContracts() {
        LocalDateTime now = LocalDateTime.now();
        List<User> users = userRepository.findAll();

        for (User user : users) {

            EmploymentDetails details = user.getEmploymentDetails();


            if (user.isActive() && details != null && "CONTRACT".equals(details.getEmploymentType())) {

                // 3. Check Expiry
                if (details.getExpiryDate() != null && !details.getExpiryDate().isAfter(now)) {

                    //  Deactivate the User if contract ends
                    user.setActive(false);
                    userRepository.save(user);

                    System.out.println("Scheduler: Deactivated expired contract user: " + user.getEmail());
                }
            }
        }
    }
}