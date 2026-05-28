package com.sto.manager.repository;

import com.sto.manager.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClientRepository extends  JpaRepository<Client, Long> {
    Optional<Client> findByPhone(String phone);
}
