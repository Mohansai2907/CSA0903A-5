import java.io.*;
import java.nio.file.*;

public class DamagedFileTest {
    public static void main(String[] args) throws IOException {
        Path file = Paths.get("damaged_passes.csv");
        Files.writeString(file,
                "P2001,192311001,Arun,12,4500\n" +
                "P2002,192311002,Divya,7,notANumber\n" +
                "P2003,192311003\n" +
                "\n");

        try (BufferedReader br = Files.newBufferedReader(file)) {
            String line;
            int row = 0;
            while ((line = br.readLine()) != null) {
                row++;
                if (line.isBlank()) {
                    System.out.println("Line " + row + ": empty line skipped");
                    continue;
                }
                String[] p = line.split(",", -1);
                if (p.length != 5) {
                    System.out.println("Line " + row + ": wrong field count");
                    continue;
                }
                try {
                    Integer.parseInt(p[3]);
                    Double.parseDouble(p[4]);
                    System.out.println("Line " + row + ": valid record");
                } catch (NumberFormatException e) {
                    System.out.println("Line " + row + ": invalid number");
                }
            }
        }
    }
}
