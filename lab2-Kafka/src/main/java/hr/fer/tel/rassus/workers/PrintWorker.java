package hr.fer.tel.rassus.workers;

import hr.fer.tel.rassus.message.DataMessage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class PrintWorker implements Runnable {

    private static int invokedCounter;

    private final Collection<DataMessage> tempMessages;
    private final Collection<DataMessage> scalarTimestampSorted;
    private final Collection<DataMessage> vectorTimestampSorted;

    public PrintWorker(Collection<DataMessage> tempMessages, Collection<DataMessage> scalarTimestampSorted, Collection<DataMessage> vectorTimestampSorted) {
        this.tempMessages = tempMessages;
        this.scalarTimestampSorted = scalarTimestampSorted;
        this.vectorTimestampSorted = vectorTimestampSorted;
    }

    @Override
    public void run() {
        //brojac poziva
        invokedCounter++;

        //kopiraj poruke za ispis
        List<DataMessage> copied = new ArrayList<>(tempMessages);
        // Isprazni privremeno pohranjene poruke
        tempMessages.clear();

        // Pripremi StringBuilder za ispis
        StringBuilder sb = new StringBuilder();
        sb.append("-------------------------------------\n");
        sb.append("BrojaÄ� ispisa: ").append(invokedCounter);

        sb.append("\n\n");

        //prosjecna vrijednost
        double avg = copied.stream().mapToDouble(DataMessage::getData).sum() / copied.size();
        sb.append("ProsjeÄ�na vrijednost mjerenja: ").append(avg);

        sb.append("\n\n");

        //ispis poruka sortiranih prema skalarnim vremenima
        sb.append("Sortirano prema skalarnim vremenima:\n");
        sb.append("sensor id: NO2, scalar, vector\n");
        copied.sort(Comparator.comparingLong(DataMessage::getScalarTimestamp));
        copied.forEach(m -> sb.append(m).append("\n"));
        scalarTimestampSorted.addAll(copied);

        sb.append("\n\n");

        //ispis poruka sortiranih prema vektorskim vremenima
        sb.append("Sortirano prema vektorskim vremenima:\n");
        sb.append("sensor id: NO2, scalar, vector\n");
        copied.sort(Comparator.comparing(DataMessage::getVectorTimestamp));
        copied.forEach(m -> sb.append(m).append("\n"));
        vectorTimestampSorted.addAll(copied);

        sb.append("-------------------------------------\n");
        System.out.println(sb);
    }
}
