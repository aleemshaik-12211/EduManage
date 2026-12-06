package com.edumanage;

import com.edumanage.util.CsvExportUtil;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class CsvExportUtilTest {

    @Test
    void escapesCommasQuotesAndFormulas() {
        assertEquals("\"Doe, John\"", CsvExportUtil.escape("Doe, John"));
        assertEquals("\"He said \"\"Hi\"\"\"", CsvExportUtil.escape("He said \"Hi\""));
        assertEquals("'=CMD()", CsvExportUtil.escape("=CMD()"));
        assertEquals("", CsvExportUtil.escape(null));
    }

    @Test
    void formatsCsvRowWithCrlf() {
        String row = CsvExportUtil.toCsvRow(Arrays.asList("EDU-001", "Aarav", 92.5));
        assertEquals("EDU-001,Aarav,92.5\r\n", row);
    }
}
