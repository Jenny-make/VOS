package com.vos.platform.repository;

import com.vos.platform.domain.PhoneNumber;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PhoneNumberRepository extends JpaRepository<PhoneNumber, Long> {

    Optional<PhoneNumber> findByPhoneNumber(String phoneNumber);

    List<PhoneNumber> findByPhoneNumberIn(List<String> phoneNumbers);
}

