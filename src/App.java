import java.io.File;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

import servlets.server;

public class App {
	public static void main(String [] args) throws LifecycleException {

		Tomcat tomcat = new Tomcat(); // tomcat server object
		tomcat.setPort(8383); // set port for tomcat
		tomcat.getConnector(); // create HTTP connection with port number
		
		// Add base url for the server
		Context ctx = tomcat.addWebapp("", new File("./").getAbsolutePath() );

		// Add Servlet
		tomcat.addServlet(ctx, "server", new server() );
		// Add Url Pattern to the Servlet
		ctx.addServletMappingDecoded("/handler/*", "server");

		tomcat.start();

		System.out.println("Tomcat server started on http://localhost:8383");

		// Blocks the main thread and keeps Tomcat running
		tomcat.getServer().await();
	}
}
