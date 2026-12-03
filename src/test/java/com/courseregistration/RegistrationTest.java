package com.courseregistration;
import org.junit.jupiter.api.Test;
class RegistrationTest {
    @Test void capacityAndDuplicates(){VerificationSuite.capacityAndDuplicates();}
    @Test void fifo(){VerificationSuite.fifo();}
    @Test void prerequisitesAndAudit(){VerificationSuite.prerequisitesAndAudit();}
    @Test void allIneligibleAndEmpty(){VerificationSuite.allIneligibleAndEmpty();}
    @Test void invalidWithdrawalAndReenroll(){VerificationSuite.invalidWithdrawalAndReenroll();}
    @Test void rollback() throws Exception {VerificationSuite.rollback();}
    @Test void storeIsolation(){VerificationSuite.storeIsolation();}
    @Test void concurrentCapacity() throws Exception {VerificationSuite.concurrentCapacity();}
    @Test void concurrentDuplicatesAndDrops() throws Exception {VerificationSuite.concurrentDuplicatesAndDrops();}
    @Test void concurrentFifoAndNewEnrollment() throws Exception {VerificationSuite.concurrentFifoAndNewEnrollment();}
    @Test void retrievalAndDomain(){VerificationSuite.retrievalAndDomain();}
}
