package com.courseregistration.application.port;

import com.courseregistration.domain.model.Learner;
import java.util.Optional;
@FunctionalInterface
public interface LearnerDataSource { Optional<Learner> findById(String learnerId); }
