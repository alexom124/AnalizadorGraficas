import org.jfree.chart.*;
import org.jfree.chart.plot.*;
import org.jfree.data.Range;
import org.jfree.data.time.*;
import javax.swing.*;
import java.io.*;
import java.time.*;
import java.time.format.*;
import java.util.*;

public class Main extends JFrame {
    private JButton btnLoad;
    private JTextArea txtArea;
    private JComboBox<String> comboInterval;
    private JTextField txtTolerance;
    private ImageIcon image;
    private JLabel labelimg;

    public Main() {
        super("Lector CSV");
        btnLoad = new JButton("Cargar archivo CSV");
        txtArea = new JTextArea(15, 40);
        txtArea.setEditable(false);
        txtTolerance = new JTextField("10", 5);
        comboInterval = new JComboBox<>(new String[]{"5", "10", "15", "30"}); //asignamos cadena del combo
        labelimg = new JLabel();



        btnLoad.addActionListener(e -> fileLoadCSV());

        JPanel panel = new JPanel();
        panel.add(btnLoad);
        panel.add(new JLabel("Intervalo (min):"));
        panel.add(comboInterval);
        panel.add(new JLabel("Tolerancia (%)"));
        panel.add(txtTolerance);
        panel.add(new JScrollPane(txtArea));
        panel.add(labelimg);

        this.setContentPane(panel);
        this.pack();
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }


    //Leer archivo
    private List<DataPoint> readCSV(File file) {
        List<DataPoint> list = new ArrayList<>();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 2) continue;

                LocalDateTime date = LocalDateTime.parse(parts[0].trim(), format);
                double value = Double.parseDouble(parts[1].trim());
                list.add(new DataPoint(date, value));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al leer archivo: " + ex.getMessage());
        }
        return list;
    }

    //Seleccionar archivo del fichero
    private void fileLoadCSV() {
        JFileChooser fileChooser = new JFileChooser();
        int choice = fileChooser.showOpenDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            List<DataPoint> data = readCSV(file);

            txtArea.setText("Archivo cargado: " + file.getName() + "\n");
            txtArea.append("Total de registros: " + data.size() + "\n");

            int interval = Integer.parseInt((String) comboInterval.getSelectedItem());
            List<DataPoint> grouped = groupedIntervals(data, interval);
            txtArea.append("Datos agrupados cada " + interval + " minutos: " + grouped.size() + " puntos\n");

            double tolerance = Double.parseDouble(txtTolerance.getText().trim()) / 100.0;


            boolean model = false;


            int windowSize = 30;
            for (int i = 0; i <= grouped.size() - windowSize; i++) {
              List<DataPoint> window = grouped.subList(i, i + windowSize);

            if (PatternDetector.firstModel(grouped, tolerance)) {
                txtArea.append("Se detecto el primer modelo\n");
                model = true;


            } else if (PatternDetector.secondModel(grouped, tolerance )) {
                txtArea.append("Se detecto el segundo modelo\n");
                model = true;
            } else if (PatternDetector.thirdModel(grouped, tolerance)) {
                txtArea.append("Se detecto el tercer modelo\n");
                model = true;
            } else {
                txtArea.append("No se detectó ningún modelo\n");
            }
            }


            showChart(grouped, tolerance);
        }
    }

    //agrupa por tiempo
    public List<DataPoint> groupedIntervals(List<DataPoint> data, int intervalMinutes) {
        List<DataPoint> result = new ArrayList<>();

        LocalDateTime start = data.get(0).getDateTime();
        LocalDateTime end = start.plusMinutes(intervalMinutes);

        double sum = 0;
        int count = 0;

        for (DataPoint point : data) {
            if (point.getDateTime().isBefore(end)) {
                sum += point.getValue();
                count++;
            } else {
                result.add(new DataPoint(start, sum / count));

                start = point.getDateTime();
                end = start.plusMinutes(intervalMinutes);
                sum = point.getValue();
                count = 1;

            }
        }
        if (count > 0) {
            result.add(new DataPoint(start, sum / count));
        }

        return result;
    }

//patternDetector

    private PatternType detectPattern(List<DataPoint> segment, double tolerance) {
        if (segment.size() < 2) return PatternType.UNKNOWN;

        double start = segment.get(0).getValue();
        double end = segment.get(segment.size() - 1).getValue();
        double diff = end - start;

        if (Math.abs(diff) <= tolerance) return PatternType.FLAT;
        else if (diff > tolerance) return PatternType.ASCENDING;
        else if (diff < -tolerance) return PatternType.DESCENDING;
        return PatternType.UNKNOWN;
    }


    enum PatternType {
        ASCENDING,
        DESCENDING,
        FLAT,
        UNKNOWN
    }




    private void showChart(List<DataPoint> datachart, double tolerance) {




        TimeSeries series = new TimeSeries("Valores agrupados");

        for (DataPoint dp : datachart) {
            series.add(new Minute(Date.from(dp.getDateTime().atZone(ZoneId.systemDefault()).toInstant())), dp.getValue());
        }

        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createTimeSeriesChart(
                "Gráfica de valores",
                "Fecha",
                "Valor",
                dataset,
                false,
                true,
                false);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseZoomable(true);
        chartPanel.addChartMouseListener(new ChartMouseListener() {
            @Override
            public void chartMouseClicked(ChartMouseEvent event) {
                // No necesitamos esto
            }

            @Override
            public void chartMouseMoved(ChartMouseEvent event) {
                // No necesitamos esto
            }
        });

        chartPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseReleased(java.awt.event.MouseEvent e) {
                XYPlot plot = (XYPlot) chart.getPlot();
                Range range = plot.getDomainAxis().getRange();
                long lower = (long) range.getLowerBound();
                long upper = (long) range.getUpperBound();

                // Filtrar los datos dentro del rango
                List<DataPoint> selected = new ArrayList<>();
                for (DataPoint dp : datachart) {
                    long millis = dp.getDateTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                    if (millis >= lower && millis <= upper) {
                        selected.add(dp);
                    }
                }

                // Evaluar los modelos con el fragmento seleccionado
                String message;
                if (PatternDetector.firstModel(selected, tolerance)) {
                    message = "El fragmento seleccionado coincide con el Primer Modelo.";
                } else if (PatternDetector.secondModel(selected, tolerance)) {
                    message = "El fragmento seleccionado coincide con el Segundo Modelo.";
                } else if (PatternDetector.thirdModel(selected, tolerance)) {
                    message = "El fragmento seleccionado coincide con el Tercer Modelo.";
                } else {
                    message = "El fragmento seleccionado no coincide con ninguno de los tres modelos.";
                }

                JOptionPane.showMessageDialog(chartPanel, message);
            }
        });


        JFrame chartFrame = new JFrame("Gráfica");
        chartFrame.setContentPane(chartPanel);
        chartFrame.pack();
        chartFrame.setVisible(true);
    }


    public static void main(String[] args) {
        new Main();
    }

}

