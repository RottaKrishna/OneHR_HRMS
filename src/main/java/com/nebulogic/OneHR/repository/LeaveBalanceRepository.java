package com.nebulogic.OneHR.repository;


import com.nebulogic.OneHR.Model.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Integer> {

}
