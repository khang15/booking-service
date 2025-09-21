package vn.jitsu.bookingservice.infrastructure.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import redis.clients.jedis.JedisPool;
import vn.jitsu.bookingservice.application.facade.AssignmentFacade;
import vn.jitsu.bookingservice.application.facade.SessionFacade;
import vn.jitsu.bookingservice.application.facade.TicketFacade;
import vn.jitsu.bookingservice.application.port.inbound.*;
import vn.jitsu.bookingservice.application.port.outbound.*;
import vn.jitsu.bookingservice.application.usecase.bookticket.BookTicketImpl;
import vn.jitsu.bookingservice.application.usecase.claimassignment.ClaimAssignmentImpl;
import vn.jitsu.bookingservice.application.usecase.cleanticket.CleanTicketImpl;
import vn.jitsu.bookingservice.application.usecase.getsession.GetSessionImpl;
import vn.jitsu.bookingservice.application.usecase.getticket.GetTicketImpl;
import vn.jitsu.bookingservice.application.usecase.managesession.ManageSessionImpl;
import vn.jitsu.bookingservice.application.usecase.manageticket.ManageTicketImpl;
import vn.jitsu.bookingservice.application.usecase.overridebookticket.OverrideBookTicketImpl;
import vn.jitsu.bookingservice.application.usecase.overrideclaimassignment.OverrideClaimAssignmentImpl;
import vn.jitsu.bookingservice.infrastructure.adapter.inbound.job.CleanTicketJob;
import vn.jitsu.bookingservice.infrastructure.adapter.inbound.servlet.AssignmentServlet;
import vn.jitsu.bookingservice.infrastructure.adapter.inbound.servlet.SessionServlet;
import vn.jitsu.bookingservice.infrastructure.adapter.inbound.servlet.TicketServlet;
import vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.AssignmentJdbcAdapter;
import vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.BookingSessionJdbcAdapter;
import vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.DriverJdbcAdapter;
import vn.jitsu.bookingservice.infrastructure.adapter.outbound.jdbc.TicketJdbcAdapter;
import vn.jitsu.bookingservice.infrastructure.adapter.outbound.redis.RedisLockAdapter;
import vn.jitsu.bookingservice.infrastructure.database.DatasourceFactory;
import vn.jitsu.bookingservice.infrastructure.database.ProxyDatasource;
import vn.jitsu.bookingservice.infrastructure.database.TransactionManager;

import javax.sql.DataSource;

public class AppFactory implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(AppFactory.class);
    private final DataSource dataSource = DatasourceFactory.create();

    private final ProxyDatasource proxyDatasource = new ProxyDatasource(dataSource);
    private final TransactionManager transactionManager = new TransactionManager(proxyDatasource);

    private final JedisPool jedisPool = RedisConfig.create();

    private final AssignmentRepository assignmentRepo = new AssignmentJdbcAdapter(proxyDatasource);
    private final BookingSessionRepository bookingRepo = new BookingSessionJdbcAdapter(proxyDatasource);
    private final TicketRepository ticketRepo = new TicketJdbcAdapter(proxyDatasource);
    private final DriverRepository driverRepo = new DriverJdbcAdapter();
    private final LockRepository lockRepo = new RedisLockAdapter(jedisPool);

    public ClaimAssignmentUC claimAssignmentUC() {
        return new ClaimAssignmentImpl(
                assignmentRepo,
                ticketRepo,
                lockRepo
        );
    }
    public BookTicketUC bookTicketUC() {
        return new BookTicketImpl(ticketRepo, bookingRepo, lockRepo);
    }


    public GetSessionUC getSessionUC() {
        return new GetSessionImpl(bookingRepo);
    }

    public GetTicketUC getTicketUC() {
        return new GetTicketImpl(ticketRepo);
    }

    public ManageSessionUC manageSessionUC() {
        return new ManageSessionImpl(bookingRepo);
    }

    public ManageTicketUC manageTicketUC() {
        return new ManageTicketImpl(ticketRepo, bookingRepo);
    }

    public OverrideBookTicketUC overrideBookTicketUC() {
        return new OverrideBookTicketImpl(ticketRepo, driverRepo, assignmentRepo, lockRepo);
    }

    public OverrideClaimAssignmentUC overrideClaimAssignmentUC() {
        return new OverrideClaimAssignmentImpl(assignmentRepo, ticketRepo, driverRepo, lockRepo);
    }

    public CleanTicketUC cleanTicketUC() {
        return new CleanTicketImpl(bookingRepo, ticketRepo);
    }

    private final TicketFacade ticketFacade = new TicketFacade(
            transactionManager, bookTicketUC(), getTicketUC(), manageTicketUC(), overrideBookTicketUC(), cleanTicketUC()
    );

    private final SessionFacade sessionFacade = new SessionFacade(
            transactionManager, getSessionUC(), manageSessionUC()
    );

    private final AssignmentFacade assignmentFacade = new AssignmentFacade(
            transactionManager, claimAssignmentUC(), overrideClaimAssignmentUC()
    );

    public SessionServlet sessionServlet() {
        return new SessionServlet(sessionFacade);
    }

    public TicketServlet ticketServlet() {
        return new TicketServlet(ticketFacade);
    }

    public AssignmentServlet assignmentServlet() {
        return new AssignmentServlet(assignmentFacade);
    }

    private final CleanTicketJob cleanTicketJob = new CleanTicketJob(ticketFacade);

    public AppFactory() {
        cleanTicketJob.start();
    }

    @Override
    public void close() {
        try { cleanTicketJob.stop(); } catch (Exception ignored) {}
        try { jedisPool.close(); } catch (Exception ignored) {}
        try {
            if (dataSource instanceof AutoCloseable ac) {
                log.warn("Closing datasource ...");
                ac.close();
            }
        } catch (Exception ignored) {}
    }
}
