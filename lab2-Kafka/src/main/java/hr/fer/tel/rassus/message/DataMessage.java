package hr.fer.tel.rassus.message;

import hr.fer.tel.rassus.models.Vector;

import java.io.Serial;
import java.util.Locale;

public class DataMessage extends Message {

    @Serial
    private static final long serialVersionUID = 769634279608093284L;

    private final double data;

    public DataMessage(int senderId, long scalarTimestamp, Vector vectorTimestamp, double data) {
        super(senderId, MessageType.DATA, scalarTimestamp, vectorTimestamp);
        this.data = data;
    }

    public double getData() {
        return data;
    }

    @Override
    public String toString() {
        long seconds = getScalarTimestamp() / 1000;
        return String.format(Locale.US,
                "%d: %7.1f, %d, %s",
                getSenderId(), data, seconds, getVectorTimestamp());
    }

}
