package vn.jitsu.bookingservice.infrastructure.configuration;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

public class ServletRegistry {
    public static void registerAll(Tomcat tomcat, Context ctx) {
        // Ticket
        AppFactory factory = new AppFactory();

        tomcat.addServlet(ctx, "sessionServlet", factory.sessionServlet());
        ctx.addServletMappingDecoded("/api/v1/sessions/*", "sessionServlet");

        tomcat.addServlet(ctx, "ticketServlet", factory.ticketServlet());
        ctx.addServletMappingDecoded("/api/v1/tickets/*", "ticketServlet");

        tomcat.addServlet(ctx, "assignmentServlet", factory.assignmentServlet());
        ctx.addServletMappingDecoded("/api/v1/assignments/*", "assignmentServlet");
    }
}
