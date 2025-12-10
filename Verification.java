package src;

import java.io.FileWriter;
import java.util.ArrayList;

public class Verification {

    public static void main(String[] args) {
        double[] arrivalRates = {0.40, 0.60, 0.88, 1.0, 1.5, 2.0};
        double[] serviceRates = {0.40, 0.60, 0.88, 1.0, 1.5, 2.0};
        int[] queueSizes = {2, 4, 5, 7, 10, 12};

        double simulationTime = 1000.0;
        int processCount = 3;
        int numDevices = 3;
        String distributionType = "exp";

        try (FileWriter csv = new FileWriter("verification_results.csv")) {

            int testNum = 1;

            //Вплив λc
            csv.write("=== Вплив λc ===\n");
            csv.write("Test,λc,λp,Q,Dist,Created,Processed,Failures,Fail Prob,Mean Queue,Utilization\n");

            for (double arrival : arrivalRates) {
                runTest(csv, testNum++, arrival, 0.60, 5, distributionType, simulationTime, processCount, numDevices);
            }

            //Вплив λp
            csv.write("\n=== Вплив λp ===\n");
            csv.write("Test,λc,λp,Q,Dist,Created,Processed,Failures,Fail Prob,Mean Queue,Utilization\n");

            for (double service : serviceRates) {
                runTest(csv, testNum++, 0.60, service, 5, distributionType, simulationTime, processCount, numDevices);
            }

            // Вплив Q
            csv.write("\n=== Вплив Q ===\n");
            csv.write("Test,λc,λp,Q,Dist,Created,Processed,Failures,Fail Prob,Mean Queue,Utilization\n");

            for (int qSize : queueSizes) {
                runTest(csv, testNum++, 0.60, 0.60, qSize, distributionType, simulationTime, processCount, numDevices);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void runTest(FileWriter csv, int testNum, double arrival, double service,
                                int qSize, String dist, double simulationTime,
                                int processCount, int numDevices) throws Exception {


        Create c = new Create(arrival);
        c.setName("CREATOR");
        c.setDistribution(dist);

        ArrayList<Element> list = new ArrayList<>();
        list.add(c);

        Process firstProc = null;
        Process prev = null;

        for (int i = 0; i < processCount; i++) {

            Process p = new Process(service, numDevices);
            p.setName("PROCESSOR" + (i + 1));
            p.setMaxQueue(qSize);
            p.setDistribution(dist);

            if (i == 0) {
                firstProc = p;
                Process.setFirstProcess(firstProc);
                c.setNextElement(firstProc);
            }

            if (prev != null) {
                prev.setNextElement(p);
            }

            list.add(p);
            prev = p;
        }


        Model model = new Model(list);
        model.simulate(simulationTime);

        int created = c.getQuantity();
        int processed = prev.getQuantity(); // останній Process у ланцюзі

        int totalFailures = 0;
        double totalMeanQueue = 0;
        double totalUtilization = 0;
        int procCount = 0;

        for (Element e : list) {
            if (e instanceof Process) {
                Process p = (Process) e;
                totalFailures += p.getFailure();
                totalMeanQueue += p.getMeanQueue() / simulationTime;
                totalUtilization += p.getDeviceUtilization(simulationTime);
                procCount++;
            }
        }

        double avgUtilization = totalUtilization / procCount;
        double failProb = (double) totalFailures / Math.max(1, created) * 100;

        csv.write(
                testNum + "," +
                        arrival + "," +
                        service + "," +
                        qSize + "," +
                        dist + "," +
                        created + "," +
                        processed + "," +
                        totalFailures + "," +
                        failProb + "," +
                        totalMeanQueue + "," +
                        avgUtilization + "\n"
        );
    }
}
