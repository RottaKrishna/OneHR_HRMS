package com.nebulogic.OneHR.repository;

import com.nebulogic.OneHR.Model.Leave;
import com.nebulogic.OneHR.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Date;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Integer> {

    boolean existsByUserIdAndFromDateBetween(User user, Date rangeStart, Date rangeEnd);

    boolean existsByUserIdAndToDateBetween(User user, Date rangeStart, Date rangeEnd);


    //To Find the Leaves of the Employees
    Collection<Leave> findByUserId(User subordinate);
}