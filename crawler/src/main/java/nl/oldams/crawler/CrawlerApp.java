package nl.oldams.crawler;

import com.google.gson.Gson;
import org.apache.commons.io.FileUtils;
import org.apache.http.client.fluent.Content;
import org.apache.http.client.fluent.Request;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

/**
 * Created by viatsko on 04/09/16.
 */
public class CrawlerApp {
    private static String CACHE_PATH = "/Users/viatsko/projects/oldams/crawler/cache";

    private static Logger logger = Logger.getLogger(CrawlerApp.class.getName());

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            DateFormat formatter = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz");
            DateFormat sqlFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            try {
                Connection conn = DriverManager.getConnection(
                        "jdbc:mysql://localhost/oldams?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC",
                        "root",
                        ""
                );

                for (int offset = 1; offset < 353000; offset += 100) {
                    try {

                        String pathCachedFile = CACHE_PATH + "/offset_" + offset + ".cache";

                        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                        DocumentBuilder db = dbf.newDocumentBuilder();

                        Document doc;

                        File file = new File(pathCachedFile);

                        if (file.exists()) {
                            logger.info("Got offset " + offset + " from cache");
                            doc = db.parse(new FileInputStream(file));
                        } else {
                            logger.info("Got offset " + offset + " from remote");
                            Content result = Request.Get("http://beeldbank.amsterdam.nl/api/opensearch/?count=100&startIndex=" + offset)
                                    .execute()
                                    .returnContent();

                            FileUtils.writeStringToFile(file, result.asString());

                            doc = db.parse(result.asStream());

//                            try {
//                                TimeUnit.SECONDS.sleep(1);
//                            } catch (InterruptedException e) {
//                                e.printStackTrace();
//                            }
                        }

                        NodeList nodeList = doc.getElementsByTagName("item");

                        /*
                         * Iterating over items
                         */
                        for (int i = 0; i < nodeList.getLength(); i++) {
                            final Node node = nodeList.item(i).cloneNode(true);

                            NodeList childNodes = node.getChildNodes();

                            String guid = "";
                            String title = "";
                            String link = "";
                            String description = "";
                            String enclosureUrl = "";
                            String enclosureType = "";
                            String pubDate = "";
                            String dcSource = "";
                            String dcType = "";
                            String dcDate = "";
                            String dcCreator = "";
                            String dcSubject = "";
                            String dcProvenance = "";

                            List<String> dcSubjects = new ArrayList<String>();

                            for (int j = 0; j < childNodes.getLength(); j++) {
                                String nodeName = childNodes.item(j).getNodeName();
                                String textContent = childNodes.item(j).getTextContent();

                                switch (nodeName) {
                                    case "title":
                                        title = textContent;
                                        break;
                                    case "link":
                                        link = textContent;
                                        break;
                                    case "description":
                                        description = textContent;
                                        break;
                                    case "pubDate":
                                        pubDate = sqlFormat.format(formatter.parse(textContent));
                                        break;
                                    case "guid":
                                        guid = textContent;
                                        break;
                                    case "dc:source":
                                        dcSource = textContent;
                                        break;
                                    case "dc:type":
                                        dcType = textContent;
                                        break;
                                    case "dc:date":
                                        dcDate = textContent;
                                        break;
                                    case "dc:creator":
                                        dcCreator = textContent;
                                        break;
                                    case "dc:subject":
                                        dcSubjects.add(textContent);
                                        break;
                                    case "dcterms:provenance":
                                        dcProvenance = textContent;
                                        break;
                                    case "enclosure":
                                        enclosureType = childNodes.item(j).getAttributes().getNamedItem("type").getNodeValue();
                                        enclosureUrl = childNodes.item(j).getAttributes().getNamedItem("url").getNodeValue();
                                        break;
                                }
                            }

                            dcSubject = new Gson().toJson(dcSubjects);

                            PreparedStatement preparedStatement = conn.prepareStatement("INSERT IGNORE INTO opendata VALUES ('', ?,?,?,?,?,?,?,?,?,?,?,?,?)");

                            preparedStatement.setString(1, guid);
                            preparedStatement.setString(2, title);
                            preparedStatement.setString(3, link);
                            preparedStatement.setString(4, description);
                            preparedStatement.setString(5, enclosureUrl);
                            preparedStatement.setString(6, enclosureType);
                            preparedStatement.setString(7, pubDate);
                            preparedStatement.setString(8, dcSource);
                            preparedStatement.setString(9, dcDate);
                            preparedStatement.setString(10, dcCreator);
                            preparedStatement.setString(11, dcSubject);
                            preparedStatement.setString(12, dcType);
                            preparedStatement.setString(13, dcProvenance);

                            preparedStatement.execute();

                            preparedStatement.close();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
