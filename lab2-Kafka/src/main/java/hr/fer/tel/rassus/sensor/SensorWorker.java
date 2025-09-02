package hr.fer.tel.rassus.sensor;

import hr.fer.tel.rassus.clock.ConcurrentEmulatedSystemClock;
import hr.fer.tel.rassus.clock.EmulatedSystemClock;
import hr.fer.tel.rassus.clock.SimpleSimulatedDatagramSocket;
import hr.fer.tel.rassus.message.DataMessage;
import hr.fer.tel.rassus.message.Message;
import hr.fer.tel.rassus.models.Pair;
import hr.fer.tel.rassus.models.Vector;
import hr.fer.tel.rassus.utils.PacketUtils;
import hr.fer.tel.rassus.workers.PrintWorker;
import hr.fer.tel.rassus.workers.ReceiveWorker;
import hr.fer.tel.rassus.workers.SendWorker;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static hr.fer.tel.rassus.utils.ConfigProperties.AVERAGE_DELAY;
import static hr.fer.tel.rassus.utils.ConfigProperties.LOSS_RATE;

public class SensorWorker implements Runnable{

    private static final Logger logger = LogManager.getLogger(SensorWorker.class);
    private final Sensor sensor;
    private final AtomicBoolean running;
    private final Collection<Sensor> neighbourSensors;
    private final Collection<DataMessage> tempMessages;
    private final Collection<DataMessage> scalarTimestampSorted;
    private final Collection<DataMessage> vectorTimestampSorted;
    private DatagramSocket socket;
    private ConcurrentEmulatedSystemClock clock;
    private ScheduledExecutorService scheduledExecutorService;
    private Vector vectorTimestamp;
    private BlockingQueue<DatagramPacket> sendQueue;
    private Map<Integer, Pair<DatagramPacket, Long>> unacknowledged;
    private List<Double> readings;

    public SensorWorker(Sensor sensor, AtomicBoolean running, Collection<Sensor> neighbourSensors, Collection<DataMessage> tempMessages, Collection<DataMessage> scalarTimestampSorted, Collection<DataMessage> vectorTimestampSorted) {
        this.sensor = sensor;
        this.running = running;
        this.neighbourSensors = neighbourSensors;
        this.tempMessages = tempMessages;
        this.scalarTimestampSorted = scalarTimestampSorted;
        this.vectorTimestampSorted = vectorTimestampSorted;
    }

    @Override
    public void run() {
        try {
            startup();
            loop();
        } catch (Exception e) {
            logger.log(Level.FATAL, e);
        } finally {
            scheduledExecutorService.shutdown();
            socket.close();
        }
    }

    private void startup() throws IOException {
        logger.info("Starting...");
        socket = new SimpleSimulatedDatagramSocket(sensor.getPort(), LOSS_RATE, AVERAGE_DELAY, running);
        socket.setSoTimeout(10);
        clock = new ConcurrentEmulatedSystemClock(new EmulatedSystemClock());

        //dodavanje id od susjednih cvoroca u vektor
        Collection<Integer> ids = new ArrayList<>();
        neighbourSensors.forEach(m -> ids.add(m.getId()));
        ids.add(sensor.getId());
        //inicijalizacija vremenskog vektora
        vectorTimestamp = new Vector(ids.stream().mapToInt(i -> i).toArray());

        sendQueue = new LinkedBlockingQueue<>();  //red za slanje
        unacknowledged = new ConcurrentHashMap<>();  //poslani ali nisu potvrdeni
        scheduledExecutorService = Executors.newScheduledThreadPool(1); //planirano izvrsavanje

        extractNO2Readings();
        startWorkers();

    }

    private void loop() throws IOException, InterruptedException {
        // logger.info("Looping...");
        while (running.get()) {
            logger.info("Loop...");
            long start = System.currentTimeMillis();
            //uzmi mjerenje
            double no2data = getNO2data();
            //spremi mjerenje kao privremeni podatak
            tempMessages.add(new DataMessage(
                    sensor.getId(),
                    clock.currentTimeMillis(null),
                    vectorTimestamp.update(sensor.getId(), null, true), //povecaj za 1
                    no2data));
            //posalji mjerenje susjedima
            for (Sensor peer : neighbourSensors) {
                Message m = new DataMessage(
                        sensor.getId(),
                        clock.currentTimeMillis(null),
                        vectorTimestamp.update(sensor.getId(), null, true), //povecaj za 1
                        no2data);
                sendQueue.put(PacketUtils.createSendPacket(m, InetAddress.getByName(peer.getAddress()), peer.getPort()));
            }
            Thread.sleep(Math.max(0, 1000 - (System.currentTimeMillis() - start)));
        }
    }

    private void extractNO2Readings() throws IOException {
        readings = new ArrayList<>();
        try (InputStream is = SensorWorker.class.getClassLoader().getResourceAsStream("mjerenja.csv");
             BufferedReader br = new BufferedReader(new InputStreamReader(Objects.requireNonNull(is)))) {
            String line;
            line = br.readLine();  //prekosci prvi red u csv dat
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                String no2 = parts[4];  //uzimam samo NO2 ako nema stavi 0
                if (no2.isEmpty()) {
                    no2 = "0";
                }
                readings.add(Double.parseDouble(no2));
            }
        }
    }

    private double getNO2data() {
        long brojAktivnihSekundi = TimeUnit.MILLISECONDS.toSeconds(clock.currentTimeMillis(null));
        int index = (int) (brojAktivnihSekundi % 100 + 1);
        return readings.get(index);
    }

    private void startWorkers() {
        Runnable rcvWorker = new ReceiveWorker(
                sensor.getId(), clock, vectorTimestamp, socket, running, sendQueue, unacknowledged, tempMessages);
        Runnable sendWorker = new SendWorker(socket, running, sendQueue, unacknowledged);
        Runnable printWorker = new PrintWorker(tempMessages, scalarTimestampSorted, vectorTimestampSorted);
        new Thread(rcvWorker).start();
        new Thread(sendWorker).start();
        scheduledExecutorService.scheduleAtFixedRate(printWorker, 5, 5, TimeUnit.SECONDS);  //periodicki ispisuj
        logger.info("Started workers!");
    }


}
