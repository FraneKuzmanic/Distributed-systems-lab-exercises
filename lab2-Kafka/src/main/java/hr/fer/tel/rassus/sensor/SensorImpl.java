package hr.fer.tel.rassus.sensor;

import hr.fer.tel.rassus.message.DataMessage;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Scanner;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import static hr.fer.tel.rassus.utils.ConfigProperties.CONSUMER_POLL_TIMEOUT;
import static hr.fer.tel.rassus.utils.ConfigProperties.consumerProperties;
import static hr.fer.tel.rassus.utils.ConfigProperties.producerProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SensorImpl {
    private static final Logger logger = LogManager.getLogger(SensorImpl.class);
    private static int id;
    private static int port;
    private static Sensor sensor;
    private static HashSet<Sensor> neighbourSensors;
    private static final AtomicBoolean running = new AtomicBoolean();
    private static final Collection<DataMessage> tempMessages = ConcurrentHashMap.newKeySet();
    private static final Collection<DataMessage> scalarTimestampSorted = new ConcurrentLinkedQueue<>();
    private static final Collection<DataMessage> vectorTimestampSorted = new ConcurrentLinkedQueue();


    public static void main(String[] args) {
        String address = "localhost";
        Scanner scanner = new Scanner(System.in);
        try {
            System.out.print("Enter id: ");
            id = Integer.parseInt(scanner.nextLine());
        } catch (Exception e) {
            logger.info("An error has occurred while reading the given id. " + e.getMessage());
        }
        try {
            System.out.print("Enter port: ");
            port = Integer.parseInt(scanner.nextLine());
        } catch (Exception e) {
            logger.info("An error has occurred while reading the given UDP port. " + e.getMessage());
        }

        System.out.println();
        sensor = new Sensor(id, address, port);
        try {
            Consumer<String, String> consumer = new KafkaConsumer<>(consumerProperties(String.valueOf(sensor.getId())));
            Producer<String, String> producer = new KafkaProducer<>(producerProperties());
            consumer.subscribe(Arrays.asList("Command", "Register"));
            //wait for start message
            waitForCommand(consumer, "Start", n -> running.set(true));

            //send register message
            logger.info("Sending register message...");
            producer.send(new ProducerRecord<>("Register", Sensor.toJson(sensor)));

            //find all neighbours
            logger.info("Processing registrations from other nodes...");
            try {
                Thread.sleep(1000); //wait for other sensors
            } catch (InterruptedException e) {
                logger.error("Interrupted", e);
            }
            neighbourSensors = new HashSet<>();
            while (true) {
                ConsumerRecords<String, String> records = consumer.poll(CONSUMER_POLL_TIMEOUT);
                if (records.isEmpty()) break; //if there are no new messages on topics, break
                for (ConsumerRecord<String, String> record : records) {
                    if (record.topic().equalsIgnoreCase("register")) {
                        Sensor otherSensor = Sensor.fromJson(record.value());
                        if (!sensor.equals(otherSensor)) { //avoid adding yourself to a list of neighbour sensors
                            neighbourSensors.add(otherSensor);
                        }
                    }
                }
                consumer.commitAsync();
            }
            logger.info("Found all neighbours!");

            for (Sensor sensorModel1 : neighbourSensors)
                System.out.println(sensorModel1.getId());

            new Thread(new SensorWorker(sensor, running, neighbourSensors,
                    tempMessages, scalarTimestampSorted, vectorTimestampSorted)).start();  //run sensorWorker on different thread

            waitForCommand(consumer, "Stop", n -> {
                running.set(false); // sensor stops working and we output all final readings
                try {
                    logger.info("Sleeping..");
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    logger.error("Interrupted", e);
                }
                //logger.info("Printing received sorted data:");
                StringBuilder sb = new StringBuilder();
                sb.append("Sortirano prema skalarnim vremenima:\n");
                sb.append("sensor id: NO2, scalar, vector\n");
                scalarTimestampSorted.forEach(m -> sb.append(m).append("\n"));
                sb.append("\n\n");
                sb.append("Sortirano prema vektorskim vremenima:\n");
                sb.append("sensor id: NO2, scalar, vector\n");
                vectorTimestampSorted.forEach(m -> sb.append(m).append("\n"));
                logger.info(sb.toString());
            });

        } catch (Exception e) {
            logger.error("Error in main", e);
        }
        logger.info("Sensor stopped successfully!");
    }

    private static void waitForCommand(
            Consumer<String, String> consumer,
            String command,
            java.util.function.Consumer<Void> action) {
        logger.info("Waiting for '{}' command...", command);
        boolean received = false;
        do {
            for (ConsumerRecord<String, String> record : consumer.poll(CONSUMER_POLL_TIMEOUT)) {
                if ("command".equalsIgnoreCase(record.topic())) {
                    if (command.equalsIgnoreCase(record.value())) {
                        logger.info("'{}' command received!", command);
                        action.accept(null);
                        received = true;
                        break;
                    }
                }
            }
            consumer.commitAsync();
        } while (!received);
    }
}
