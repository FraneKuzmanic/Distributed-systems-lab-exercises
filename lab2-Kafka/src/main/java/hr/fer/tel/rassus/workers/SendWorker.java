package hr.fer.tel.rassus.workers;

import hr.fer.tel.rassus.message.Message;
import hr.fer.tel.rassus.models.Pair;
import hr.fer.tel.rassus.utils.ConfigProperties;
import hr.fer.tel.rassus.utils.PacketUtils;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketTimeoutException;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class SendWorker implements Runnable {

    private static final Logger logger = LogManager.getLogger(SendWorker.class);

    private final DatagramSocket socket;
    private final AtomicBoolean running;
    private final BlockingQueue<DatagramPacket> sendQueue;
    private final Map<Integer, Pair<DatagramPacket, Long>> unacknowledged;

    public SendWorker(
            DatagramSocket socket,
            AtomicBoolean running,
            BlockingQueue<DatagramPacket> sendQueue,
            Map<Integer, Pair<DatagramPacket, Long>> unacknowledged) {
        this.socket = socket;
        this.running = running;
        this.sendQueue = sendQueue;
        this.unacknowledged = unacknowledged;
    }

    @Override
    public void run() {
        while (running.get()) {
            try {
                //izvuci poruku iz sendQueue
                DatagramPacket sendPacket = sendQueue.poll(10, TimeUnit.MILLISECONDS);
                if (sendPacket != null) {
                    Message m = Message.deserialize(PacketUtils.dataFromDatagramPacket(sendPacket));
                    switch (m.getType()) {
                        case DATA -> {
                            // dodavanje poruke u nepotvrdene
                            unacknowledged.put(m.getMessageId(), new Pair<>(sendPacket, System.currentTimeMillis()));
                            socket.send(sendPacket);
                        }
                        //ako je potvrda samo salji
                        case ACK -> socket.send(sendPacket);
                        default -> throw new IllegalArgumentException(
                                "'%s' is invalid message type!".formatted(m.getType()));
                    }
                }
                // retransmisija nepotvrdenih
                for (Map.Entry<Integer, Pair<DatagramPacket, Long>> entry : unacknowledged.entrySet()) {
                    Pair<DatagramPacket, Long> pair = entry.getValue();
                    long currentTime = System.currentTimeMillis();
                    long sentTime = pair.getV2();
                    // 4 * AVERAGE_DELAY -> jeli proslo dovoljno vremena
                    if ((currentTime - sentTime) > 4 * ConfigProperties.AVERAGE_DELAY) {
                        socket.send(pair.getV1());
                        pair.setV2(currentTime);
                    }
                }
            } catch (SocketTimeoutException ignored) {
            }catch (Exception e) {
                logger.log(Level.FATAL, "", e);
                break;
            }
        }
    }

}
