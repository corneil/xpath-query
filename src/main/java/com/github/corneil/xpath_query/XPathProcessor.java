package com.github.corneil.xpath_query;

import javax.xml.transform.stream.StreamSource;
import java.io.File;
import java.io.PrintStream;
import java.util.List;

import net.sf.saxon.s9api.DocumentBuilder;
import net.sf.saxon.s9api.Processor;
import net.sf.saxon.s9api.SaxonApiException;
import net.sf.saxon.s9api.Serializer;
import net.sf.saxon.s9api.Serializer.Property;
import net.sf.saxon.s9api.XPathCompiler;
import net.sf.saxon.s9api.XPathExecutable;
import net.sf.saxon.s9api.XPathSelector;
import net.sf.saxon.s9api.XdmItem;
import net.sf.saxon.s9api.XdmNode;
import net.sf.saxon.s9api.XdmValue;

public class XPathProcessor {
    public XPathProcessor(String serializerMethod, Boolean serializerIndent) {
        this.serializerMethod = serializerMethod;
        this.serializerIndent = serializerIndent;
    }

    private String serializerMethod = "xml";
    private Boolean serializerIndent = true;

    void evaluateXPath(String xpath, List<File> files, String context, PrintStream output) throws Exception {
        Processor processor = new Processor(false);
        Serializer serializer = processor.newSerializer(output);
        serializer.setOutputProperty(Property.OMIT_XML_DECLARATION, "yes");
        serializer.setOutputProperty(Serializer.Property.METHOD, serializerMethod);
        if (serializerIndent) {
            serializer.setOutputProperty(Serializer.Property.INDENT, "yes");
        }
        XPathCompiler compiler = processor.newXPathCompiler();
        XPathSelector selector = compiler.compile(xpath).load();
        for (var file : files) {
            DocumentBuilder builder = processor.newDocumentBuilder();
            XdmNode document = builder.build(new StreamSource(file));
            selector.setContextItem(resolveContextNode(document, compiler, context));

            XdmValue result = selector.evaluate();
            writeResult(serializer, output, result);
        }
        if(serializerMethod != "text") {
            output.println();
        }
    }

    private XdmNode resolveContextNode(XdmNode document, XPathCompiler compiler, String context) throws SaxonApiException {
        if (context == null || context.isBlank()) {
            return document;
        }

        XPathExecutable contextExec = compiler.compile(context);
        XPathSelector contextSelector = contextExec.load();
        contextSelector.setContextItem(document);
        XdmValue contextResult = contextSelector.evaluate();

        if (contextResult.isEmptySequence()) {
            throw new IllegalArgumentException("Context path matched no nodes: " + context);
        }
        if (!(contextResult.itemAt(0) instanceof XdmNode)) {
            throw new IllegalArgumentException("Context path did not resolve to a node: " + context);
        }
        return (XdmNode) contextResult.itemAt(0);
    }

    private void writeResult(Serializer serializer, PrintStream output, XdmValue result) throws SaxonApiException {
        for (XdmItem item : result) {
            if (item instanceof XdmNode) {
                serializer.serializeNode((XdmNode) item);
            } else {
                output.println(item.getStringValue());
            }
        }
    }
}