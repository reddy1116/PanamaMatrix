
package com.example.demo.Controller;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.PricingRequest;
import com.example.demo.dto.PricingResponse;
import com.example.demo.service.PricingService;

import java.util.List;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PricingResponse price(@Valid @RequestBody PricingRequest request) {
        return pricingService.price(request);
    }

    @GetMapping
    public List<PricingResponse> findAll() {
        return pricingService.findAll();
    }

    @GetMapping("/{id}")
    public PricingResponse findById(@PathVariable Long id) {
        return pricingService.findById(id);
    }
}