package com.github.corneil.xpath_query;

import picocli.CommandLine;


public class XPathCliApp {
    public static void main(String[] args) {
        int exitCode = new CommandLine(new XPathCli()).execute(args);
        System.exit(exitCode);
    }
}