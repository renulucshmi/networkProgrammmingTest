package server.rmi;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.ConcurrentHashMap;
import server.Models.Student;
import server.PollManager;

/**
 * RMI Server manager - handles RMI registry and service binding.
 */
public class RMIServerManager {
    
    private static final int RMI_PORT = 1099; // Default RMI registry port
    private static final String SERVICE_NAME = "PollAdminService";
    
    private Registry registry;
    private PollAdminServiceImpl service;
    
    /**
     * Start the RMI service.
     */
    public void startRMIService(PollManager pollManager, 
                               ConcurrentHashMap<String, Student> students,
                               int tcpPort,
                               int httpPort) throws Exception {
        
        try {
            // Create RMI registry on default port
            registry = LocateRegistry.createRegistry(RMI_PORT);
            System.out.println("[RMI] Registry created on port " + RMI_PORT);
            
        } catch (Exception e) {
            // Registry might already exist, try to get it
            registry = LocateRegistry.getRegistry(RMI_PORT);
            System.out.println("[RMI] Using existing registry on port " + RMI_PORT);
        }
        
        // Create and bind service
        service = new PollAdminServiceImpl(pollManager, students, tcpPort, httpPort);
        String url = "rmi://localhost:" + RMI_PORT + "/" + SERVICE_NAME;
        Naming.rebind(url, service);
        
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║   RMI Administration Service Started                     ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("[RMI] Service bound to: " + url);
        System.out.println("[RMI] Remote administration is now available");
        System.out.println("[RMI] Use AdminClient to connect remotely\n");
    }
    
    /**
     * Stop the RMI service.
     */
    public void stopRMIService() {
        try {
            if (service != null) {
                String url = "rmi://localhost:" + RMI_PORT + "/" + SERVICE_NAME;
                Naming.unbind(url);
                System.out.println("[RMI] Service unbound");
            }
        } catch (Exception e) {
            System.err.println("[RMI] Error stopping service: " + e.getMessage());
        }
    }
    
    /**
     * Get RMI registry port.
     */
    public static int getRMIPort() {
        return RMI_PORT;
    }
    
    /**
     * Get service name.
     */
    public static String getServiceName() {
        return SERVICE_NAME;
    }
}
