package com.kyc.core.logs;

import com.kyc.core.config.ApiErrorProperties;
import com.kyc.core.config.PropertyInputs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
@DependsOn("propertyInputs")
@Order(2)  // Second: Initialize Logger (needs PropertyInputs for LOGS_PATH)
public class LoggerFactory<T> implements Logger<T> {

    private static LoggerFactory instance;
    private static PropertyInputs propertyInputs;
    String pr;
    Date date = new Date();
    File errorLogFile = null;
    private FileOutputStream debug;
    private FileOutputStream request;
    private FileOutputStream response;
    private FileOutputStream error;
    private T clazz;

    @Autowired
    public LoggerFactory(PropertyInputs propertyInputs) {
        LoggerFactory.propertyInputs = propertyInputs;
        // Set this as the singleton instance
        instance = this;
        // Initialize log files after PropertyInputs is injected
        initializeLogFiles();
    }

    public LoggerFactory(T clazz) {
        getInstance();
        String modifiedDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        if (instance != null && instance.error != null && instance.errorLogFile != null) {
            if (!instance.errorLogFile.getName().contains(modifiedDate)) {
                instance.initializeLogFiles();
            }
        }
        this.clazz = clazz;
    }

    @SuppressWarnings("rawtypes")
    private static LoggerFactory getInstance() {
        if (instance == null) {
            System.out.println("LoggerFactory: getInstance() called but instance is null - waiting for Spring initialization");
        }
        return instance;
    }

    private void initializeLogFiles() {
        try {
            if (propertyInputs != null) {
                pr = propertyInputs.getLOGS_PATH();
            }
            if (pr != null && !pr.isEmpty()) {
                String modifiedDate = new SimpleDateFormat("yyyy-MM-dd").format(date);
                File debugLogFile = new File(pr + File.separator + "debug" + "-" + modifiedDate + ".log");
                File requestLogFile = new File(pr + File.separator + "request" + "-" + modifiedDate + ".log");
                File responseLogFile = new File(pr + File.separator + "response" + "-" + modifiedDate + ".log");
                errorLogFile = new File(pr + File.separator + "error" + "-" + modifiedDate + ".log");

                // Create FileOutputStream with append mode (true parameter)
                debug = new FileOutputStream(debugLogFile, true);
                request = new FileOutputStream(requestLogFile, true);
                response = new FileOutputStream(responseLogFile, true);
                error = new FileOutputStream(errorLogFile, true);

                System.out.println("LoggerFactory: Log files initialized successfully at: " + pr);
            } else {
                System.out.println("LoggerFactory: LOGS_PATH is null or empty, logging disabled");
            }
        } catch (Exception ex) {
            System.out.println("===========================");
            System.out.println("LoggerFactory: Error initializing log files");
            ex.printStackTrace(System.out);
            System.out.println("===========================");
        }
    }

    @Override
    public void debug(String log, Object id) throws IOException {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String className = this.clazz == null ? " " : this.clazz.toString().replace("class", "");
        log = "[" + time + "]" + "  " + "[" + className + "]" + "  " + "[ID: " + id + "]" + "  " + log + "\n";
        instance.debug.write(log.getBytes());
    }

    @Override
    public void request(String log, Object id) throws IOException {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String className = this.clazz == null ? " " : this.clazz.toString().replace("class", "");
        log = "[" + time + "]" + "  " + "[" + className + "]" + "  " + "[ID: " + id + "]" + "  " + log + "\n";
        instance.request.write(log.getBytes());
    }

    @Override
    public void response(String log, Object id) throws IOException {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String className = this.clazz == null ? " " : this.clazz.toString().replace("class", "");
        log = "[" + time + "]" + "  " + "[" + className + "]" + "  " + "[ID: " + id + "]" + "  " + log + "\n";
        instance.response.write(log.getBytes());
    }

    @Override
    public void error(String log, Object id, Exception ex) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String className = this.clazz == null ? " " : this.clazz.toString().replace("class", "");
        log = "[" + time + "]" + "  " + "[" + className + "]" + "  " + "[ID: " + id + "]" + "  " + log + "\n";
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        ex.printStackTrace(pw);
        try {
            instance.error.write((log + "\n" + ex.getMessage() + "\n" + sw).getBytes());
        } catch (Exception exc) {
            System.out.println("setup error");
            exc.printStackTrace(System.out);
        }
    }

    @Override
    public void error(String log, Object id, ApiErrorProperties ex) {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String className = this.clazz == null ? " " : this.clazz.toString().replace("class", "");
        log = "[" + time + "]" + "  " + "[" + className + "]" + "  " + "[ID: " + id + "]" + "  " + log + "\n";
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        ex.printStackTrace(pw);
        try {
            instance.error.write((log + "\n" + ex.getMessage() + "\n" + sw).getBytes());
        } catch (Exception exc) {
            System.out.println("setup error");
            exc.printStackTrace(System.out);
        }
    }

    // Method to add a separator line (used at end of job/transaction)
    public void separator() throws IOException {
        instance.debug.write("\n".getBytes());
        instance.request.write("\n".getBytes());
        instance.response.write("\n".getBytes());
        instance.error.write("\n".getBytes());
    }

}
