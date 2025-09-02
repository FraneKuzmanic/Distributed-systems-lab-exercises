package hr.fer.tel.rassus.coordinator;

import hr.fer.tel.rassus.utils.ConfigProperties;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Scanner;

public class Coordinator {
    private static final Logger logger = LogManager.getLogger(Coordinator.class);

    public static void main(String[] args) {
        try (Producer<String, String> producer = new KafkaProducer<>(ConfigProperties.producerProperties());
             Scanner sc = new Scanner(System.in)) {

            System.out.print("Press ENTER to Start: ");
            sc.nextLine();
            logger.info("Starting the coordinator!");
            producer.send(new ProducerRecord<>("Command", "Start"));

            System.out.print("Press ENTER to Stop: ");
            sc.nextLine();
            logger.info("Stopping the coordinator!");
            producer.send(new ProducerRecord<>("Command", "Stop"));

            logger.info("Exiting...");
        }
    }
}
