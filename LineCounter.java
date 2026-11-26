import java.io.*;

public class LineCounter {
    public static long countUnbuffered(String file) throws IOException {
        long lines = 0;
        try (FileInputStream in = new FileInputStream(file)) {
            int ch;
            while ((ch = in.read()) != -1)
                if (ch == '\n') lines++;
        }
        return lines;
    }

    public static long countBuffered(String file) throws IOException {
        long lines = 0;
        try (BufferedReader in = new BufferedReader(new FileReader(file))) {
            while (in.readLine() != null) lines++;
        }
        return lines;
    }

    public static void main(String[] args) throws IOException {
        String file = "passes.csv";
        System.out.println("Buffered line count: " + countBuffered(file));
        System.out.println("Unbuffered line count: " + countUnbuffered(file));
    }
}
