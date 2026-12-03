package com.courseregistration.application.port;

import com.courseregistration.domain.model.*;
import java.util.*;
public interface RegistrationReadView {
    Optional<Registration> findByLearnerId(String learnerId);
    long countEnrolled();
    List<Registration> getOrderedWaitlist();
    List<Registration> getRegistrations();
    List<RegistrationChangelog> getChangelog();
}
