import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportManager {

    // Append the report content into a single Farm_Report.txt file in the same folder
    public static void appendReport(String filename, String content) {
        try {
            Path file = Paths.get(filename);
            String header = "Report generated: " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "\n";
            String toWrite = header + content + "\n";
            Files.write(file, toWrite.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            System.out.println("\n✅ Report saved to: " + file.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error saving report: " + e.getMessage());
        }
    }
}
