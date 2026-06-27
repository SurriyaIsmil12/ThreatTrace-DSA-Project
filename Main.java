import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

 class ThreatTraceGUI {

    NetworkGraph network;
    JFrame frame;
    JComboBox<String> breachBox;
    JComboBox<String> targetBox;
    JTextArea outputArea;

    public ThreatTraceGUI() {
        setupNetwork();
        setupWindow();
    }

    void setupNetwork() {
        network = new NetworkGraph();

        network.addDevice(new Device("HRComputer", "HR", 5, 8));
        network.addDevice(new Device("FinancePC", "Finance", 7, 6));
        network.addDevice(new Device("ITServer", "IT", 8, 7));
        network.addDevice(new Device("AdminPC", "Admin", 6, 5));
        network.addDevice(new Device("DatabaseServer", "Database", 10, 9));

        network.addConnections("HRComputer", "ITServer", 2);
        network.addConnections("HRComputer", "FinancePC", 3);
        network.addConnections("ITServer", "DatabaseServer", 1);
        network.addConnections("FinancePC", "AdminPC", 5);
        network.addConnections("AdminPC", "DatabaseServer", 4);
    }

    // Build the window: dropdowns on top, output text area in the middle
    void setupWindow() {
        frame = new JFrame("ThreatTrace - Intrusion Analyzer");
        frame.setSize(600, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        // ---- Top panel: dropdowns + button ----
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout());

        // get device names to fill the dropdowns
        String[] deviceNames = new String[network.getSize()];
        for (int i = 0; i < network.getSize(); i++) {
            deviceNames[i] = network.list.get(i).getName();
        }

        breachBox = new JComboBox<>(deviceNames);
        targetBox = new JComboBox<>(deviceNames);

        topPanel.add(new JLabel("Breach point:"));
        topPanel.add(breachBox);
        topPanel.add(new JLabel("Target device:"));
        topPanel.add(targetBox);

        JButton analyzeButton = new JButton("Analyze");
        topPanel.add(analyzeButton);

        frame.add(topPanel, BorderLayout.NORTH);

        // ---- Center: output text area (read only) ----
        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        frame.add(scrollPane, BorderLayout.CENTER);

        // ---- What happens when the button is clicked ----
        analyzeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                runAnalysis();
            }
        });

        frame.setVisible(true);
    }

    // Runs Dijkstra + ThreatScorer, same logic as Main.java,
    // but prints the result into the text area instead of System.out
    void runAnalysis() {
        String breachPoint = (String) breachBox.getSelectedItem();
        String target = (String) targetBox.getSelectedItem();

        StringBuilder sb = new StringBuilder();

        Dijkstra dijkstra = new Dijkstra(network);
        int[] distances = dijkstra.findShortestPath(breachPoint);
        String path = dijkstra.getPath(breachPoint, target);

        sb.append("--- Intrusion Path ---\n");
        sb.append(path).append("\n\n");

        ThreatScorer scorer = new ThreatScorer(network);
        scorer.rankDevices(distances);

        sb.append("=============================\n");
        sb.append("   THREAT RANKING - DEVICES  \n");
        sb.append("=============================\n");

        int rank = 1;
        int[] top = scorer.extractMax();
        while (top != null) {
            Device device = network.list.get(top[1]);
            String level = top[0] >= 80 ? "CRITICAL" :
                    top[0] >= 60 ? "HIGH" :
                            top[0] >= 40 ? "MEDIUM" : "LOW";

            sb.append(String.format("%d. %-25s [%-8s Score: %d]%n",
                    rank++, device.getName(), level, top[0]));

            top = scorer.extractMax();
        }
        sb.append("=============================\n");

        outputArea.setText(sb.toString());
    }

    public static void main(String[] args) {
        new ThreatTraceGUI();
    }
}