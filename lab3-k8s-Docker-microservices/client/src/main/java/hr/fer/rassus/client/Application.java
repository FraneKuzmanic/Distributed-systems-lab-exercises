package hr.fer.rassus.client;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.logging.Logger;
import hr.fer.rassus.client.SensorImpl;

public class Application {

	private static final Logger LOGGER = Logger.getLogger(Application.class.getName());
	public static void main(String[] args) throws InterruptedException {
		try {
			SensorImpl sensor = new SensorImpl(new ServerSocket(0).getLocalPort());
			sensor.start();
		} catch (IOException | InterruptedException e) {
			LOGGER.severe("Pokretanje Senzora nije uspjelo: " + e.getMessage());
		}
	}
}
