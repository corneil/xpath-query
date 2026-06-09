package com.github.corneil.xpath_query;

import java.io.File;
import java.util.List;
import java.util.concurrent.Callable;

import net.sf.saxon.s9api.SaxonApiException;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.IVersionProvider;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

@Command(
    name = "xpath-query",
    mixinStandardHelpOptions = true,
    versionProvider = XPathCli.XPathVersionProvider.class,
    description = "Evaluates an XPath expression against XML files"
)
public class XPathCli implements Callable<Integer> {
    static class XPathVersionProvider implements IVersionProvider {
        @Override
        public String[] getVersion() {
            var version = "xpath-query 1.0.0";
            var jvmName = System.getProperty("java.vm.name", "GraalVM");
            var jvmVendor = System.getProperty("java.vm.vendor", "Native");
            var jvmVersion = System.getProperty("java.vm.version");
            var javaVersion = jvmVersion != null ? jvmVersion : System.getProperty("java.version", "25");
            var rtName = jvmName + " " + jvmVendor + " " + javaVersion;
            return new String[]{
                version,
                rtName
            };
        }
    }

    private XPathProcessor processor;
    @Parameters(index = "0", paramLabel = "<xpath-expression>", description = "XPath expression to evaluate.")
    private String xpathExpression;

    @Option(names = {
        "-m",
        "--method"
    }, required = false, paramLabel = "<serialization-method>", defaultValue = "adaptive", description = "Serialization method. One of: xml, html, xhtml, text, json, adaptive")
    private String serializeMethod = "adaptive";

    @Option(names = {"-p", "--pretty"}, description = "Pretty print")
    private Boolean prettyPrint = false;
    @Option(names = {"-f", "--file"}, required = true, paramLabel = "<filename>", description = "XML input file.")
    private File inputFile;

    @Option(names = {"-c", "--context"}, paramLabel = "<context-path>", description = "Optional XPath used to select the context node.")
    private String contextPath;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new XPathCli()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() {
        try {
            processor = new XPathProcessor(serializeMethod, prettyPrint);
            processor.evaluateXPath(xpathExpression, List.of(inputFile), contextPath, System.out);
            return 0;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return 2;
        } catch (SaxonApiException e) {
            System.err.println("XPath/XSLT processing error: " + e.getMessage());
            return 3;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return 4;
        }
    }
}