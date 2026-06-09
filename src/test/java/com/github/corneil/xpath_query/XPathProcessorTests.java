package com.github.corneil.xpath_query;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;


import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class XPathProcessorTests {
    @Test
    public void testXPathProcessor() throws Exception {
        var input = new File("src/test/resources/sap-dictionary.xml");
        var xpathQuery = "distinct-values(//field/@dataType)";
        var output = new ByteArrayOutputStream();
        var processor = new XPathProcessor("text", false);
        try (var pout = new PrintStream(output)) {
            processor.evaluateXPath(xpathQuery, List.of(input), "", pout);
        }
        var text = Arrays.stream(output.toString(StandardCharsets.UTF_8).split("\n")).toList();
        System.out.printf("Output:%s\n", text);
        var unique = new HashSet<String>(text);
        assertEquals(unique.size(), text.size(), "Expected unique text");
        assertFalse(text.isEmpty(), "Expected output text");
    }
}
