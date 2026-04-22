package com.vos.platform.service;

import com.vos.platform.common.enums.RoutingStatus;
import com.vos.platform.domain.PhoneNumber;
import com.vos.platform.repository.PhoneNumberRepository;
import com.vos.platform.web.dto.ImportPhoneNumbersRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NumberService {

    private final PhoneNumberRepository phoneNumberRepository;

    @Transactional
    public List<PhoneNumber> importNumbers(ImportPhoneNumbersRequest request) {
        List<PhoneNumber> imported = new ArrayList<>();
        for (String rawNumber : request.phoneNumbers()) {
            String phoneNumber = rawNumber.trim();
            PhoneNumber entity = phoneNumberRepository.findByPhoneNumber(phoneNumber)
                    .orElseGet(PhoneNumber::new);
            entity.setPhoneNumber(phoneNumber);
            entity.setLineProviderName(request.lineProviderName());
            entity.setTenantShortName(request.tenantShortName());
            entity.setBusinessType(request.businessType());
            if (entity.getStatus() == null) {
                entity.setStatus(RoutingStatus.READY);
            }
            imported.add(phoneNumberRepository.save(entity));
        }
        return imported;
    }
}
