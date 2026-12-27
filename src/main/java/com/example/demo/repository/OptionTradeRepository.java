package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.OptionTrade;

public interface OptionTradeRepository extends JpaRepository<OptionTrade, Long> {
}