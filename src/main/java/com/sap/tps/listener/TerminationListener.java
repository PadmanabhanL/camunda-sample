package com.sap.tps.listener;

import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.ExecutionListener;

import java.time.LocalDateTime;

public class TerminationListener implements ExecutionListener {
    @Override
    public void notify(DelegateExecution delegateExecution) throws Exception {
        System.out.println(LocalDateTime.now() + " ["+Thread.currentThread().getName() + "] " +"TerminationListener");

    }
}
