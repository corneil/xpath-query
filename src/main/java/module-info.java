module xpath.query.main {
    requires java.xml;
    requires net.sf.saxon;
    requires info.picocli;

    opens com.github.corneil.xpath_query to info.picocli;
}
