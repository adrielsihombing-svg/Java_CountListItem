package Study_case02;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class shopping {
    public static void main(String[] args) {
        Map<String, List<String>> shoppingList = new HashMap<>();

        URL url = shopping.class.getResource("barang.csv");
        if (url == null) {
            System.out.println("File barang.csv tidak ada di folder yang sama dengan class!");
            return;
        }
        File file = new File(url.getPath().replace("%20", " "));

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String baris;

            while ((baris = br.readLine()) != null) {

                String[] kolom = baris.split(",");
                String namaPelanggan = kolom[0].trim();
                if (!shoppingList.containsKey(namaPelanggan)) {
                    shoppingList.put(namaPelanggan, new ArrayList<>());
                }
                for (int i = 1; i < kolom.length; i++) {
                    shoppingList.get(namaPelanggan).add(kolom[i].trim());
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File tidak ditemukan: " + e.getMessage());
            return;
        } catch (IOException e) {
            System.out.println("Gagal membaca file: " + e.getMessage());
            return;
        }

        // -------------------------------
        Map<String, String> listItemPelanggan = new HashMap<>();
        Map<String, Integer> Frequensi = new HashMap<>();
        List<String> itemTerbanyak = new ArrayList<>();
        List<String> uniqueItem = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry : shoppingList.entrySet()) {
            String pelanggan = entry.getKey();
            List<String> items = entry.getValue();
            HashMap<String, count> idxList = new HashMap<>();

            for (String item : items) {
                if (listItemPelanggan.get(pelanggan) == null || !listItemPelanggan.get(pelanggan).contains(item)) {
                    listItemPelanggan.merge(pelanggan, item, (oldValue, newValue) -> oldValue + "," + newValue);
                } 
                else if (listItemPelanggan.get(pelanggan).contains(item)) {
                    String[] itemSplit = listItemPelanggan.get(pelanggan).split(",");
                    int index = Arrays.asList(itemSplit).indexOf(item);
                    System.out.println("index " + index);

                    if(idxList.get(item) == null) {
                        idxList.put(item, new count());
                        idxList.get(item).increment();
                    } else {
                        idxList.get(item).increment();
                    }

                    StringBuilder newValue = new StringBuilder();
                    for (int i=0; i<itemSplit.length; i++) {
                        if (itemSplit[i].contains(item) && i < itemSplit.length-1) {
                            newValue.append(item).append("(").append(idxList.get(item).count).append("),");
                        }
                        else if(itemSplit[i].contains(item) && i == itemSplit.length-1) {
                            newValue.append(item).append("(").append(idxList.get(item).count).append("x)");
                        }
                        else if(i < itemSplit.length-1 && !itemSplit[i].contains(item)) {
                            newValue.append(itemSplit[i]).append(","); 
                        }
                        else if(i == itemSplit.length-1 && !itemSplit[i].contains(item)) {
                            newValue.append(itemSplit[i]);
                        }
                    }
                    listItemPelanggan.put(pelanggan, newValue.toString());
                }

                if (Frequensi.containsKey(item)) {
                    Frequensi.put(item, Frequensi.get(item) + 1);
                } else {
                    Frequensi.put(item, 1);
                }

                if (!uniqueItem.contains(item)) {
                    uniqueItem.add(item);
                }
            }
        }

        System.out.println();
        int frekuensiItem = Collections.max(Frequensi.values());
        for (Entry<String, Integer> freq : Frequensi.entrySet()) {
            if (freq.getValue() == frekuensiItem) {
                itemTerbanyak.add(freq.getKey());
            }
        }

        Set<Map.Entry<String, String>> dataItemPelanggan = listItemPelanggan.entrySet();
        Iterator<Map.Entry<String, String>> dataItem = dataItemPelanggan.iterator();
        System.out.println();
        System.out.println("Produk per Pelanggan: ");
        while (dataItem.hasNext()) {
            Map.Entry<String, String> data = dataItem.next();

            System.out.println(data.getKey() + " => [" + data.getValue() + "]");
        }

        System.out.println();
        System.out.println("Semua Produk Unik:");
        System.out.println(uniqueItem);

        System.out.println();
        Set<Map.Entry<String, Integer>> FreValue = Frequensi.entrySet();
        Iterator<Map.Entry<String, Integer>> Freq = FreValue.iterator();
        while (Freq.hasNext()) {
            Map.Entry<String, Integer> data = Freq.next();
            System.out.println(data.getKey() + " => " + data.getValue());
        }

        System.out.println();
        System.out.println("Produk Terlaris:");
        System.out.println(itemTerbanyak);

        // data di ubah ke file hasil text
        String root = System.getProperty("user.dir");
        String packagePath = shopping.class.getPackageName().replace(".", File.separator);
        File folderTujuan = new File(root + File.separator + File.separator + packagePath);
        File fileOutput = new File(folderTujuan, "hasil.txt");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileOutput, true))) {

            bw.write("==================== Hasil Laporan ==================");
            bw.newLine();

            String waktu = LocalDateTime.now().format(fmt);
            bw.write("\nUpdate last time at - [" + waktu + "]");
            bw.newLine();

            bw.write("\nProduk per Pelanggan:");
            bw.newLine();
            for (Map.Entry<String, String> data : listItemPelanggan.entrySet()) {
                bw.write(data.getKey() + " => [" + data.getValue() + "]");
                bw.newLine();
            }

            bw.write("\nSemua Produk Unik:");
            bw.newLine();
            for (String item : uniqueItem) {
                bw.write(item);
                bw.newLine();
            }

            bw.write("\nFrekuensi Produk:");
            bw.newLine();
            for (Map.Entry<String, Integer> data : Frequensi.entrySet()) {
                bw.write(data.getKey() + " => " + data.getValue());
                bw.newLine();
            }

            bw.write("\nProduk Terlaris:");
            bw.newLine();
            for (String item : itemTerbanyak) {
                bw.write(item);
                bw.newLine();
            }
            bw.write("\n====================================================\n");

            System.out.println("\nHasil disimpan ke: hasil.txt");
            System.out.println("\nCEK FILE KAMU DI SINI -> " + fileOutput.getAbsolutePath());
        } catch (IOException e) {

            System.out.println("\nGagal menulis ke file: " + e.getMessage());
        }
    }
}
