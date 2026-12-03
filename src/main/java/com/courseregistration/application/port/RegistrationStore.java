package com.courseregistration.application.port;

import java.util.function.Function;
public interface RegistrationStore {
    <T> T executeTransaction(Function<RegistrationData,T> operation);
    <T> T executeRead(Function<RegistrationReadView,T> operation);
}
