package com.example.itsm.controller;

import com.example.itsm.scheduler.ContractScheduler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @Autowired
    private ContractScheduler contractScheduler;


    @GetMapping("/api/test/run-scheduler")
    public String runSchedulerManually() {
        contractScheduler.deactivateExpiredContracts();
        return "✅ Scheduler executed manually! Check your console/dashboard.";
    }
}