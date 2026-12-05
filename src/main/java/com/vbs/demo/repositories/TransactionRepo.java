package com.vbs.demo.repositories;


import com.vbs.demo.models.Transactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepo extends JpaRepository<Transactions , Integer> {
    List<Transactions> findAllByUserId(int id);
}
