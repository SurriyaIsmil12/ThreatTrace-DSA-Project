import java.util.ArrayList;

public class ThreatScorer {

    NetworkGraph graph;

    ThreatScorer(NetworkGraph graph) {
        this.graph = graph;
    }

    // Calculate threat score for a single device
    int calculateScore(Device device, int distanceFromBreach) {
        int sensitivity = device.getSensitivityLevel();
        int vulnerability = device.getVulnerabilityScore();

        // closer to breach = higher threat
        int proximityScore = 100 - (distanceFromBreach * 10);
        if (proximityScore < 0) proximityScore = 0;

        // final score formula
        return (sensitivity * 4) + (vulnerability * 4) + (proximityScore * 2);
    }

    // Max-Heap implementation
    ArrayList<int[]> heap = new ArrayList<>();
    // int[] = [threatScore, deviceIndex]

    void insert(int score, int deviceIndex) {
        heap.add(new int[]{score, deviceIndex});
        heapifyUp(heap.size() - 1);
    }

    int[] extractMax() {
        if (heap.isEmpty()) return null;

        // swap first and last
        int[] max = heap.get(0);
        heap.set(0, heap.get(heap.size() - 1));
        heap.remove(heap.size() - 1);

        // fix heap
        if (!heap.isEmpty()) heapifyDown(0);

        return max;
    }

    void heapifyUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap.get(i)[0] > heap.get(parent)[0]) {
                // swap
                int[] temp = heap.get(i);
                heap.set(i, heap.get(parent));
                heap.set(parent, temp);
                i = parent;
            } else {
                break;
            }
        }
    }

    void heapifyDown(int i) {
        int size = heap.size();
        while (true) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            int largest = i;

            if (left < size && heap.get(left)[0] > heap.get(largest)[0]) {
                largest = left;
            }
            if (right < size && heap.get(right)[0] > heap.get(largest)[0]) {
                largest = right;
            }

            if (largest != i) {
                int[] temp = heap.get(i);
                heap.set(i, heap.get(largest));
                heap.set(largest, temp);
                i = largest;
            } else {
                break;
            }
        }
    }

    // Score and rank all devices on intrusion path
    void rankDevices(int[] distances) {
        for (int i = 0; i < graph.getSize(); i++) {
            if (distances[i] != Integer.MAX_VALUE) {
                Device device = graph.list.get(i);
                int score = calculateScore(device, distances[i]);
                insert(score, i);
            }
        }
    }

    // Print ranked list
    void printRanking() {
        System.out.println("\n=============================");
        System.out.println("   THREAT RANKING — DEVICES  ");
        System.out.println("=============================");

        int rank = 1;
        while (!heap.isEmpty()) {
            int[] top = extractMax();
            Device device = graph.list.get(top[1]);
            String level = top[0] >= 80 ? "CRITICAL" :
                    top[0] >= 60 ? "HIGH" :
                            top[0] >= 40 ? "MEDIUM" : "LOW";

            System.out.printf("%d. %-25s [%-8s Score: %d]%n",
                    rank++, device.getName(), level, top[0]);
        }
        System.out.println("=============================");
    }
}