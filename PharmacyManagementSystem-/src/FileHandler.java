import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileHandler {
    private static final String DATA_DIR = "data";
    private static final String MEDICINE_FILE = DATA_DIR + File.separator + "medicines.txt";
    private static final String SALES_FILE = DATA_DIR + File.separator + "sales.txt";

    public static void ensureStorageExists() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try {
            File medFile = new File(MEDICINE_FILE);
            if (!medFile.exists()) {
                medFile.createNewFile();
                List<Medicine> sample = new ArrayList<>();
                sample.add(new Medicine("MED-101", "Napa Extend 665mg", "Tablet", 2.00, 250, "2027-11-30"));
                sample.add(new Medicine("MED-102", "Seclo 20mg", "Capsule", 6.00, 180, "2027-08-15"));
                sample.add(new Medicine("MED-103", "Monas 10mg", "Tablet", 16.00, 90, "2027-05-20"));
                sample.add(new Medicine("MED-104", "Azithrocin 500mg", "Tablet", 35.00, 45, "2026-12-25"));
                sample.add(new Medicine("MED-105", "Tuska Syrup 100ml", "Syrup", 85.00, 8, "2027-03-10"));
                saveMedicines(sample);
            }
            File salesFile = new File(SALES_FILE);
            if (!salesFile.exists()) {
                salesFile.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Medicine> loadMedicines() {
        ensureStorageExists();
        List<Medicine> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(MEDICINE_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Medicine m = Medicine.fromFileString(line);
                    if (m != null) list.add(m);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveMedicines(List<Medicine> medicines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(MEDICINE_FILE))) {
            for (Medicine m : medicines) {
                bw.write(m.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void appendSaleRecord(String record) {
        ensureStorageExists();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SALES_FILE, true))) {
            bw.write(record);
            bw.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<String> loadSalesHistory() {
        ensureStorageExists();
        List<String> records = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(SALES_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    records.add(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return records;
    }
}
