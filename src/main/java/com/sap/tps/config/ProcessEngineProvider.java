package com.sap.tps.config;


import org.camunda.bpm.engine.ProcessEngine;
import org.camunda.bpm.engine.ProcessEngineConfiguration;

import java.time.LocalDateTime;

public class ProcessEngineProvider {

    private static ProcessEngine processEngine;

    private ProcessEngineProvider() {}

    public static ProcessEngine getProcessEngine() {
        if (processEngine == null) {
            synchronized (ProcessEngineProvider.class) {
                if (processEngine == null) {
                    String dbUrl = "jdbc:sqlserver://localhost:1433;databaseName=async_tps;encrypt=false;";
                    String dbDriver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
                    String dbUser = "silveruserlogin"; // Your SQL Server Username
                    String dbPassword = "agpeople0112"; // Your SQL Server Password

                    processEngine = ProcessEngineConfiguration
                            .createStandaloneProcessEngineConfiguration()
                            .setJdbcUrl(dbUrl)
                            .setJdbcDriver(dbDriver)
                            .setJdbcUsername(dbUser)
                            .setJdbcPassword(dbPassword)
                            // This creates tables if they don't exist
                            .setDatabaseSchemaUpdate(ProcessEngineConfiguration.DB_SCHEMA_UPDATE_TRUE)
                            .setJobExecutorActivate(true)
                            .buildProcessEngine();
                   /* processEngine = ProcessEngineConfiguration
                            .createStandaloneProcessEngineConfiguration()
                            .setJdbcUrl("jdbc:h2:mem:camunda-db;DB_CLOSE_DELAY=-1")
                            .setJdbcDriver("org.h2.Driver")
                            .setJdbcUsername("sa")
                            .setJdbcPassword("")
                            .setDatabaseSchemaUpdate(ProcessEngineConfiguration.DB_SCHEMA_UPDATE_TRUE)
                            .setJobExecutorActivate(true) //For Async Tasks
                            .buildProcessEngine();*/
                }
            }

            System.out.println(LocalDateTime.now() + " [" + Thread.currentThread().getName() + "] " + "Camunda Engine Started Successfully!");

            processEngine.getRepositoryService().createDeployment()
                    .addClasspathResource("tpsFlow.bpmn")
                    .deploy();
            return processEngine;
        }
        return processEngine;
    }
}
