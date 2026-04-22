package com.vos.platform.web;

import com.vos.platform.domain.PhoneNumber;
import com.vos.platform.service.NumberService;
import com.vos.platform.web.dto.ImportPhoneNumbersRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/numbers")
@RequiredArgsConstructor
public class NumberController {

    private final NumberService numberService;

    @PostMapping("/import")
    public List<PhoneNumber> importNumbers(@Valid @RequestBody ImportPhoneNumbersRequest request) {
        return numberService.importNumbers(request);
    }
}

