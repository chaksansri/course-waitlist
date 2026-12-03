package com.courseregistration.domain.policy;

import com.courseregistration.domain.model.*;
@FunctionalInterface
public interface EligibilityPolicy { boolean isEligible(Learner learner, Course course); }
