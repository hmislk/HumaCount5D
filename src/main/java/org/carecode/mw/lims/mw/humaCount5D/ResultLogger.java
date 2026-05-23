package org.carecode.mw.lims.mw.humaCount5D;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.carecode.lims.libraries.ResultsRecord;

public class ResultLogger {

    private static final Logger logger = LogManager.getLogger(ResultLogger.class);
    private static final String LOG_DIR = "middlewere_logs/humacount_5D_logs/result_logs";
    private static final SimpleDateFormat DATE_FORMAT      = new SimpleDateFormat("yyyy.MM.dd");
    private static final SimpleDateFormat TIMESTAMP_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private static final String ROW_SEP  = "+------------------+------------+-------------+-----------------------+";
    private static final String COL_HDR  = "| %-16s | %-10s | %-11s | %-21s |";

    public static void logResults(List<ResultsRecord> records) {
        if (records == null || records.isEmpty()) {
            return;
        }

        try {
            Files.createDirectories(Paths.get(LOG_DIR));

            String date     = DATE_FORMAT.format(new Date());
            String filePath = LOG_DIR + "/humacount_5D_" + date + ".txt";
            boolean isNew   = !Files.exists(Paths.get(filePath));

            try (PrintWriter w = new PrintWriter(new FileWriter(filePath, true))) {

                if (isNew) {
                    String title = "[Result - " + date + "]";
                    String titleLine = String.format("| %-67s |", centerText(title, 67));
                    String topBorder = "+" + "-".repeat(69) + "+";
                    w.println(topBorder);
                    w.println(titleLine);
                    w.println(topBorder);
                    w.println(ROW_SEP);
                    w.println(String.format(COL_HDR, "Sample ID", "Test Code", "Result", "Sample Send At"));
                    w.println(ROW_SEP);
                }

                String sendAt = TIMESTAMP_FORMAT.format(new Date());
                for (ResultsRecord record : records) {
                    w.println(String.format(COL_HDR,
                            record.getSampleId(),
                            record.getTestCode(),
                            record.getResultValueString(),
                            sendAt));
                    w.println(ROW_SEP);
                }
            }

        } catch (IOException e) {
            logger.error("Failed to write result log", e);
        }
    }

    private static String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text + " ".repeat(width - text.length() - padding);
    }
}
