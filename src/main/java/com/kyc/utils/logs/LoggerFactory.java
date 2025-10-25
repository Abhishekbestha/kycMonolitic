package com.kyc.utils.logs;

import com.kyc.utils.config.ApiErrorProperties;
import com.kyc.utils.config.PropertyInputs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class LoggerFactory<T> implements KycLogger<T> {
    private static LoggerFactory<?> instance;
    private final PropertyInputs propertyInputs;
    private FileOutputStream debug;
    private FileOutputStream request;
    private FileOutputStream response;
    private FileOutputStream error;
    private File errorLogFile;
    private T clazz;

    @Autowired
    public LoggerFactory(PropertyInputs propertyInputs) {
        this.propertyInputs = propertyInputs;
        try {
            String pr = propertyInputs.getLOGS_PATH();
            if (pr != null) {
                String modifiedDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
                File debugLogFile = new File(pr + File.separator + "debug" + "-" + modifiedDate + ".log");
                File requestLogFile = new File(pr + File.separator + "request" + "-" + modifiedDate + ".log");
                File responseLogFile = new File(pr + File.separator + "response" + "-" + modifiedDate + ".log");
                errorLogFile = new File(pr + File.separator + "error" + "-" + modifiedDate + ".log");

                if (!debugLogFile.exists()) {
                    debugLogFile.createNewFile();
                }
                if (!requestLogFile.exists()) {
                    requestLogFile.createNewFile();
                }
                if (!responseLogFile.exists()) {
                    responseLogFile.createNewFile();
                }
                if (!errorLogFile.exists()) {
                    errorLogFile.createNewFile();
                }
                debug = new FileOutputStream(debugLogFile);
                request = new FileOutputStream(requestLogFile);
                response = new FileOutputStream(responseLogFile);
                error = new FileOutputStream(errorLogFile);
            } else {
                throw new IllegalStateException("LOG_PATH is not configured in PropertyInputs");
            }
        } catch (Exception ex) {
            System.out.println("===========================");
            System.out.println("setup error :: KycSystems");
            ex.printStackTrace(System.out);
            System.out.println("===========================");
        }
        instance = this;
    }

    public LoggerFactory(T clazz, PropertyInputs propertyInputs) {
        this(propertyInputs);
        this.clazz = clazz;
    }

    private static LoggerFactory<?> getInstance() {
        if (instance == null) {
            throw new IllegalStateException("LoggerFactory not initialized by Spring");
        }
        return instance;
    }

//    private static LoggerFactory getInstance() {
//        if (instance == null) {
//            instance = new LoggerFactory();
//        }
//        return instance;
//    }

    @Override
    public void debug(String log, Object id) throws Exception {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String className = this.clazz == null ? " " : this.clazz.toString().replace("class", "");
        log = "[" + time + "]" + "  " + "[" + className + "]" + "  " + "[ID: " + id + "]" + "  " + log + "\n";
        instance.debug.write(log.getBytes());
    }

    @Override
    public void request(String log, Object id) throws Exception {
        String time = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        String className = this.clazz == null ? " " : this.clazz.toString().replace("class", "");
        log = "[" + time + "]" + "  " + "[" + className + "]" + "  " + "[ID: " + id + "]" + "  " + log + "\n";
        instance.request.write(log.getBytes());
    }

    @Override
    public void response(String log, Object id) throws Exception {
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
            instance.error.write((log + "\n" + ex.getMessage() + "\n" + sw.toString()).getBytes());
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
            instance.error.write((log + "\n" + ex.getMessage() + "\n" + sw.toString()).getBytes());
        } catch (Exception exc) {
            System.out.println("setup error");
            exc.printStackTrace(System.out);
        }
    }

}
