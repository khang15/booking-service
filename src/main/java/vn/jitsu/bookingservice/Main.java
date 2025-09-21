package vn.jitsu.bookingservice;

import org.apache.catalina.Context;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.startup.Tomcat;
import vn.jitsu.bookingservice.infrastructure.configuration.ServletRegistry;

import java.io.File;

public class Main {
    public static void main(String[] args) throws Exception {
        Tomcat tomcat = new Tomcat();

        Connector connector = new Connector();
        connector.setPort(8080);
        tomcat.getService().addConnector(connector);
        tomcat.setConnector(connector);

        Context ctx = tomcat.addContext("", new File(".").getAbsolutePath());

        ServletRegistry.registerAll(tomcat, ctx);

        tomcat.start();
        tomcat.getServer().await();
    }
}